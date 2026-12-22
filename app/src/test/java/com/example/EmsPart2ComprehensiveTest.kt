package com.example

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.EmsDatabase
import com.example.data.local.EmsDatabaseSeeder
import com.example.data.local.entity.AdmissionEntity
import com.example.data.local.entity.AttendanceRecordEntity
import com.example.data.local.entity.CertificateRecordEntity
import com.example.data.local.entity.ExamMarkEntity
import com.example.data.local.entity.FeeTransactionEntity
import com.example.data.local.entity.InstitutionEntity
import com.example.data.local.entity.LibraryBookEntity
import com.example.data.local.entity.StudentEntity
import com.example.data.repository.EmsOperationsRepository
import com.example.domain.model.EmsModule
import com.example.domain.model.Institution
import com.example.domain.model.InstitutionType
import com.example.domain.model.StudentRecord
import com.example.security.KeystoreCryptoManager
import com.example.util.BackupRestoreManager
import com.example.util.ReportExportManager
import com.example.util.WhatsAppShareHelper
import com.example.util.toPdfBrand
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

  private suspend fun insertTestInstitution(
    id: String = "inst_test_01",
    name: String = "Al-Noor Grammar School",
    type: String = "SCHOOL",
  ): InstitutionEntity {
    val entity =
      InstitutionEntity(
        id = id,
        name = name,
        type = type,
        address = "14-B Model Town, Lahore",
        phone = "0300-5551234",
        email = "info@alnoor.edu.pk",
        activeSessionName = "2026 - 2027",
        enabledModulesCsv = "STUDENTS,TEACHERS,ATTENDANCE,FEES_ACCOUNTS,EXAMS_RESULTS,CERTIFICATES",
        motto = "Excellence in Learning",
        createdAt = 1000L,
        updatedAt = 1000L,
        principalName = "Prof. Tariq Mahmood",
        logoPath = "/tmp/alnoor_logo.png",
      )
    db.institutionDao().upsertInstitution(entity)
    return entity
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
  fun seeder_leavesAllUserAndAcademicTablesEmpty_andOnlySeedsRbacMetadata() = runBlocking {
    EmsDatabaseSeeder(db).seedIfEmpty()

    assertTrue("No demo institutions should be seeded", db.institutionDao().getAllInstitutionsSnapshot().isEmpty())
    assertTrue("No demo users should be seeded", db.authAndRoleDao().getAllUsersSnapshot().isEmpty())
    assertTrue("No demo students should be seeded", db.academicRecordsDao().getStudentsSnapshotByInstitution("inst_school_01").isEmpty())
    assertEquals("All 10 RBAC roles must still be initialized", 10, db.authAndRoleDao().countRoles())
  }

  @Test
  fun institutionSetup_persistsPrincipalNameAndLogoPath_andIsolatesMultipleCampuses() = runBlocking {
    EmsDatabaseSeeder(db).seedIfEmpty()
    val school = insertTestInstitution("inst_school_custom", "Crescent Public School", "SCHOOL")
    val college = insertTestInstitution("inst_college_custom", "City Science College", "COLLEGE")

    db.academicRecordsDao().upsertStudent(
      StudentEntity(
        id = "stu_iso_1",
        institutionId = school.id,
        userId = null,
        rollNumber = "CR-01",
        fullName = "Hamza Ali",
        classId = "cls_1",
        className = "Class 9",
        sectionId = null,
        guardianId = null,
        guardianName = "Ali Raza",
        guardianPhone = "03001112233",
        attendanceRate = 98,
        feePaid = 5000L,
        feeDue = 0L,
        overallScore = 91.0,
        status = "Active",
        createdAt = 100L,
      )
    )

    val loaded = db.institutionDao().getInstitutionById(school.id)!!
    assertEquals("Prof. Tariq Mahmood", loaded.principalName)
    assertEquals("/tmp/alnoor_logo.png", loaded.logoPath)

    val schoolStudents = db.academicRecordsDao().observeStudents(school.id).first()
    val collegeStudents = db.academicRecordsDao().observeStudents(college.id).first()
    assertEquals(1, schoolStudents.size)
    assertTrue(collegeStudents.isEmpty())

    db.institutionDao().deleteInstitutionById(college.id)
    assertEquals(1, db.institutionDao().getAllInstitutionsSnapshot().size)
  }

  @Test
  fun operations_admissionsEnrollment_feeTransaction_examAutoGrade_andLibraryCirculation() = runBlocking {
    EmsDatabaseSeeder(db).seedIfEmpty()
    val instId = insertTestInstitution().id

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
        photoPath = "/tmp/bilal_photo.jpg",
        gender = "Male",
        dateOfBirth = "14 May 2012",
        address = "Model Town, Lahore",
        monthlyFee = 5500L,
      )
    opsRepo.saveAdmission(adm)
    val enrollRes = opsRepo.approveAdmissionAndEnroll(adm)
    assertTrue(enrollRes.isSuccess)
    val afterStudents = db.academicRecordsDao().observeStudents(instId).first()
    assertEquals(beforeCount + 1, afterStudents.size)
    val enrolledBilal = afterStudents.first { it.fullName == "Bilal Ahmed" }
    assertEquals("/tmp/bilal_photo.jpg", enrolledBilal.photoPath)
    assertEquals(5500L, enrolledBilal.monthlyFee)
    assertEquals("Male", enrolledBilal.gender)
    assertEquals("14 May 2012", enrolledBilal.dateOfBirth)
    assertEquals("Model Town, Lahore", enrolledBilal.address)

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
        author = "R. Martin",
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
  fun batchAttendanceAndMonthlyFeeVouchers_workEndToEnd() = runBlocking {
    EmsDatabaseSeeder(db).seedIfEmpty()
    val instId = insertTestInstitution().id

    val student =
      StudentEntity(
        id = "stu_att_1",
        institutionId = instId,
        userId = null,
        rollNumber = "STU-101",
        fullName = "Saad Mahmood",
        classId = "cls_1",
        className = "Class 10-A",
        sectionId = null,
        guardianId = null,
        guardianName = "Mahmood Ahmad",
        guardianPhone = "0300-7778899",
        attendanceRate = 100,
        feePaid = 0L,
        feeDue = 4500L,
        overallScore = 88.0,
        status = "Active",
        monthlyFee = 4500L,
        createdAt = 100L,
      )
    db.academicRecordsDao().upsertStudent(student)

    val attItems =
      listOf(
        AttendanceRecordEntity(
          id = "att_test_stu_1",
          institutionId = instId,
          personType = "Student",
          personId = student.id,
          personName = student.fullName,
          classOrDept = student.className,
          dateLabel = "Dec 22, 2026",
          status = "Absent",
          remarks = "Sick",
          createdAt = 500L,
        ),
        AttendanceRecordEntity(
          id = "att_test_staff_1",
          institutionId = instId,
          personType = "Staff",
          personId = "tch_1",
          personName = "Sir Kamran",
          classOrDept = "Mathematics",
          dateLabel = "Dec 22, 2026",
          status = "Present",
          remarks = "On time",
          createdAt = 501L,
        ),
      )
    val batchRes = opsRepo.markBatchAttendance(attItems)
    assertEquals(2, batchRes.getOrThrow())
    val updatedRecords = opsRepo.observeAttendance(instId).first()
    assertTrue(updatedRecords.any { it.id == "att_test_staff_1" && it.personType == "Staff" && it.status == "Present" })
    val updatedStu = db.academicRecordsDao().getStudentById(student.id, instId)!!
    assertTrue(updatedStu.attendanceRate < 100)

    // Generate monthly fee vouchers and settle student
    val targetMonth = "Feb 2027"
    val voucherRes = opsRepo.generateMonthlyVouchers(instId, targetMonth, "Feb 01, 2027")
    val createdCount = voucherRes.getOrThrow()
    assertEquals(1, createdCount)

    val monthTxBefore = db.operationsDao().getFeeTransactionsByMonth(instId, targetMonth)
    assertEquals(1, monthTxBefore.size)
    assertTrue(monthTxBefore.all { it.feeStatus == "Pending" })

    val settleStu = db.academicRecordsDao().getStudentById(student.id, instId)!!
    val dueBefore = settleStu.feeDue
    val payRes =
      opsRepo.recordFeePayment(
        institutionId = instId,
        studentId = settleStu.id,
        studentName = settleStu.fullName,
        amountPaid = settleStu.monthlyFee,
        discount = 0L,
        scholarshipNote = "",
        paymentMethod = "Bank Transfer",
        dateLabel = "Feb 05, 2027",
        billingMonth = targetMonth,
        feeStatus = "Paid",
      )
    assertTrue(payRes.isSuccess)
    val monthTxAfter = db.operationsDao().getFeeTransactionsByMonth(instId, targetMonth)
    assertFalse(monthTxAfter.any { it.studentId == settleStu.id && it.feeStatus == "Pending" })
    assertTrue(monthTxAfter.any { it.studentId == settleStu.id && it.feeStatus == "Paid" })
    val settledStu = db.academicRecordsDao().getStudentById(settleStu.id, instId)!!
    assertEquals((dueBefore - settleStu.monthlyFee).coerceAtLeast(0L), settledStu.feeDue)
  }

  @Test
  fun cryptoAndBackupRestore_validatesChecksumPreservesPrincipalAndLogo_andRejectsTampering() = runBlocking {
    EmsDatabaseSeeder(db).seedIfEmpty()
    insertTestInstitution("inst_backup_1", "Al-Noor Grammar School")

    val pinToken = KeystoreCryptoManager.encryptText("4826")
    assertTrue(KeystoreCryptoManager.verifyEncryptedSecret("4826", pinToken))
    assertFalse(KeystoreCryptoManager.verifyEncryptedSecret("1111", pinToken))

    val backupMgr = BackupRestoreManager(db)
    val json = backupMgr.exportBackupJson()
    assertTrue(json.contains("EMS_OFFLINE_BACKUP_V2"))
    assertTrue(json.contains("Prof. Tariq Mahmood"))
    assertTrue(json.contains("alnoor_logo.png"))

    val restoreOk = backupMgr.restoreBackupJson(json)
    assertTrue(restoreOk.isSuccess)
    val restoredInst = db.institutionDao().getInstitutionById("inst_backup_1")!!
    assertEquals("Prof. Tariq Mahmood", restoredInst.principalName)
    assertEquals("/tmp/alnoor_logo.png", restoredInst.logoPath)

    val tampered = json.replace("Al-Noor Grammar School", "Tampered Campus")
    val restoreTampered = backupMgr.restoreBackupJson(tampered)
    assertTrue(restoreTampered.isFailure)
  }

  @Test
  fun whatsappHelper_normalizesPhonesAndFormatsInstitutionMessages() {
    assertEquals("923001234567", WhatsAppShareHelper.normalizeWhatsAppPhone("0300-1234567"))
    assertEquals("923219876543", WhatsAppShareHelper.normalizeWhatsAppPhone("+92 321 9876543"))
    assertEquals("971501234567", WhatsAppShareHelper.normalizeWhatsAppPhone("00971501234567"))
    assertEquals("", WhatsAppShareHelper.normalizeWhatsAppPhone("invalid"))

    val inst =
      Institution(
        id = "inst_1",
        name = "Crescent Model High School",
        type = InstitutionType.SCHOOL,
        address = "Gulberg III, Lahore",
        phone = "0300-5551234",
        email = "info@crescent.edu.pk",
        activeSessionName = "2026 - 2027",
        enabledModules = setOf(EmsModule.STUDENTS, EmsModule.FEES_ACCOUNTS, EmsModule.EXAMS_RESULTS),
        motto = "Knowledge & Character",
        createdAt = 1000L,
        updatedAt = 1000L,
        principalName = "Mrs. Saima Raza",
        logoPath = "",
      )
    val stu =
      StudentRecord(
        id = "stu_1",
        institutionId = inst.id,
        rollNumber = "CR-102",
        fullName = "Hassan Raza",
        className = "Class 10-A",
        guardianName = "Raza Iqbal",
        guardianPhone = "0300-1234567",
        attendanceRate = 94,
        feePaid = 5000L,
        feeDue = 0L,
        overallScore = 89.0,
        status = "Active",
        monthlyFee = 5000L,
      )
    val marks =
      listOf(
        ExamMarkEntity("m1", inst.id, "ex1", "Final Term", stu.id, stu.fullName, "Mathematics", 92, 100, "A+", "Outstanding", 10L),
        ExamMarkEntity("m2", inst.id, "ex1", "Final Term", stu.id, stu.fullName, "Physics", 86, 100, "A", "Very Good", 11L),
      )

    val resultMsg = WhatsAppShareHelper.buildResultCardMessage(inst, stu, marks, 178, 200, 89, "A")
    assertTrue(resultMsg.contains("Crescent Model High School"))
    assertTrue(resultMsg.contains("Mrs. Saima Raza"))
    assertTrue(resultMsg.contains("Hassan Raza"))
    assertTrue(resultMsg.contains("Mathematics: 92/100"))

    val tx = FeeTransactionEntity("tx1", inst.id, stu.id, stu.fullName, "RCP-101", 5000L, 0L, "", "Cash", "Dec 22, 2026", 1L, "Dec 2026", "Paid")
    val feeMsg = WhatsAppShareHelper.buildFeeReceiptMessage(inst, tx, 5000L, 0L)
    assertTrue(feeMsg.contains("RCP-101"))
    assertTrue(feeMsg.contains("Crescent Model High School"))

    val url = WhatsAppShareHelper.buildWhatsAppUrl("0300-1234567", "Hello")
    assertTrue(url.startsWith("https://wa.me/923001234567?text="))
  }

  @Test
  fun brandedPdfs_generateValidPdfWithoutAppOrDeveloperBranding_andExcelWorks() {
    val inst =
      Institution(
        id = "inst_1",
        name = "Crescent Model High School",
        type = InstitutionType.SCHOOL,
        address = "Gulberg III, Lahore",
        phone = "0300-5551234",
        email = "info@crescent.edu.pk",
        activeSessionName = "2026 - 2027",
        enabledModules = setOf(EmsModule.STUDENTS, EmsModule.EXAMS_RESULTS, EmsModule.CERTIFICATES),
        motto = "Excellence",
        createdAt = 1000L,
        updatedAt = 1000L,
        principalName = "Mrs. Saima Raza",
        logoPath = "",
      )
    val brand = inst.toPdfBrand()
    assertEquals("Crescent Model High School", brand.name)
    assertEquals("Mrs. Saima Raza", brand.principalName)

    val generalPdf = ReportExportManager.buildPdfBytes("MONTHLY FEE VOUCHER", "Dec 2026", listOf("## Details", "Amount: Rs. 5,000"), brand)
    assertEquals("%PDF-", String(generalPdf.take(5).toByteArray(), Charsets.US_ASCII))
    val generalRaw = String(generalPdf, Charsets.ISO_8859_1)
    assertFalse("PDF must not contain Alium Tech branding", generalRaw.contains("Alium Tech", ignoreCase = true))
    assertFalse("PDF must not contain EMS footer", generalRaw.contains("Generated Offline by EMS", ignoreCase = true))

    val stu = StudentRecord("s1", inst.id, "CR-102", "Hassan Raza", "Class 10-A", "Raza Iqbal", "03001234567", 95, 5000L, 0L, 90.0, "Active", monthlyFee = 5000L)
    val marks = listOf(ExamMarkEntity("m1", inst.id, "ex1", "Final", stu.id, stu.fullName, "Mathematics", 90, 100, "A+", "Great", 1L))
    val resultPdf = ReportExportManager.buildResultCardPdfBytes(brand, stu, marks, 90, 100, 90, "A+")
    assertEquals("%PDF-", String(resultPdf.take(5).toByteArray(), Charsets.US_ASCII))
    assertTrue(resultPdf.size > 600)

    val cert = CertificateRecordEntity("c1", inst.id, "Character", "Hassan Raza", "CERT-2026", "Dec 22, 2026", "Exemplary discipline.", "", 1L)
    val certPdf = ReportExportManager.buildCertificatePdfBytes(brand, cert)
    assertEquals("%PDF-", String(certPdf.take(5).toByteArray(), Charsets.US_ASCII))
    assertTrue(certPdf.size > 600)

    val xml = ReportExportManager.buildSpreadsheetXml("Students", listOf("Roll", "Name"), listOf(listOf("101", "Hassan")))
    assertTrue(xml.contains("<Workbook"))
    assertTrue(xml.contains("Hassan"))
    assertEquals(19, EmsModule.entries.size)
  }
}
