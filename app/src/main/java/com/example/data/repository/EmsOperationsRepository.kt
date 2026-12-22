package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.EmsDatabase
import com.example.data.local.entity.AdmissionEntity
import com.example.data.local.entity.AttendanceRecordEntity
import com.example.data.local.entity.CertificateRecordEntity
import com.example.data.local.entity.ComplaintEntity
import com.example.data.local.entity.DepartmentProgramEntity
import com.example.data.local.entity.EventEntity
import com.example.data.local.entity.ExamMarkEntity
import com.example.data.local.entity.ExpenseIncomeEntity
import com.example.data.local.entity.FeeStructureEntity
import com.example.data.local.entity.FeeTransactionEntity
import com.example.data.local.entity.HostelResidentEntity
import com.example.data.local.entity.HostelRoomEntity
import com.example.data.local.entity.InternalMessageEntity
import com.example.data.local.entity.LeaveRequestEntity
import com.example.data.local.entity.LibraryBookEntity
import com.example.data.local.entity.LibraryIssueEntity
import com.example.data.local.entity.LocalDocumentEntity
import com.example.data.local.entity.PayrollRecordEntity
import com.example.data.local.entity.StudentEntity
import com.example.data.local.entity.TimetableSlotEntity
import com.example.data.local.entity.TransportRouteEntity
import java.util.UUID
import kotlinx.coroutines.flow.Flow

class EmsOperationsRepository(private val db: EmsDatabase) {
  private val ops = db.operationsDao()
  private val records = db.academicRecordsDao()

  // Observations scoped per Institution
  fun observeAdmissions(institutionId: String): Flow<List<AdmissionEntity>> = ops.observeAdmissions(institutionId)
  fun observeAttendance(institutionId: String): Flow<List<AttendanceRecordEntity>> = ops.observeAttendance(institutionId)
  fun observeFeeStructures(institutionId: String): Flow<List<FeeStructureEntity>> = ops.observeFeeStructures(institutionId)
  fun observeFeeTransactions(institutionId: String): Flow<List<FeeTransactionEntity>> = ops.observeFeeTransactions(institutionId)
  fun observeExpenseIncome(institutionId: String): Flow<List<ExpenseIncomeEntity>> = ops.observeExpenseIncome(institutionId)
  fun observeExamMarks(institutionId: String): Flow<List<ExamMarkEntity>> = ops.observeExamMarks(institutionId)
  fun observeDepartmentsPrograms(institutionId: String): Flow<List<DepartmentProgramEntity>> = ops.observeDepartmentsPrograms(institutionId)
  fun observeTimetable(institutionId: String): Flow<List<TimetableSlotEntity>> = ops.observeTimetable(institutionId)
  fun observeLibraryBooks(institutionId: String): Flow<List<LibraryBookEntity>> = ops.observeLibraryBooks(institutionId)
  fun observeLibraryIssues(institutionId: String): Flow<List<LibraryIssueEntity>> = ops.observeLibraryIssues(institutionId)
  fun observeTransportRoutes(institutionId: String): Flow<List<TransportRouteEntity>> = ops.observeTransportRoutes(institutionId)
  fun observeHostelRooms(institutionId: String): Flow<List<HostelRoomEntity>> = ops.observeHostelRooms(institutionId)
  fun observeHostelResidents(institutionId: String): Flow<List<HostelResidentEntity>> = ops.observeHostelResidents(institutionId)
  fun observePayroll(institutionId: String): Flow<List<PayrollRecordEntity>> = ops.observePayroll(institutionId)
  fun observeLeaveRequests(institutionId: String): Flow<List<LeaveRequestEntity>> = ops.observeLeaveRequests(institutionId)
  fun observeMessages(institutionId: String): Flow<List<InternalMessageEntity>> = ops.observeMessages(institutionId)
  fun observeCertificates(institutionId: String): Flow<List<CertificateRecordEntity>> = ops.observeCertificates(institutionId)
  fun observeDocuments(institutionId: String): Flow<List<LocalDocumentEntity>> = ops.observeDocuments(institutionId)
  fun observeEvents(institutionId: String): Flow<List<EventEntity>> = ops.observeEvents(institutionId)
  fun observeComplaints(institutionId: String): Flow<List<ComplaintEntity>> = ops.observeComplaints(institutionId)

  // Admissions + Auto Enrollment Transaction
  suspend fun saveAdmission(item: AdmissionEntity): Result<Unit> {
    if (item.applicantName.trim().length < 2) {
      return Result.failure(IllegalArgumentException("Applicant name is required."))
    }
    ops.upsertAdmission(item)
    return Result.success(Unit)
  }

