package com.example.util

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.data.local.EmsDatabase
import com.example.data.local.entity.AdmissionEntity
import com.example.data.local.entity.ClassEntity
import com.example.data.local.entity.ComplaintEntity
import com.example.data.local.entity.EventEntity
import com.example.data.local.entity.ExamSummaryEntity
import com.example.data.local.entity.FeeTransactionEntity
import com.example.data.local.entity.InstitutionEntity
import com.example.data.local.entity.LibraryBookEntity
import com.example.data.local.entity.NoticeEntity
import com.example.data.local.entity.StudentEntity
import com.example.data.local.entity.TeacherEntity
import com.example.data.local.entity.UserEntity
import com.example.security.KeystoreCryptoManager
import org.json.JSONArray
import org.json.JSONObject

class BackupRestoreManager(private val db: EmsDatabase) {

  suspend fun exportBackupJson(): String {
    val institutions = db.institutionDao().getAllInstitutionsSnapshot()
    val users = db.authAndRoleDao().getAllUsersSnapshot()
    val classes = db.academicRecordsDao().getAllClassesSnapshot()
    val students = db.academicRecordsDao().getAllStudentsSnapshot()
    val teachers = db.academicRecordsDao().getAllTeachersSnapshot()
    val exams = db.academicRecordsDao().getAllExamsSnapshot()
    val notices = db.academicRecordsDao().getAllNoticesSnapshot()

    val ops = db.operationsDao()
    val admissions = ops.getAllAdmissionsSnapshot()
    val fees = ops.getAllFeeTransactionsSnapshot()
    val books = ops.getAllLibraryBooksSnapshot()
    val events = ops.getAllEventsSnapshot()
    val complaints = ops.getAllComplaintsSnapshot()

    val payload =
      JSONObject().apply {
        put("format", "EMS_OFFLINE_BACKUP_V2")
        put("exportedAt", System.currentTimeMillis())
        put(
          "institutions",
          JSONArray().apply {
            institutions.forEach { i ->
              put(
                JSONObject()
                  .put("id", i.id)
                  .put("name", i.name)
                  .put("type", i.type)
                  .put("motto", i.motto)
                  .put("email", i.email)
                  .put("phone", i.phone)
                  .put("address", i.address)
                  .put("activeSessionName", i.activeSessionName)
                  .put("enabledModulesCsv", i.enabledModulesCsv)
                  .put("createdAt", i.createdAt)
                  .put("updatedAt", i.updatedAt)
                  .put("principalName", i.principalName)
                  .put("logoPath", i.logoPath)
              )
            }
          },
        )
        put(
          "users",
          JSONArray().apply {
            users.forEach { u ->
              put(
                JSONObject()
                  .put("id", u.id)
                  .put("institutionId", u.institutionId)
                  .put("fullName", u.fullName)
                  .put("email", u.email)
                  .put("phone", u.phone)
                  .put("passwordHash", u.passwordHash)
                  .put("role", u.role)
                  .put("qualificationOrGrade", u.qualificationOrGrade)
                  .put("isProfileComplete", u.isProfileComplete)
                  .put("createdAt", u.createdAt)
                  .put("updatedAt", u.updatedAt)
              )
            }
          },
        )
        put(
          "classes",
          JSONArray().apply {
            classes.forEach { c ->
              put(
                JSONObject()
                  .put("id", c.id)
                  .put("institutionId", c.institutionId)
                  .put("sessionId", c.sessionId)
                  .put("name", c.name)
                  .put("gradeLevel", c.gradeLevel)
                  .put("capacity", c.capacity)
                  .put("createdAt", c.createdAt)
              )
            }
          },
        )
        put(
          "students",
          JSONArray().apply {
            students.forEach { s ->
              put(
                JSONObject()
                  .put("id", s.id)
                  .put("institutionId", s.institutionId)
                  .put("userId", s.userId ?: "")
                  .put("rollNumber", s.rollNumber)
                  .put("fullName", s.fullName)
                  .put("classId", s.classId)
                  .put("className", s.className)
                  .put("sectionId", s.sectionId ?: "")
                  .put("guardianId", s.guardianId ?: "")
                  .put("guardianName", s.guardianName)
                  .put("guardianPhone", s.guardianPhone)
                  .put("attendanceRate", s.attendanceRate)
                  .put("feePaid", s.feePaid)
                  .put("feeDue", s.feeDue)
                  .put("overallScore", s.overallScore)
                  .put("status", s.status)
                  .put("createdAt", s.createdAt)
                  .put("photoPath", s.photoPath)
                  .put("monthlyFee", s.monthlyFee)
                  .put("gender", s.gender)
                  .put("dateOfBirth", s.dateOfBirth)
                  .put("address", s.address)
              )
            }
          },
        )
        put(
          "teachers",
          JSONArray().apply {
            teachers.forEach { t ->
              put(
                JSONObject()
                  .put("id", t.id)
                  .put("institutionId", t.institutionId)
                  .put("userId", t.userId ?: "")
                  .put("employeeCode", t.employeeCode)
                  .put("fullName", t.fullName)
                  .put("department", t.department)
                  .put("qualification", t.qualification)
                  .put("phone", t.phone)
                  .put("salary", t.salary)
                  .put("createdAt", t.createdAt)
              )
            }
          },
        )
        put(
          "exams",
          JSONArray().apply {
            exams.forEach { ex ->
              put(
                JSONObject()
                  .put("id", ex.id)
                  .put("institutionId", ex.institutionId)
                  .put("title", ex.title)
                  .put("examDate", ex.examDate)
                  .put("className", ex.className)
                  .put("status", ex.status)
                  .put("maxScore", ex.maxScore)
                  .put("averageScore", ex.averageScore)
                  .put("createdAt", ex.createdAt)
              )
            }
          },
        )
        put(
          "notices",
          JSONArray().apply {
            notices.forEach { n ->
              put(
                JSONObject()
                  .put("id", n.id)
                  .put("institutionId", n.institutionId)
                  .put("title", n.title)
                  .put("category", n.category)
                  .put("dateLabel", n.dateLabel)
                  .put("accentHex", n.accentHex)
                  .put("isRead", n.isRead)
                  .put("createdAt", n.createdAt)
              )
            }
          },
        )
        put(
          "admissions",
          JSONArray().apply {
            admissions.forEach { a ->
              put(
                JSONObject()
                  .put("id", a.id)
                  .put("institutionId", a.institutionId)
                  .put("applicantName", a.applicantName)
                  .put("guardianName", a.guardianName)
                  .put("phone", a.phone)
                  .put("targetClass", a.targetClass)
                  .put("previousSchool", a.previousSchool)
                  .put("documentsVerified", a.documentsVerified)
                  .put("status", a.status)
                  .put("appliedDate", a.appliedDate)
                  .put("notes", a.notes)
                  .put("createdAt", a.createdAt)
                  .put("photoPath", a.photoPath)
                  .put("gender", a.gender)
                  .put("dateOfBirth", a.dateOfBirth)
                  .put("address", a.address)
                  .put("monthlyFee", a.monthlyFee)
              )
            }
          },
        )
        put(
          "feeTransactions",
          JSONArray().apply {
            fees.forEach { f ->
              put(
                JSONObject()
                  .put("id", f.id)
                  .put("institutionId", f.institutionId)
                  .put("studentId", f.studentId)
                  .put("studentName", f.studentName)
                  .put("receiptNumber", f.receiptNumber)
                  .put("amountPaid", f.amountPaid)
                  .put("discount", f.discount)
                  .put("scholarshipNote", f.scholarshipNote)
                  .put("paymentMethod", f.paymentMethod)
                  .put("dateLabel", f.dateLabel)
                  .put("createdAt", f.createdAt)
                  .put("billingMonth", f.billingMonth)
                  .put("feeStatus", f.feeStatus)
              )
            }
          },
        )
        put(
          "libraryBooks",
          JSONArray().apply {
            books.forEach { b ->
              put(
                JSONObject()
                  .put("id", b.id)
                  .put("institutionId", b.institutionId)
                  .put("isbn", b.isbn)
                  .put("title", b.title)
                  .put("author", b.author)
                  .put("category", b.category)
                  .put("totalCopies", b.totalCopies)
                  .put("availableCopies", b.availableCopies)
                  .put("shelfCode", b.shelfCode)
                  .put("createdAt", b.createdAt)
              )
            }
          },
        )
        put(
          "events",
          JSONArray().apply {
            events.forEach { e ->
              put(
                JSONObject()
                  .put("id", e.id)
                  .put("institutionId", e.institutionId)
                  .put("title", e.title)
                  .put("category", e.category)
                  .put("dateLabel", e.dateLabel)
                  .put("venue", e.venue)
                  .put("description", e.description)
                  .put("createdAt", e.createdAt)
              )
            }
          },
        )
        put(
          "complaints",
          JSONArray().apply {
            complaints.forEach { c ->
              put(
                JSONObject()
                  .put("id", c.id)
                  .put("institutionId", c.institutionId)
                  .put("submittedBy", c.submittedBy)
                  .put("category", c.category)
                  .put("subject", c.subject)
                  .put("details", c.details)
                  .put("status", c.status)
                  .put("responseNote", c.responseNote)
                  .put("dateLabel", c.dateLabel)
                  .put("createdAt", c.createdAt)
              )
            }
          },
        )
      }

    val rawPayload = payload.toString()
    val envelope =
      JSONObject().apply {
        put("checksum", KeystoreCryptoManager.computeChecksum(rawPayload))
        put("payload", payload)
      }
    return envelope.toString(2)
  }

