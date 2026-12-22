package com.example

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.EmsDatabase
import com.example.data.local.EmsDatabaseSeeder
import com.example.data.local.entity.AdmissionEntity
import com.example.data.local.entity.LibraryBookEntity
import com.example.data.local.entity.StudentEntity
import com.example.data.repository.EmsOperationsRepository
import com.example.domain.model.EmsModule
import com.example.security.KeystoreCryptoManager
import com.example.util.BackupRestoreManager
import com.example.util.ReportExportManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class EmsPart2ComprehensiveTest {
  private lateinit var context: Context
  private lateinit var db: EmsDatabase
  private lateinit var opsRepo: EmsOperationsRepository

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    db =
      Room.inMemoryDatabaseBuilder(context, EmsDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    opsRepo = EmsOperationsRepository(db)
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun manifest_hasNoInternetOrNetworkStatePermission() {
    val pkgInfo =
      context.packageManager.getPackageInfo(
        context.packageName,
        PackageManager.GET_PERMISSIONS,
      )
    val perms = pkgInfo.requestedPermissions?.toList().orEmpty()
    assertFalse("INTERNET permission must NOT exist", Manifest.permission.INTERNET in perms)
    assertFalse("ACCESS_NETWORK_STATE permission must NOT exist", Manifest.permission.ACCESS_NETWORK_STATE in perms)
  }

  @Test
  fun seeder_populatesAllFourInstitutionsWithIsolatedData() = runBlocking {
    EmsDatabaseSeeder(db).seedIfEmpty()
    val institutions = db.institutionDao().getAllInstitutionsSnapshot()
    assertEquals(4, institutions.size)
    assertTrue(institutions.any { it.id == "inst_school_01" })
    assertTrue(institutions.any { it.id == "inst_academy_02" })
    assertTrue(institutions.any { it.id == "inst_college_03" })
    assertTrue(institutions.any { it.id == "inst_university_04" })

    val schoolStudents = db.academicRecordsDao().observeStudents("inst_school_01").first()
    val uniStudents = db.academicRecordsDao().observeStudents("inst_university_04").first()
    assertTrue(schoolStudents.isNotEmpty())
    assertTrue(uniStudents.isNotEmpty())
    assertTrue(schoolStudents.none { it.institutionId == "inst_university_04" })
  }

  @Test
  fun operations_admissionsEnrollment_feeTransaction_examAutoGrade_andLibraryCirculation() = runBlocking {
    EmsDatabaseSeeder(db).seedIfEmpty()
    val instId = "inst_school_01"

    // 1. Admission approval enrolls student transactionally
    val beforeCount = db.academicRecordsDao().observeStudents(instId).first().size
    val adm =
      AdmissionEntity(
        id = "adm_test_1",
        institutionId = instId,
        applicantName = "Bilal Ahmed",
        guardianName = "Tariq Ahmed",
        phone = "+92 300 1112233",
        targetClass = "Class 9-A",
        previousSchool = "City Public",
        documentsVerified = false,
        status = "Pending",
        appliedDate = "Dec 21, 2026",
        notes = "Test",
        createdAt = 100L,
      )
    opsRepo.saveAdmission(adm)
    val enrollRes = opsRepo.approveAdmissionAndEnroll(adm)
    assertTrue(enrollRes.isSuccess)
    val afterStudents = db.academicRecordsDao().observeStudents(instId).first()
    assertEquals(beforeCount + 1, afterStudents.size)

    // 2. Fee payment decrements due and creates income ledger entry
    val testStu =
      StudentEntity(
        id = "stu_fee_test",
        institutionId = instId,
        userId = null,
        rollNumber = "TST-01",
        fullName = "Zainab Noor",
        classId = "cls_1",
        className = "Class 10-A",
        sectionId = null,
        guardianId = null,
        guardianName = "Noor",
        guardianPhone = "0300",
        attendanceRate = 95,
        feePaid = 1000L,
        feeDue = 5000L,
        overallScore = 90.0,
        status = "Active",
        createdAt = 100L,
      )
    db.academicRecordsDao().upsertStudent(testStu)
    val payRes = opsRepo.recordFeePayment(instId, testStu.id, testStu.fullName, 3000L, 500L, "Merit", "Cash", "Dec 21")
    assertTrue(payRes.isSuccess)
    val updatedStu = db.academicRecordsDao().getStudentById(testStu.id, instId)!!
    assertEquals(4000L, updatedStu.feePaid)
    assertEquals(1500L, updatedStu.feeDue)

    // 3. Exam marks auto-grade
    val markRes = opsRepo.saveExamMark("", instId, "exm_1", "Final", testStu.id, testStu.fullName, "Physics", 92, 100)
    assertEquals("A+", markRes.getOrThrow().grade)

    // 4. Library issue/return inventory transaction
    val book =
      LibraryBookEntity(
        id = "bk_test_1",
        institutionId = instId,
        isbn = "978-1-1",
        title = "Clean Kotlin",
        author = "EMS",
        category = "CS",
        totalCopies = 3,
        availableCopies = 3,
        shelfCode = "CS-1",
        createdAt = 100L,
      )
    opsRepo.saveLibraryBook(book)
    assertTrue(opsRepo.issueLibraryBook(instId, book, "Zainab Noor", "Dec 21", "Jan 05").isSuccess)
    val issuedBook = opsRepo.observeLibraryBooks(instId).first().first { it.id == book.id }
    assertEquals(2, issuedBook.availableCopies)

    val issue = opsRepo.observeLibraryIssues(instId).first().first { it.bookId == book.id }
    assertTrue(opsRepo.returnLibraryIssue(issue, "Dec 28", 50L).isSuccess)
    val returnedBook = opsRepo.observeLibraryBooks(instId).first().first { it.id == book.id }
    assertEquals(3, returnedBook.availableCopies)
  }

  @Test
  fun cryptoAndBackupRestore_validatesChecksumAndRejectsTampering() = runBlocking {
    EmsDatabaseSeeder(db).seedIfEmpty()
    val pinToken = KeystoreCryptoManager.encryptText("4826")
    assertTrue(KeystoreCryptoManager.verifyEncryptedSecret("4826", pinToken))
    assertFalse(KeystoreCryptoManager.verifyEncryptedSecret("1111", pinToken))

    val backupMgr = BackupRestoreManager(db)
    val json = backupMgr.exportBackupJson()
    assertTrue(json.contains("EMS_OFFLINE_BACKUP_V2"))

    val restoreOk = backupMgr.restoreBackupJson(json)
    assertTrue(restoreOk.isSuccess)

    val tampered = json.replace("Beacon Horizon School", "Tampered Campus")
    val restoreTampered = backupMgr.restoreBackupJson(tampered)
    assertTrue(restoreTampered.isFailure)
  }

  @Test
  fun reportExports_generateValidPdfAndExcelXml_andAllModulesConfigured() {
    val pdf = ReportExportManager.buildPdfBytes("EMS Report", "Offline Test", listOf("## Summary", "Line 1"))
    val header = String(pdf.take(5).toByteArray(), Charsets.US_ASCII)
    assertEquals("%PDF-", header)

    val xml = ReportExportManager.buildSpreadsheetXml("Students", listOf("Roll", "Name"), listOf(listOf("101", "Ayesha")))
    assertTrue(xml.contains("<Workbook"))
    assertTrue(xml.contains("Ayesha"))
    assertEquals(19, EmsModule.entries.size)
  }
}
