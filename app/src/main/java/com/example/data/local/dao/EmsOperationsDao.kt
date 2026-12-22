package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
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
import com.example.data.local.entity.TimetableSlotEntity
import com.example.data.local.entity.TransportRouteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EmsOperationsDao {
  // Admissions
  @Query("SELECT * FROM admissions WHERE institutionId = :institutionId ORDER BY createdAt DESC")
  fun observeAdmissions(institutionId: String): Flow<List<AdmissionEntity>>

  @Query("SELECT * FROM admissions ORDER BY createdAt DESC")
  suspend fun getAllAdmissionsSnapshot(): List<AdmissionEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAdmission(item: AdmissionEntity)

  @Query("DELETE FROM admissions WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteAdmission(id: String, institutionId: String)

  // Attendance
  @Query("SELECT * FROM attendance_records WHERE institutionId = :institutionId ORDER BY createdAt DESC")
  fun observeAttendance(institutionId: String): Flow<List<AttendanceRecordEntity>>

  @Query("SELECT * FROM attendance_records WHERE institutionId = :institutionId AND personId = :personId")
  suspend fun getAttendanceForPerson(institutionId: String, personId: String): List<AttendanceRecordEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAttendance(item: AttendanceRecordEntity)

  @Query("DELETE FROM attendance_records WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteAttendance(id: String, institutionId: String)

  // Fees & Accounts
  @Query("SELECT * FROM fee_structures WHERE institutionId = :institutionId ORDER BY className ASC")
  fun observeFeeStructures(institutionId: String): Flow<List<FeeStructureEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertFeeStructure(item: FeeStructureEntity)

  @Query("DELETE FROM fee_structures WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteFeeStructure(id: String, institutionId: String)

  @Query("SELECT * FROM fee_transactions WHERE institutionId = :institutionId ORDER BY createdAt DESC")
  fun observeFeeTransactions(institutionId: String): Flow<List<FeeTransactionEntity>>

  @Query("SELECT * FROM fee_transactions WHERE institutionId = :institutionId AND billingMonth = :billingMonth")
  suspend fun getFeeTransactionsByMonth(institutionId: String, billingMonth: String): List<FeeTransactionEntity>

  @Query("SELECT * FROM fee_transactions ORDER BY createdAt DESC")
  suspend fun getAllFeeTransactionsSnapshot(): List<FeeTransactionEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertFeeTransaction(item: FeeTransactionEntity)

  @Query("DELETE FROM fee_transactions WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteFeeTransaction(id: String, institutionId: String)

  @Query("SELECT * FROM expense_income WHERE institutionId = :institutionId ORDER BY createdAt DESC")
  fun observeExpenseIncome(institutionId: String): Flow<List<ExpenseIncomeEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertExpenseIncome(item: ExpenseIncomeEntity)

  @Query("DELETE FROM expense_income WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteExpenseIncome(id: String, institutionId: String)

  // Exam Marks
  @Query("SELECT * FROM exam_marks WHERE institutionId = :institutionId ORDER BY createdAt DESC")
  fun observeExamMarks(institutionId: String): Flow<List<ExamMarkEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertExamMark(item: ExamMarkEntity)

  @Query("DELETE FROM exam_marks WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteExamMark(id: String, institutionId: String)

  // Departments & Programs
  @Query("SELECT * FROM departments_programs WHERE institutionId = :institutionId ORDER BY name ASC")
  fun observeDepartmentsPrograms(institutionId: String): Flow<List<DepartmentProgramEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertDepartmentProgram(item: DepartmentProgramEntity)

  @Query("DELETE FROM departments_programs WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteDepartmentProgram(id: String, institutionId: String)

  // Timetable
  @Query("SELECT * FROM timetable_slots WHERE institutionId = :institutionId ORDER BY createdAt ASC")
  fun observeTimetable(institutionId: String): Flow<List<TimetableSlotEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertTimetableSlot(item: TimetableSlotEntity)

  @Query("DELETE FROM timetable_slots WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteTimetableSlot(id: String, institutionId: String)

  // Library
  @Query("SELECT * FROM library_books WHERE institutionId = :institutionId ORDER BY title ASC")
  fun observeLibraryBooks(institutionId: String): Flow<List<LibraryBookEntity>>

  @Query("SELECT * FROM library_books ORDER BY title ASC")
  suspend fun getAllLibraryBooksSnapshot(): List<LibraryBookEntity>

  @Query("SELECT * FROM library_books WHERE id = :id AND institutionId = :institutionId LIMIT 1")
  suspend fun getLibraryBookById(id: String, institutionId: String): LibraryBookEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertLibraryBook(item: LibraryBookEntity)

  @Query("DELETE FROM library_books WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteLibraryBook(id: String, institutionId: String)

  @Query("SELECT * FROM library_issues WHERE institutionId = :institutionId ORDER BY createdAt DESC")
  fun observeLibraryIssues(institutionId: String): Flow<List<LibraryIssueEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertLibraryIssue(item: LibraryIssueEntity)

  @Query("DELETE FROM library_issues WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteLibraryIssue(id: String, institutionId: String)

  // Transport
  @Query("SELECT * FROM transport_routes WHERE institutionId = :institutionId ORDER BY routeName ASC")
  fun observeTransportRoutes(institutionId: String): Flow<List<TransportRouteEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertTransportRoute(item: TransportRouteEntity)

  @Query("DELETE FROM transport_routes WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteTransportRoute(id: String, institutionId: String)

  // Hostel
  @Query("SELECT * FROM hostel_rooms WHERE institutionId = :institutionId ORDER BY roomNumber ASC")
  fun observeHostelRooms(institutionId: String): Flow<List<HostelRoomEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertHostelRoom(item: HostelRoomEntity)

  @Query("DELETE FROM hostel_rooms WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteHostelRoom(id: String, institutionId: String)

  @Query("SELECT * FROM hostel_residents WHERE institutionId = :institutionId ORDER BY createdAt DESC")
  fun observeHostelResidents(institutionId: String): Flow<List<HostelResidentEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertHostelResident(item: HostelResidentEntity)

  @Query("DELETE FROM hostel_residents WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteHostelResident(id: String, institutionId: String)

  // HR & Payroll & Leave
  @Query("SELECT * FROM payroll_records WHERE institutionId = :institutionId ORDER BY createdAt DESC")
  fun observePayroll(institutionId: String): Flow<List<PayrollRecordEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPayroll(item: PayrollRecordEntity)

  @Query("DELETE FROM payroll_records WHERE id = :id AND institutionId = :institutionId")
  suspend fun deletePayroll(id: String, institutionId: String)

  @Query("SELECT * FROM leave_requests WHERE institutionId = :institutionId ORDER BY createdAt DESC")
  fun observeLeaveRequests(institutionId: String): Flow<List<LeaveRequestEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertLeaveRequest(item: LeaveRequestEntity)

  @Query("DELETE FROM leave_requests WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteLeaveRequest(id: String, institutionId: String)

  // Communication
  @Query("SELECT * FROM internal_messages WHERE institutionId = :institutionId ORDER BY createdAt DESC")
  fun observeMessages(institutionId: String): Flow<List<InternalMessageEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMessage(item: InternalMessageEntity)

  @Query("DELETE FROM internal_messages WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteMessage(id: String, institutionId: String)

  // Certificates & Documents
  @Query("SELECT * FROM certificates WHERE institutionId = :institutionId ORDER BY createdAt DESC")
  fun observeCertificates(institutionId: String): Flow<List<CertificateRecordEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCertificate(item: CertificateRecordEntity)

  @Query("DELETE FROM certificates WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteCertificate(id: String, institutionId: String)

  @Query("SELECT * FROM local_documents WHERE institutionId = :institutionId ORDER BY createdAt DESC")
  fun observeDocuments(institutionId: String): Flow<List<LocalDocumentEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertDocument(item: LocalDocumentEntity)

  @Query("DELETE FROM local_documents WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteDocument(id: String, institutionId: String)

  // Events
  @Query("SELECT * FROM events WHERE institutionId = :institutionId ORDER BY createdAt DESC")
  fun observeEvents(institutionId: String): Flow<List<EventEntity>>

  @Query("SELECT * FROM events ORDER BY createdAt DESC")
  suspend fun getAllEventsSnapshot(): List<EventEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertEvent(item: EventEntity)

  @Query("DELETE FROM events WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteEvent(id: String, institutionId: String)

  // Complaints
  @Query("SELECT * FROM complaints WHERE institutionId = :institutionId ORDER BY createdAt DESC")
  fun observeComplaints(institutionId: String): Flow<List<ComplaintEntity>>

  @Query("SELECT * FROM complaints ORDER BY createdAt DESC")
  suspend fun getAllComplaintsSnapshot(): List<ComplaintEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertComplaint(item: ComplaintEntity)

  @Query("DELETE FROM complaints WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteComplaint(id: String, institutionId: String)
}