  suspend fun approveAdmissionAndEnroll(admission: AdmissionEntity): Result<String> {
    val now = System.currentTimeMillis()
    val roll = "STU-${(100..999).random()}"
    db.withTransaction {
      ops.upsertAdmission(admission.copy(status = "Enrolled", documentsVerified = true))
      records.upsertStudent(
        StudentEntity(
          id = "stu_${UUID.randomUUID().toString().take(8)}",
          institutionId = admission.institutionId,
          userId = null,
          rollNumber = roll,
          fullName = admission.applicantName,
          classId = "cls_enrolled",
          className = admission.targetClass.ifBlank { "Class 10-A" },
          sectionId = null,
          guardianId = null,
          guardianName = admission.guardianName,
          guardianPhone = admission.phone,
          attendanceRate = 100,
          feePaid = 0L,
          feeDue = admission.monthlyFee.coerceAtLeast(0L),
          overallScore = 85.0,
          status = "Active",
          createdAt = now,
          photoPath = admission.photoPath,
          monthlyFee = admission.monthlyFee.coerceAtLeast(0L),
          gender = admission.gender,
          dateOfBirth = admission.dateOfBirth,
          address = admission.address,
        )
      )
    }
    return Result.success("Enrolled ${admission.applicantName} ($roll)")
  }

  suspend fun rejectAdmission(admission: AdmissionEntity) {
    ops.upsertAdmission(admission.copy(status = "Rejected"))
  }

  suspend fun deleteAdmission(id: String, institutionId: String) =
    ops.deleteAdmission(id, institutionId)

  // Attendance
  suspend fun markAttendance(item: AttendanceRecordEntity): Result<Unit> {
    if (item.personName.trim().isBlank()) {
      return Result.failure(IllegalArgumentException("Person name is required."))
    }
    db.withTransaction {
      ops.upsertAttendance(item)
      if (item.personType.equals("Student", ignoreCase = true)) {
        recomputeStudentAttendanceRate(item.institutionId, item.personId)
      }
    }
    return Result.success(Unit)
  }

  suspend fun markBatchAttendance(items: List<AttendanceRecordEntity>): Result<Int> {
    if (items.isEmpty()) return Result.success(0)
    db.withTransaction {
      items.forEach { ops.upsertAttendance(it) }
      items
        .filter { it.personType.equals("Student", ignoreCase = true) }
        .map { it.institutionId to it.personId }
        .distinct()
        .forEach { (instId, studentId) ->
          recomputeStudentAttendanceRate(instId, studentId)
        }
    }
    return Result.success(items.size)
  }

  private suspend fun recomputeStudentAttendanceRate(institutionId: String, studentId: String) {
    val student = records.getStudentById(studentId, institutionId) ?: return
    val history = ops.getAttendanceForPerson(institutionId, studentId)
    if (history.isEmpty()) return
    val attendedCount = history.count { it.status == "Present" || it.status == "Late" }
    val pct = ((attendedCount * 100.0) / history.size).toInt().coerceIn(0, 100)
    records.upsertStudent(student.copy(attendanceRate = pct))
  }

  suspend fun deleteAttendance(id: String, institutionId: String) =
    ops.deleteAttendance(id, institutionId)

  // Fees & Accounts
  suspend fun saveFeeStructure(item: FeeStructureEntity): Result<Unit> {
    if (item.title.isBlank() || item.amount <= 0L) {
      return Result.failure(IllegalArgumentException("Fee title and positive amount are required."))
    }
    ops.upsertFeeStructure(item)
    return Result.success(Unit)
  }

  suspend fun deleteFeeStructure(id: String, institutionId: String) =
    ops.deleteFeeStructure(id, institutionId)

