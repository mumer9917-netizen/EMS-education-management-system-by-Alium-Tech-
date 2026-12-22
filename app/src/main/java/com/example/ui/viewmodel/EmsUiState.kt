package com.example.ui.viewmodel

import com.example.data.local.entity.AdmissionEntity
import com.example.data.local.entity.AttendanceRecordEntity
import com.example.data.local.entity.CertificateRecordEntity
import com.example.data.local.entity.ClassEntity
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
import com.example.data.local.entity.StaffEntity
import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.TeacherEntity
import com.example.data.local.entity.TimetableSlotEntity
import com.example.data.local.entity.TransportRouteEntity
import com.example.data.preferences.EmsAppPreferences
import com.example.domain.model.ClassSummary
import com.example.domain.model.CourseRecord
import com.example.domain.model.DashboardMetrics
import com.example.domain.model.EmsUser
import com.example.domain.model.ExamSummary
import com.example.domain.model.Institution
import com.example.domain.model.NoticeItem
import com.example.domain.model.StudentRecord
import com.example.domain.model.TeacherRecord

sealed interface AuthOperationState {
  data object Idle : AuthOperationState

  data object Loading : AuthOperationState

  data class Error(val message: String) : AuthOperationState

  data class SuccessMessage(val message: String) : AuthOperationState
}

data class EmsWorkspaceUiState(
  val isInitialized: Boolean = false,
  val preferences: EmsAppPreferences = EmsAppPreferences(),
  val institutions: List<Institution> = emptyList(),
  val activeInstitution: Institution? = null,
  val currentUser: EmsUser? = null,
  val students: List<StudentRecord> = emptyList(),
  val teachers: List<TeacherRecord> = emptyList(),
  val teacherEntities: List<TeacherEntity> = emptyList(),
  val staffEntities: List<StaffEntity> = emptyList(),
  val classes: List<ClassSummary> = emptyList(),
  val classEntities: List<ClassEntity> = emptyList(),
  val subjects: List<SubjectEntity> = emptyList(),
  val courses: List<CourseRecord> = emptyList(),
  val notices: List<NoticeItem> = emptyList(),
  val exams: List<ExamSummary> = emptyList(),
  val metrics: DashboardMetrics = DashboardMetrics(0, 0, 0, 96, 0L, 0L, 98, 0),
  val recoveryEmail: String = "",
)

data class EmsOperationsUiState(
  val admissions: List<AdmissionEntity> = emptyList(),
  val attendance: List<AttendanceRecordEntity> = emptyList(),
  val feeStructures: List<FeeStructureEntity> = emptyList(),
  val feeTransactions: List<FeeTransactionEntity> = emptyList(),
  val expenseIncome: List<ExpenseIncomeEntity> = emptyList(),
  val examMarks: List<ExamMarkEntity> = emptyList(),
  val departmentsPrograms: List<DepartmentProgramEntity> = emptyList(),
  val timetableSlots: List<TimetableSlotEntity> = emptyList(),
  val libraryBooks: List<LibraryBookEntity> = emptyList(),
  val libraryIssues: List<LibraryIssueEntity> = emptyList(),
  val transportRoutes: List<TransportRouteEntity> = emptyList(),
  val hostelRooms: List<HostelRoomEntity> = emptyList(),
  val hostelResidents: List<HostelResidentEntity> = emptyList(),
  val payrollRecords: List<PayrollRecordEntity> = emptyList(),
  val leaveRequests: List<LeaveRequestEntity> = emptyList(),
  val messages: List<InternalMessageEntity> = emptyList(),
  val certificates: List<CertificateRecordEntity> = emptyList(),
  val documents: List<LocalDocumentEntity> = emptyList(),
  val events: List<EventEntity> = emptyList(),
  val complaints: List<ComplaintEntity> = emptyList(),
)
