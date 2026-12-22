package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "admissions",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId")],
)
data class AdmissionEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val applicantName: String,
  val guardianName: String,
  val phone: String,
  val targetClass: String,
  val previousSchool: String,
  val documentsVerified: Boolean,
  val status: String, // Pending, Approved, Rejected, Enrolled
  val appliedDate: String,
  val notes: String,
  val createdAt: Long,
  val photoPath: String = "",
  val gender: String = "Male",
  val dateOfBirth: String = "",
  val address: String = "",
  val monthlyFee: Long = 5000L,
)

@Entity(
  tableName = "attendance_records",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId"), Index("personId")],
)
data class AttendanceRecordEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val personType: String, // Student, Staff
  val personId: String,
  val personName: String,
  val classOrDept: String,
  val dateLabel: String,
  val status: String, // Present, Absent, Late, Leave
  val remarks: String,
  val createdAt: Long,
)

@Entity(
  tableName = "fee_structures",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId")],
)
data class FeeStructureEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val title: String,
  val className: String,
  val amount: Long,
  val frequency: String, // Monthly, Term, Annual
  val createdAt: Long,
)

@Entity(
  tableName = "fee_transactions",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId"), Index("studentId")],
)
data class FeeTransactionEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val studentId: String,
  val studentName: String,
  val receiptNumber: String,
  val amountPaid: Long,
  val discount: Long,
  val scholarshipNote: String,
  val paymentMethod: String, // Cash, Bank Transfer, Cheque
  val dateLabel: String,
  val createdAt: Long,
  val billingMonth: String = "Dec 2026",
  val feeStatus: String = "Paid", // Paid, Partial, Pending
)

@Entity(
  tableName = "expense_income",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId")],
)
data class ExpenseIncomeEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val entryType: String, // Income, Expense
  val title: String,
  val category: String,
  val amount: Long,
  val dateLabel: String,
  val notes: String,
  val createdAt: Long,
)

@Entity(
  tableName = "exam_marks",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId"), Index("examId"), Index("studentId")],
)
data class ExamMarkEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val examId: String,
  val examTitle: String,
  val studentId: String,
  val studentName: String,
  val subjectName: String,
  val obtainedMarks: Int,
  val maxMarks: Int,
  val grade: String,
  val remarks: String,
  val createdAt: Long,
)

@Entity(
  tableName = "departments_programs",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId")],
)
data class DepartmentProgramEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val name: String,
  val programType: String, // Department, Program, Semester
  val headName: String,
  val semesterOrDuration: String,
  val createdAt: Long,
)

@Entity(
  tableName = "timetable_slots",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId")],
)
data class TimetableSlotEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val dayOfWeek: String, // Mon, Tue, Wed, Thu, Fri
  val timeSlot: String,
  val className: String,
  val subjectName: String,
  val teacherName: String,
  val roomName: String,
  val createdAt: Long,
)

@Entity(
  tableName = "library_books",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId")],
)
data class LibraryBookEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val isbn: String,
  val title: String,
  val author: String,
  val category: String,
  val totalCopies: Int,
  val availableCopies: Int,
  val shelfCode: String,
  val createdAt: Long,
)

@Entity(
  tableName = "library_issues",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId"), Index("bookId")],
)
data class LibraryIssueEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val bookId: String,
  val bookTitle: String,
  val borrowerName: String,
  val issueDate: String,
  val dueDate: String,
  val returnDate: String,
  val fineAmount: Long,
  val status: String, // Issued, Overdue, Returned
  val createdAt: Long,
)

@Entity(
  tableName = "transport_routes",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId")],
)
data class TransportRouteEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val routeName: String,
  val vehicleNumber: String,
  val driverName: String,
  val driverPhone: String,
  val assignedStudents: Int,
  val maintenanceStatus: String, // Active, Service Due, In Maintenance
  val monthlyFee: Long,
  val createdAt: Long,
)

@Entity(
  tableName = "hostel_rooms",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId")],
)
data class HostelRoomEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val blockName: String,
  val roomNumber: String,
  val capacity: Int,
  val occupiedCount: Int,
  val monthlyFee: Long,
  val status: String, // Available, Full, Maintenance
  val createdAt: Long,
)

@Entity(
  tableName = "hostel_residents",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId"), Index("roomId")],
)
data class HostelResidentEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val roomId: String,
  val roomNumber: String,
  val studentName: String,
  val rollNumber: String,
  val feeStatus: String, // Paid, Due
  val attendanceStatus: String, // Present, On Leave
  val createdAt: Long,
)

@Entity(
  tableName = "payroll_records",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId")],
)
data class PayrollRecordEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val employeeName: String,
  val roleTitle: String,
  val monthLabel: String,
  val basicSalary: Long,
  val allowances: Long,
  val deductions: Long,
  val netSalary: Long,
  val status: String, // Paid, Pending
  val createdAt: Long,
)

@Entity(
  tableName = "leave_requests",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId")],
)
data class LeaveRequestEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val applicantName: String,
  val applicantType: String, // Teacher, Staff, Student
  val leaveType: String, // Sick, Casual, Annual
  val dateRange: String,
  val reason: String,
  val status: String, // Pending, Approved, Rejected
  val createdAt: Long,
)

@Entity(
  tableName = "internal_messages",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId")],
)
data class InternalMessageEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val senderName: String,
  val recipientRole: String,
  val subject: String,
  val body: String,
  val dateLabel: String,
  val isRead: Boolean,
  val createdAt: Long,
)

@Entity(
  tableName = "certificates",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId")],
)
data class CertificateRecordEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val certificateType: String, // Character, Transfer, Bonafide, Custom
  val recipientName: String,
  val referenceNo: String,
  val issueDate: String,
  val remarks: String,
  val filePath: String,
  val createdAt: Long,
)

@Entity(
  tableName = "local_documents",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId")],
)
data class LocalDocumentEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val ownerId: String,
  val ownerType: String, // Student, Staff, Institution
  val title: String,
  val mimeType: String,
  val fileUriOrPath: String,
  val dateLabel: String,
  val createdAt: Long,
)

@Entity(
  tableName = "events",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId")],
)
data class EventEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val title: String,
  val category: String, // Academic, Holiday, Sports, Cultural
  val dateLabel: String,
  val venue: String,
  val description: String,
  val createdAt: Long,
)

@Entity(
  tableName = "complaints",
  foreignKeys = [ForeignKey(InstitutionEntity::class, ["id"], ["institutionId"], onDelete = ForeignKey.CASCADE)],
  indices = [Index("institutionId")],
)
data class ComplaintEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val submittedBy: String,
  val category: String, // Academics, Transport, Hostel, Facilities, Feedback
  val subject: String,
  val details: String,
  val status: String, // Open, In Review, Resolved
  val responseNote: String,
  val dateLabel: String,
  val createdAt: Long,
)