  suspend fun recordFeePayment(
    institutionId: String,
    studentId: String,
    studentName: String,
    amountPaid: Long,
    discount: Long,
    scholarshipNote: String,
    paymentMethod: String,
    dateLabel: String,
    billingMonth: String = "Dec 2026",
    feeStatus: String = "Paid",
  ): Result<FeeTransactionEntity> {
    if (studentName.isBlank() || amountPaid <= 0L) {
      return Result.failure(IllegalArgumentException("Select a student and enter a positive payment amount."))
    }
    val now = System.currentTimeMillis()
    val receipt = "RCP-${(1000..9999).random()}"
    val tx =
      FeeTransactionEntity(
        id = "ft_${UUID.randomUUID().toString().take(8)}",
        institutionId = institutionId,
        studentId = studentId,
        studentName = studentName,
        receiptNumber = receipt,
        amountPaid = amountPaid,
        discount = discount.coerceAtLeast(0L),
        scholarshipNote = scholarshipNote,
        paymentMethod = paymentMethod,
        dateLabel = dateLabel,
        createdAt = now,
        billingMonth = billingMonth,
        feeStatus = feeStatus,
      )
    db.withTransaction {
      // Remove any pending placeholder voucher for the same student & billingMonth when full payment recorded
      if (feeStatus == "Paid") {
        val existingMonthVouchers = ops.getFeeTransactionsByMonth(institutionId, billingMonth)
        existingMonthVouchers
          .filter { it.studentId == studentId && it.feeStatus == "Pending" }
          .forEach { ops.deleteFeeTransaction(it.id, institutionId) }
      }
      ops.upsertFeeTransaction(tx)
      val student = records.getStudentById(studentId, institutionId)
      if (student != null) {
        val totalCredit = amountPaid + discount.coerceAtLeast(0L)
        val newDue = (student.feeDue - totalCredit).coerceAtLeast(0L)
        records.upsertStudent(
          student.copy(
            feePaid = student.feePaid + amountPaid,
            feeDue = newDue,
          )
        )
      }
      ops.upsertExpenseIncome(
        ExpenseIncomeEntity(
          id = "ei_${UUID.randomUUID().toString().take(8)}",
          institutionId = institutionId,
          entryType = "Income",
          title = "Fee Receipt $receipt ($studentName • $billingMonth)",
          category = "Monthly Fee",
          amount = amountPaid,
          dateLabel = dateLabel,
          notes = paymentMethod,
          createdAt = now,
        )
      )
    }
    return Result.success(tx)
  }

  suspend fun generateMonthlyVouchers(
    institutionId: String,
    billingMonth: String,
    dateLabel: String,
  ): Result<Int> {
    val activeStudents =
      records.getStudentsSnapshotByInstitution(institutionId).filter { it.status.equals("Active", true) }
    val existing = ops.getFeeTransactionsByMonth(institutionId, billingMonth)
    val alreadyCovered = existing.map { it.studentId }.toSet()
    val pendingStudents = activeStudents.filter { it.id !in alreadyCovered }
    if (pendingStudents.isEmpty()) return Result.success(0)

    val now = System.currentTimeMillis()
    db.withTransaction {
      pendingStudents.forEachIndexed { idx, stu ->
        val fee = stu.monthlyFee.coerceAtLeast(1000L)
        val voucherNo = "CHLN-${billingMonth.take(3).uppercase()}-${(100 + idx)}"
        ops.upsertFeeTransaction(
          FeeTransactionEntity(
            id = "ft_m_${billingMonth.replace(" ", "_")}_${stu.id}",
            institutionId = institutionId,
            studentId = stu.id,
            studentName = stu.fullName,
            receiptNumber = voucherNo,
            amountPaid = 0L,
            discount = 0L,
            scholarshipNote = "Monthly Tuition ($billingMonth)",
            paymentMethod = "Pending",
            dateLabel = dateLabel,
            createdAt = now - idx,
            billingMonth = billingMonth,
            feeStatus = "Pending",
          )
        )
        records.upsertStudent(stu.copy(feeDue = stu.feeDue + fee))
      }
    }
    return Result.success(pendingStudents.size)
  }

  suspend fun deleteFeeTransaction(id: String, institutionId: String) =
    ops.deleteFeeTransaction(id, institutionId)

  suspend fun saveExpenseIncome(item: ExpenseIncomeEntity): Result<Unit> {
    if (item.title.isBlank() || item.amount <= 0L) {
      return Result.failure(IllegalArgumentException("Entry title and positive amount are required."))
    }
    ops.upsertExpenseIncome(item)
    return Result.success(Unit)
  }

  suspend fun deleteExpenseIncome(id: String, institutionId: String) =
    ops.deleteExpenseIncome(id, institutionId)