  suspend fun restoreBackupJson(rawJson: String): Result<String> =
    runCatching {
      val root = JSONObject(rawJson)
      val payload = root.getJSONObject("payload")
      val expectedChecksum = root.optString("checksum", "")
      val actualChecksum = KeystoreCryptoManager.computeChecksum(payload.toString())
      if (expectedChecksum.isNotBlank() && expectedChecksum != actualChecksum) {
        error("Backup integrity check failed: checksum mismatch.")
      }

      val institutions = mutableListOf<InstitutionEntity>()
      val instArr = payload.optJSONArray("institutions") ?: JSONArray()
      for (i in 0 until instArr.length()) {
        val o = instArr.getJSONObject(i)
        institutions +=
          InstitutionEntity(
            id = o.getString("id"),
            name = o.getString("name"),
            type = o.getString("type"),
            motto = o.optString("motto"),
            email = o.optString("email"),
            phone = o.optString("phone"),
            address = o.optString("address"),
            activeSessionName = o.optString("activeSessionName"),
            enabledModulesCsv = o.optString("enabledModulesCsv"),
            createdAt = o.optLong("createdAt"),
            updatedAt = o.optLong("updatedAt"),
            principalName = o.optString("principalName"),
            logoPath = o.optString("logoPath"),
          )
      }

      val users = mutableListOf<UserEntity>()
      val userArr = payload.optJSONArray("users") ?: JSONArray()
      for (i in 0 until userArr.length()) {
        val o = userArr.getJSONObject(i)
        users +=
          UserEntity(
            id = o.getString("id"),
            institutionId = o.getString("institutionId"),
            fullName = o.getString("fullName"),
            email = o.getString("email"),
            phone = o.optString("phone"),
            passwordHash = o.getString("passwordHash"),
            role = o.getString("role"),
            qualificationOrGrade = o.optString("qualificationOrGrade"),
            isProfileComplete = o.optBoolean("isProfileComplete", true),
            createdAt = o.optLong("createdAt"),
            updatedAt = o.optLong("updatedAt"),
          )
      }

      val classes = mutableListOf<ClassEntity>()
      val clsArr = payload.optJSONArray("classes") ?: JSONArray()
      for (i in 0 until clsArr.length()) {
        val o = clsArr.getJSONObject(i)
        classes +=
          ClassEntity(
            id = o.getString("id"),
            institutionId = o.getString("institutionId"),
            sessionId = o.optString("sessionId"),
            name = o.getString("name"),
            gradeLevel = o.optString("gradeLevel"),
            capacity = o.optInt("capacity", 40),
            createdAt = o.optLong("createdAt"),
          )
      }

      val students = mutableListOf<StudentEntity>()
      val stuArr = payload.optJSONArray("students") ?: JSONArray()
      for (i in 0 until stuArr.length()) {
        val o = stuArr.getJSONObject(i)
        students +=
          StudentEntity(
            id = o.getString("id"),
            institutionId = o.getString("institutionId"),
            userId = o.optString("userId").takeIf { it.isNotBlank() },
            rollNumber = o.getString("rollNumber"),
            fullName = o.getString("fullName"),
            classId = o.optString("classId"),
            className = o.optString("className"),
            sectionId = o.optString("sectionId").takeIf { it.isNotBlank() },
            guardianId = o.optString("guardianId").takeIf { it.isNotBlank() },
            guardianName = o.optString("guardianName"),
            guardianPhone = o.optString("guardianPhone"),
            attendanceRate = o.optInt("attendanceRate", 95),
            feePaid = o.optLong("feePaid", 0L),
            feeDue = o.optLong("feeDue", 0L),
            overallScore = o.optDouble("overallScore", 85.0),
            status = o.optString("status", "Active"),
            createdAt = o.optLong("createdAt"),
            photoPath = o.optString("photoPath"),
            monthlyFee = o.optLong("monthlyFee", 5000L),
            gender = o.optString("gender", "Male"),
            dateOfBirth = o.optString("dateOfBirth"),
            address = o.optString("address"),
          )
      }

      val teachers = mutableListOf<TeacherEntity>()
      val tchArr = payload.optJSONArray("teachers") ?: JSONArray()
      for (i in 0 until tchArr.length()) {
        val o = tchArr.getJSONObject(i)
        teachers +=
          TeacherEntity(
            id = o.getString("id"),
            institutionId = o.getString("institutionId"),
            userId = o.optString("userId").takeIf { it.isNotBlank() },
            employeeCode = o.getString("employeeCode"),
            fullName = o.getString("fullName"),
            department = o.optString("department"),
            qualification = o.optString("qualification"),
            phone = o.optString("phone"),
            salary = o.optLong("salary", 0L),
            createdAt = o.optLong("createdAt"),
          )
      }

      val exams = mutableListOf<ExamSummaryEntity>()
      val exArr = payload.optJSONArray("exams") ?: JSONArray()
      for (i in 0 until exArr.length()) {
        val o = exArr.getJSONObject(i)
        exams +=
          ExamSummaryEntity(
            id = o.getString("id"),
            institutionId = o.getString("institutionId"),
            title = o.getString("title"),
            examDate = o.optString("examDate"),
            className = o.optString("className"),
            status = o.optString("status"),
            maxScore = o.optInt("maxScore", 100),
            averageScore = o.optDouble("averageScore", 85.0),
            createdAt = o.optLong("createdAt"),
          )
      }

      val notices = mutableListOf<NoticeEntity>()
      val notArr = payload.optJSONArray("notices") ?: JSONArray()
      for (i in 0 until notArr.length()) {
        val o = notArr.getJSONObject(i)
        notices +=
          NoticeEntity(
            id = o.getString("id"),
            institutionId = o.getString("institutionId"),
            title = o.getString("title"),
            category = o.optString("category"),
            dateLabel = o.optString("dateLabel"),
            accentHex = o.optLong("accentHex", 0xFF00E5FF),
            isRead = o.optBoolean("isRead", false),
            createdAt = o.optLong("createdAt"),
          )
      }

      val admissions = mutableListOf<AdmissionEntity>()
      val admArr = payload.optJSONArray("admissions") ?: JSONArray()
      for (i in 0 until admArr.length()) {
        val o = admArr.getJSONObject(i)
        admissions +=
          AdmissionEntity(
            id = o.getString("id"),
            institutionId = o.getString("institutionId"),
            applicantName = o.getString("applicantName"),
            guardianName = o.optString("guardianName"),
            phone = o.optString("phone"),
            targetClass = o.optString("targetClass"),
            previousSchool = o.optString("previousSchool"),
            documentsVerified = o.optBoolean("documentsVerified", false),
            status = o.optString("status", "Pending"),
            appliedDate = o.optString("appliedDate"),
            notes = o.optString("notes"),
            createdAt = o.optLong("createdAt"),
            photoPath = o.optString("photoPath"),
            gender = o.optString("gender", "Male"),
            dateOfBirth = o.optString("dateOfBirth"),
            address = o.optString("address"),
            monthlyFee = o.optLong("monthlyFee", 5000L),
          )
      }

      val fees = mutableListOf<FeeTransactionEntity>()
      val feeArr = payload.optJSONArray("feeTransactions") ?: JSONArray()
      for (i in 0 until feeArr.length()) {
        val o = feeArr.getJSONObject(i)
        fees +=
          FeeTransactionEntity(
            id = o.getString("id"),
            institutionId = o.getString("institutionId"),
            studentId = o.getString("studentId"),
            studentName = o.getString("studentName"),
            receiptNumber = o.optString("receiptNumber"),
            amountPaid = o.optLong("amountPaid", 0L),
            discount = o.optLong("discount", 0L),
            scholarshipNote = o.optString("scholarshipNote"),
            paymentMethod = o.optString("paymentMethod", "Cash"),
            dateLabel = o.optString("dateLabel"),
            createdAt = o.optLong("createdAt"),
            billingMonth = o.optString("billingMonth", "Dec 2026"),
            feeStatus = o.optString("feeStatus", "Paid"),
          )
      }

      val books = mutableListOf<LibraryBookEntity>()
      val bkArr = payload.optJSONArray("libraryBooks") ?: JSONArray()
      for (i in 0 until bkArr.length()) {
        val o = bkArr.getJSONObject(i)
        books +=
          LibraryBookEntity(
            id = o.getString("id"),
            institutionId = o.getString("institutionId"),
            isbn = o.optString("isbn"),
            title = o.getString("title"),
            author = o.optString("author"),
            category = o.optString("category"),
            totalCopies = o.optInt("totalCopies", 1),
            availableCopies = o.optInt("availableCopies", 1),
            shelfCode = o.optString("shelfCode"),
            createdAt = o.optLong("createdAt"),
          )
      }

      val events = mutableListOf<EventEntity>()
      val evtArr = payload.optJSONArray("events") ?: JSONArray()
      for (i in 0 until evtArr.length()) {
        val o = evtArr.getJSONObject(i)
        events +=
          EventEntity(
            id = o.getString("id"),
            institutionId = o.getString("institutionId"),
            title = o.getString("title"),
            category = o.optString("category"),
            dateLabel = o.optString("dateLabel"),
            venue = o.optString("venue"),
            description = o.optString("description"),
            createdAt = o.optLong("createdAt"),
          )
      }

      val complaints = mutableListOf<ComplaintEntity>()
      val cmpArr = payload.optJSONArray("complaints") ?: JSONArray()
      for (i in 0 until cmpArr.length()) {
        val o = cmpArr.getJSONObject(i)
        complaints +=
          ComplaintEntity(
            id = o.getString("id"),
            institutionId = o.getString("institutionId"),
            submittedBy = o.optString("submittedBy"),
            category = o.optString("category"),
            subject = o.getString("subject"),
            details = o.optString("details"),
            status = o.optString("status", "Open"),
            responseNote = o.optString("responseNote"),
            dateLabel = o.optString("dateLabel"),
            createdAt = o.optLong("createdAt"),
          )
      }

      db.withTransaction {
        institutions.forEach { db.institutionDao().upsertInstitution(it) }
        if (users.isNotEmpty()) db.authAndRoleDao().insertUsers(users)
        if (classes.isNotEmpty()) db.academicRecordsDao().insertClasses(classes)
        if (students.isNotEmpty()) db.academicRecordsDao().insertStudents(students)
        if (teachers.isNotEmpty()) db.academicRecordsDao().insertTeachers(teachers)
        if (exams.isNotEmpty()) db.academicRecordsDao().insertExams(exams)
        if (notices.isNotEmpty()) db.academicRecordsDao().insertNotices(notices)
        val ops = db.operationsDao()
        admissions.forEach { ops.upsertAdmission(it) }
        fees.forEach { ops.upsertFeeTransaction(it) }
        books.forEach { ops.upsertLibraryBook(it) }
        events.forEach { ops.upsertEvent(it) }
        complaints.forEach { ops.upsertComplaint(it) }
      }
      "Restored ${institutions.size} institutions, ${students.size} students & ${fees.size} receipts cleanly."
    }

  suspend fun exportBackupToUri(context: Context, uri: Uri): Result<String> =
    runCatching {
      val json = exportBackupJson()
      context.contentResolver.openOutputStream(uri)?.use { out ->
        out.write(json.toByteArray(Charsets.UTF_8))
        out.flush()
      } ?: error("Could not open selected backup file.")
      "Offline backup saved with SHA-256 checksum."
    }

  suspend fun restoreBackupFromUri(context: Context, uri: Uri): Result<String> =
    runCatching {
      val json =
        context.contentResolver.openInputStream(uri)?.use { input ->
          input.bufferedReader().readText()
        } ?: error("Could not read selected backup file.")
      restoreBackupJson(json).getOrThrow()
    }
}
