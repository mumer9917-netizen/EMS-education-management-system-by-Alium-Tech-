package com.example.ui.screens.dashboard

import androidx.compose.runtime.Composable
import com.example.domain.model.EmsModule
import com.example.ui.screens.modules.AcademicsModuleScreen
import com.example.ui.screens.modules.AdmissionsModuleScreen
import com.example.ui.screens.modules.AttendanceModuleScreen
import com.example.ui.screens.modules.CertificatesModuleScreen
import com.example.ui.screens.modules.CommunicationAndNoticesScreen
import com.example.ui.screens.modules.ComplaintsModuleScreen
import com.example.ui.screens.modules.EventsModuleScreen
import com.example.ui.screens.modules.ExamsResultsModuleScreen
import com.example.ui.screens.modules.FeesAccountsModuleScreen
import com.example.ui.screens.modules.HostelModuleScreen
import com.example.ui.screens.modules.HrPayrollModuleScreen
import com.example.ui.screens.modules.LibraryModuleScreen
import com.example.ui.screens.modules.ReportsAnalyticsModuleScreen
import com.example.ui.screens.modules.StudentsModuleScreen
import com.example.ui.screens.modules.TeachersAndStaffModuleScreen
import com.example.ui.screens.modules.TimetableModuleScreen
import com.example.ui.screens.modules.TransportModuleScreen
import com.example.ui.viewmodel.EmsMainViewModel
import com.example.ui.viewmodel.EmsModulesViewModel
import com.example.ui.viewmodel.EmsOperationsUiState
import com.example.ui.viewmodel.EmsWorkspaceUiState

@Composable
fun ModuleDetailScreen(
  module: EmsModule,
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  mainViewModel: EmsMainViewModel,
  modulesViewModel: EmsModulesViewModel,
  onBackClick: () -> Unit,
) {
  when (module) {
    EmsModule.STUDENTS ->
      StudentsModuleScreen(uiState, opsState, mainViewModel, modulesViewModel, onBackClick)

    EmsModule.TEACHERS ->
      TeachersAndStaffModuleScreen(uiState, mainViewModel, onBackClick)

    EmsModule.ADMISSIONS ->
      AdmissionsModuleScreen(uiState, opsState, modulesViewModel, onBackClick)

    EmsModule.ATTENDANCE ->
      AttendanceModuleScreen(uiState, opsState, modulesViewModel, onBackClick)

    EmsModule.FEES_ACCOUNTS ->
      FeesAccountsModuleScreen(uiState, opsState, modulesViewModel, onBackClick)

    EmsModule.EXAMS_RESULTS ->
      ExamsResultsModuleScreen(uiState, opsState, mainViewModel, modulesViewModel, onBackClick)

    EmsModule.ACADEMICS ->
      AcademicsModuleScreen(uiState, opsState, mainViewModel, modulesViewModel, initialTab = "Classes", onBackClick = onBackClick)

    EmsModule.ACADEMIC_RESOURCES ->
      AcademicsModuleScreen(uiState, opsState, mainViewModel, modulesViewModel, initialTab = "Courses", onBackClick = onBackClick)

    EmsModule.TIMETABLE ->
      TimetableModuleScreen(uiState, opsState, modulesViewModel, onBackClick)

    EmsModule.LIBRARY ->
      LibraryModuleScreen(uiState, opsState, modulesViewModel, onBackClick)

    EmsModule.TRANSPORT ->
      TransportModuleScreen(uiState, opsState, modulesViewModel, onBackClick)

    EmsModule.HOSTEL ->
      HostelModuleScreen(uiState, opsState, modulesViewModel, onBackClick)

    EmsModule.HR_PAYROLL ->
      HrPayrollModuleScreen(uiState, opsState, modulesViewModel, onBackClick)

    EmsModule.COMMUNICATION ->
      CommunicationAndNoticesScreen(uiState, opsState, mainViewModel, modulesViewModel, initialTab = "Messages", onBackClick = onBackClick)

    EmsModule.NOTIFICATIONS ->
      CommunicationAndNoticesScreen(uiState, opsState, mainViewModel, modulesViewModel, initialTab = "Notices", onBackClick = onBackClick)

    EmsModule.REPORTS_ANALYTICS ->
      ReportsAnalyticsModuleScreen(uiState, opsState, onBackClick)

    EmsModule.CERTIFICATES ->
      CertificatesModuleScreen(uiState, opsState, modulesViewModel, onBackClick)

    EmsModule.EVENTS ->
      EventsModuleScreen(uiState, opsState, modulesViewModel, onBackClick)

    EmsModule.COMPLAINTS ->
      ComplaintsModuleScreen(uiState, opsState, modulesViewModel, onBackClick)
  }
}