  // Exam Marks with auto grading
  suspend fun saveExamMark(
    id: String,
    institutionId: String,
    examId: String,
    examTitle: String,
    studentId: String,
    studentName: String,
    subjectName: String,
    obtained: Int,
    maxMarks: Int,
  ): Result<ExamMarkEntity> {
    if (studentName.isBlank() || subjectName.isBlank() || maxMarks <= 0 || obtained < 0 || obtained > maxMarks) {
      return Result.failure(IllegalArgumentException("Enter valid marks between 0 and $maxMarks."))
    }
    val pct = (obtained * 100.0) / maxMarks
    val grade =
      when {
        pct >= 90 -> "A+"
        pct >= 80 -> "A"
        pct >= 70 -> "B"
        pct >= 60 -> "C"
        pct >= 50 -> "D"
        else -> "F"
      }
    val entity =
      ExamMarkEntity(
        id = id.ifBlank { "mk_${UUID.randomUUID().toString().take(8)}" },
        institutionId = institutionId,
        examId = examId,
        examTitle = examTitle,
        studentId = studentId,
        studentName = studentName,
        subjectName = subjectName,
        obtainedMarks = obtained,
        maxMarks = maxMarks,
        grade = grade,
        remarks = if (grade == "F") "Needs Improvement" else "Passed",
        createdAt = System.currentTimeMillis(),
      )
    ops.upsertExamMark(entity)
    return Result.success(entity)
  }

  suspend fun deleteExamMark(id: String, institutionId: String) =
    ops.deleteExamMark(id, institutionId)

  // Departments & Programs
  suspend fun saveDepartmentProgram(item: DepartmentProgramEntity): Result<Unit> {
    if (item.name.isBlank()) return Result.failure(IllegalArgumentException("Department or program name is required."))
    ops.upsertDepartmentProgram(item)
    return Result.success(Unit)
  }

  suspend fun deleteDepartmentProgram(id: String, institutionId: String) =
    ops.deleteDepartmentProgram(id, institutionId)

  // Timetable
  suspend fun saveTimetableSlot(item: TimetableSlotEntity): Result<Unit> {
    if (item.subjectName.isBlank() || item.className.isBlank()) {
      return Result.failure(IllegalArgumentException("Class and subject are required."))
    }
    ops.upsertTimetableSlot(item)
    return Result.success(Unit)
  }

  suspend fun deleteTimetableSlot(id: String, institutionId: String) =
    ops.deleteTimetableSlot(id, institutionId)

  // Library with transactional issue/return stock tracking
  suspend fun saveLibraryBook(item: LibraryBookEntity): Result<Unit> {
    if (item.title.isBlank() || item.totalCopies <= 0) {
      return Result.failure(IllegalArgumentException("Book title and valid copy count are required."))
    }
    ops.upsertLibraryBook(item)
    return Result.success(Unit)
  }

  suspend fun deleteLibraryBook(id: String, institutionId: String) =
    ops.deleteLibraryBook(id, institutionId)

  suspend fun issueLibraryBook(
    institutionId: String,
    book: LibraryBookEntity,
    borrowerName: String,
    issueDate: String,
    dueDate: String,
  ): Result<Unit> {
    if (borrowerName.isBlank()) return Result.failure(IllegalArgumentException("Borrower name is required."))
    if (book.availableCopies <= 0) return Result.failure(IllegalArgumentException("No available copies in shelf."))
    db.withTransaction {
      ops.upsertLibraryBook(book.copy(availableCopies = book.availableCopies - 1))
      ops.upsertLibraryIssue(
        LibraryIssueEntity(
          id = "iss_${UUID.randomUUID().toString().take(8)}",
          institutionId = institutionId,
          bookId = book.id,
          bookTitle = book.title,
          borrowerName = borrowerName.trim(),
          issueDate = issueDate,
          dueDate = dueDate,
          returnDate = "",
          fineAmount = 0L,
          status = "Issued",
          createdAt = System.currentTimeMillis(),
        )
      )
    }
    return Result.success(Unit)
  }

  suspend fun returnLibraryIssue(issue: LibraryIssueEntity, returnDate: String, fineAmount: Long): Result<Unit> {
    db.withTransaction {
      ops.upsertLibraryIssue(issue.copy(returnDate = returnDate, fineAmount = fineAmount, status = "Returned"))
      val book = ops.getLibraryBookById(issue.bookId, issue.institutionId)
      if (book != null) {
        ops.upsertLibraryBook(book.copy(availableCopies = (book.availableCopies + 1).coerceAtMost(book.totalCopies)))
      }
    }
    return Result.success(Unit)
  }

  suspend fun deleteLibraryIssue(id: String, institutionId: String) =
    ops.deleteLibraryIssue(id, institutionId)

