package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.EmsDatabaseProvider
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
import com.example.data.preferences.EmsPreferencesManager
import com.example.data.repository.EmsOperationsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EmsModulesViewModel(
  private val opsRepo: EmsOperationsRepository,
  private val prefs: EmsPreferencesManager,
) : ViewModel() {

  @OptIn(ExperimentalCoroutinesApi::class)
  private val bundleA =
    prefs.preferencesFlow.flatMapLatest { p ->
      val instId = p.activeInstitutionId
      combine(
        opsRepo.observeAdmissions(instId),
        opsRepo.observeAttendance(instId),
        opsRepo.observeFeeStructures(instId),
        opsRepo.observeFeeTransactions(instId),
        opsRepo.observeExpenseIncome(instId),
        opsRepo.observeExamMarks(instId),
        opsRepo.observeDepartmentsPrograms(instId),
      ) { arr ->
        @Suppress("UNCHECKED_CAST")
        BundleA(
          admissions = arr[0] as List<AdmissionEntity>,
          attendance = arr[1] as List<AttendanceRecordEntity>,
          feeStructures = arr[2] as List<FeeStructureEntity>,
          feeTransactions = arr[3] as List<FeeTransactionEntity>,
          expenseIncome = arr[4] as List<ExpenseIncomeEntity>,
          examMarks = arr[5] as List<ExamMarkEntity>,
          departmentsPrograms = arr[6] as List<DepartmentProgramEntity>,
        )
      }
    }

  @OptIn(ExperimentalCoroutinesApi::class)
  private val bundleB =
    prefs.preferencesFlow.flatMapLatest { p ->
      val instId = p.activeInstitutionId
      combine(
        opsRepo.observeTimetable(instId),
        opsRepo.observeLibraryBooks(instId),
        opsRepo.observeLibraryIssues(instId),
        opsRepo.observeTransportRoutes(instId),
        opsRepo.observeHostelRooms(instId),
        opsRepo.observeHostelResidents(instId),
        opsRepo.observePayroll(instId),
      ) { arr ->
        @Suppress("UNCHECKED_CAST")
        BundleB(
          timetableSlots = arr[0] as List<TimetableSlotEntity>,
          libraryBooks = arr[1] as List<LibraryBookEntity>,
          libraryIssues = arr[2] as List<LibraryIssueEntity>,
          transportRoutes = arr[3] as List<TransportRouteEntity>,
          hostelRooms = arr[4] as List<HostelRoomEntity>,
          hostelResidents = arr[5] as List<HostelResidentEntity>,
          payrollRecords = arr[6] as List<PayrollRecordEntity>,
        )
      }
    }

  @OptIn(ExperimentalCoroutinesApi::class)
  private val bundleC =
    prefs.preferencesFlow.flatMapLatest { p ->
      val instId = p.activeInstitutionId
      combine(
        opsRepo.observeLeaveRequests(instId),
        opsRepo.observeMessages(instId),
        opsRepo.observeCertificates(instId),
        opsRepo.observeDocuments(instId),
        opsRepo.observeEvents(instId),
        opsRepo.observeComplaints(instId),
      ) { arr ->
        @Suppress("UNCHECKED_CAST")
        BundleC(
          leaveRequests = arr[0] as List<LeaveRequestEntity>,
          messages = arr[1] as List<InternalMessageEntity>,
          certificates = arr[2] as List<CertificateRecordEntity>,
          documents = arr[3] as List<LocalDocumentEntity>,
          events = arr[4] as List<EventEntity>,
          complaints = arr[5] as List<ComplaintEntity>,
        )
      }
    }

  val opsState: StateFlow<EmsOperationsUiState> =
    combine(bundleA, bundleB, bundleC) { a, b, c ->
      EmsOperationsUiState(
        admissions = a.admissions,
        attendance = a.attendance,
        feeStructures = a.feeStructures,
        feeTransactions = a.feeTransactions,
        expenseIncome = a.expenseIncome,
        examMarks = a.examMarks,
        departmentsPrograms = a.departmentsPrograms,
        timetableSlots = b.timetableSlots,
        libraryBooks = b.libraryBooks,
        libraryIssues = b.libraryIssues,
        transportRoutes = b.transportRoutes,
        hostelRooms = b.hostelRooms,
        hostelResidents = b.hostelResidents,
        payrollRecords = b.payrollRecords,
        leaveRequests = c.leaveRequests,
        messages = c.messages,
        certificates = c.certificates,
        documents = c.documents,
        events = c.events,
        complaints = c.complaints,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000L),
      initialValue = EmsOperationsUiState(),
    )

  fun saveAdmission(item: AdmissionEntity, onResult: (Result<Unit>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.saveAdmission(item)) }

  fun approveAdmission(item: AdmissionEntity, onResult: (Result<String>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.approveAdmissionAndEnroll(item)) }

  fun rejectAdmission(item: AdmissionEntity) =
    viewModelScope.launch { opsRepo.rejectAdmission(item) }

  fun deleteAdmission(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deleteAdmission(id, instId) }

  fun markAttendance(item: AttendanceRecordEntity, onResult: (Result<Unit>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.markAttendance(item)) }

  fun markBatchAttendance(items: List<AttendanceRecordEntity>, onResult: (Result<Int>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.markBatchAttendance(items)) }

  fun deleteAttendance(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deleteAttendance(id, instId) }

  fun saveFeeStructure(item: FeeStructureEntity, onResult: (Result<Unit>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.saveFeeStructure(item)) }

  fun deleteFeeStructure(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deleteFeeStructure(id, instId) }

  fun recordFeePayment(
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
    onResult: (Result<FeeTransactionEntity>) -> Unit,
  ) = viewModelScope.launch {
    onResult(
      opsRepo.recordFeePayment(
        institutionId,
        studentId,
        studentName,
        amountPaid,
        discount,
        scholarshipNote,
        paymentMethod,
        dateLabel,
        billingMonth,
        feeStatus,
      )
    )
  }

  fun generateMonthlyVouchers(
    institutionId: String,
    billingMonth: String,
    dateLabel: String,
    onResult: (Result<Int>) -> Unit,
  ) = viewModelScope.launch {
    onResult(opsRepo.generateMonthlyVouchers(institutionId, billingMonth, dateLabel))
  }

  fun deleteFeeTransaction(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deleteFeeTransaction(id, instId) }

  fun saveExpenseIncome(item: ExpenseIncomeEntity, onResult: (Result<Unit>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.saveExpenseIncome(item)) }

  fun deleteExpenseIncome(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deleteExpenseIncome(id, instId) }

  fun saveExamMark(
    id: String,
    institutionId: String,
    examId: String,
    examTitle: String,
    studentId: String,
    studentName: String,
    subjectName: String,
    obtained: Int,
    maxMarks: Int,
    onResult: (Result<ExamMarkEntity>) -> Unit,
  ) = viewModelScope.launch {
    onResult(opsRepo.saveExamMark(id, institutionId, examId, examTitle, studentId, studentName, subjectName, obtained, maxMarks))
  }

  fun deleteExamMark(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deleteExamMark(id, instId) }

  fun saveDepartmentProgram(item: DepartmentProgramEntity, onResult: (Result<Unit>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.saveDepartmentProgram(item)) }

  fun deleteDepartmentProgram(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deleteDepartmentProgram(id, instId) }

  fun saveTimetableSlot(item: TimetableSlotEntity, onResult: (Result<Unit>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.saveTimetableSlot(item)) }

  fun deleteTimetableSlot(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deleteTimetableSlot(id, instId) }

  fun saveLibraryBook(item: LibraryBookEntity, onResult: (Result<Unit>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.saveLibraryBook(item)) }

  fun deleteLibraryBook(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deleteLibraryBook(id, instId) }

  fun issueBook(
    institutionId: String,
    book: LibraryBookEntity,
    borrowerName: String,
    issueDate: String,
    dueDate: String,
    onResult: (Result<Unit>) -> Unit,
  ) = viewModelScope.launch {
    onResult(opsRepo.issueLibraryBook(institutionId, book, borrowerName, issueDate, dueDate))
  }

  fun returnBook(issue: LibraryIssueEntity, returnDate: String, fineAmount: Long, onResult: (Result<Unit>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.returnLibraryIssue(issue, returnDate, fineAmount)) }

  fun deleteLibraryIssue(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deleteLibraryIssue(id, instId) }

  fun saveTransportRoute(item: TransportRouteEntity, onResult: (Result<Unit>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.saveTransportRoute(item)) }

  fun deleteTransportRoute(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deleteTransportRoute(id, instId) }

  fun saveHostelRoom(item: HostelRoomEntity, onResult: (Result<Unit>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.saveHostelRoom(item)) }

  fun deleteHostelRoom(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deleteHostelRoom(id, instId) }

  fun saveHostelResident(item: HostelResidentEntity, onResult: (Result<Unit>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.saveHostelResident(item)) }

  fun deleteHostelResident(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deleteHostelResident(id, instId) }

  fun savePayrollRecord(item: PayrollRecordEntity, onResult: (Result<Unit>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.savePayrollRecord(item)) }

  fun deletePayrollRecord(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deletePayrollRecord(id, instId) }

  fun saveLeaveRequest(item: LeaveRequestEntity, onResult: (Result<Unit>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.saveLeaveRequest(item)) }

  fun deleteLeaveRequest(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deleteLeaveRequest(id, instId) }

  fun saveMessage(item: InternalMessageEntity, onResult: (Result<Unit>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.saveMessage(item)) }

  fun markMessageRead(msg: InternalMessageEntity) =
    viewModelScope.launch { opsRepo.markMessageRead(msg) }

  fun deleteMessage(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deleteMessage(id, instId) }

  fun saveCertificate(item: CertificateRecordEntity, onResult: (Result<Unit>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.saveCertificate(item)) }

  fun deleteCertificate(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deleteCertificate(id, instId) }

  fun saveLocalDocument(item: LocalDocumentEntity, onResult: (Result<Unit>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.saveLocalDocument(item)) }

  fun deleteLocalDocument(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deleteLocalDocument(id, instId) }

  fun saveEvent(item: EventEntity, onResult: (Result<Unit>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.saveEvent(item)) }

  fun deleteEvent(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deleteEvent(id, instId) }

  fun saveComplaint(item: ComplaintEntity, onResult: (Result<Unit>) -> Unit) =
    viewModelScope.launch { onResult(opsRepo.saveComplaint(item)) }

  fun deleteComplaint(id: String, instId: String) =
    viewModelScope.launch { opsRepo.deleteComplaint(id, institutionId = instId) }

  private data class BundleA(
    val admissions: List<AdmissionEntity>,
    val attendance: List<AttendanceRecordEntity>,
    val feeStructures: List<FeeStructureEntity>,
    val feeTransactions: List<FeeTransactionEntity>,
    val expenseIncome: List<ExpenseIncomeEntity>,
    val examMarks: List<ExamMarkEntity>,
    val departmentsPrograms: List<DepartmentProgramEntity>,
  )

  private data class BundleB(
    val timetableSlots: List<TimetableSlotEntity>,
    val libraryBooks: List<LibraryBookEntity>,
    val libraryIssues: List<LibraryIssueEntity>,
    val transportRoutes: List<TransportRouteEntity>,
    val hostelRooms: List<HostelRoomEntity>,
    val hostelResidents: List<HostelResidentEntity>,
    val payrollRecords: List<PayrollRecordEntity>,
  )

  private data class BundleC(
    val leaveRequests: List<LeaveRequestEntity>,
    val messages: List<InternalMessageEntity>,
    val certificates: List<CertificateRecordEntity>,
    val documents: List<LocalDocumentEntity>,
    val events: List<EventEntity>,
    val complaints: List<ComplaintEntity>,
  )

  companion object {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
      initializer {
        val app =
          checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
        val db = EmsDatabaseProvider.get(app)
        val prefs = EmsPreferencesManager(app)
        EmsModulesViewModel(EmsOperationsRepository(db), prefs)
      }
    }
  }
}