  // Transport
  suspend fun saveTransportRoute(item: TransportRouteEntity): Result<Unit> {
    if (item.routeName.isBlank() || item.vehicleNumber.isBlank()) {
      return Result.failure(IllegalArgumentException("Route name and vehicle number are required."))
    }
    ops.upsertTransportRoute(item)
    return Result.success(Unit)
  }

  suspend fun deleteTransportRoute(id: String, institutionId: String) =
    ops.deleteTransportRoute(id, institutionId)

  // Hostel
  suspend fun saveHostelRoom(item: HostelRoomEntity): Result<Unit> {
    if (item.roomNumber.isBlank() || item.capacity <= 0) {
      return Result.failure(IllegalArgumentException("Room number and capacity are required."))
    }
    ops.upsertHostelRoom(item)
    return Result.success(Unit)
  }

  suspend fun deleteHostelRoom(id: String, institutionId: String) =
    ops.deleteHostelRoom(id, institutionId)

  suspend fun saveHostelResident(item: HostelResidentEntity): Result<Unit> {
    if (item.studentName.isBlank()) {
      return Result.failure(IllegalArgumentException("Resident student name is required."))
    }
    ops.upsertHostelResident(item)
    return Result.success(Unit)
  }

  suspend fun deleteHostelResident(id: String, institutionId: String) =
    ops.deleteHostelResident(id, institutionId)

  // HR & Payroll & Leave
  suspend fun savePayrollRecord(item: PayrollRecordEntity): Result<Unit> {
    if (item.employeeName.isBlank() || item.basicSalary <= 0L) {
      return Result.failure(IllegalArgumentException("Employee name and basic salary are required."))
    }
    val net = (item.basicSalary + item.allowances - item.deductions).coerceAtLeast(0L)
    ops.upsertPayroll(item.copy(netSalary = net))
    return Result.success(Unit)
  }

  suspend fun deletePayrollRecord(id: String, institutionId: String) =
    ops.deletePayroll(id, institutionId)

  suspend fun saveLeaveRequest(item: LeaveRequestEntity): Result<Unit> {
    if (item.applicantName.isBlank()) return Result.failure(IllegalArgumentException("Applicant name required."))
    ops.upsertLeaveRequest(item)
    return Result.success(Unit)
  }

  suspend fun deleteLeaveRequest(id: String, institutionId: String) =
    ops.deleteLeaveRequest(id, institutionId)

  // Messages
  suspend fun saveMessage(item: InternalMessageEntity): Result<Unit> {
    if (item.subject.isBlank() || item.body.isBlank()) {
      return Result.failure(IllegalArgumentException("Message subject and body are required."))
    }
    ops.upsertMessage(item)
    return Result.success(Unit)
  }

  suspend fun markMessageRead(msg: InternalMessageEntity) =
    ops.upsertMessage(msg.copy(isRead = true))

  suspend fun deleteMessage(id: String, institutionId: String) =
    ops.deleteMessage(id, institutionId)

  // Certificates & Documents
  suspend fun saveCertificate(item: CertificateRecordEntity): Result<Unit> {
    if (item.recipientName.isBlank()) return Result.failure(IllegalArgumentException("Recipient name required."))
    ops.upsertCertificate(item)
    return Result.success(Unit)
  }

  suspend fun deleteCertificate(id: String, institutionId: String) =
    ops.deleteCertificate(id, institutionId)

  suspend fun saveLocalDocument(item: LocalDocumentEntity): Result<Unit> {
    if (item.title.isBlank()) return Result.failure(IllegalArgumentException("Document title required."))
    ops.upsertDocument(item)
    return Result.success(Unit)
  }

  suspend fun deleteLocalDocument(id: String, institutionId: String) =
    ops.deleteDocument(id, institutionId)

  // Events
  suspend fun saveEvent(item: EventEntity): Result<Unit> {
    if (item.title.isBlank()) return Result.failure(IllegalArgumentException("Event title required."))
    ops.upsertEvent(item)
    return Result.success(Unit)
  }

  suspend fun deleteEvent(id: String, institutionId: String) =
    ops.deleteEvent(id, institutionId)

  // Complaints
  suspend fun saveComplaint(item: ComplaintEntity): Result<Unit> {
    if (item.subject.isBlank() || item.details.isBlank()) {
      return Result.failure(IllegalArgumentException("Subject and details are required."))
    }
    ops.upsertComplaint(item)
    return Result.success(Unit)
  }

  suspend fun deleteComplaint(id: String, institutionId: String) =
    ops.deleteComplaint(id, institutionId)
}
