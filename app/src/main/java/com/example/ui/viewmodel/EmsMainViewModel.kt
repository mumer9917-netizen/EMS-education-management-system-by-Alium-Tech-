package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.EmsDatabase
import com.example.data.local.EmsDatabaseProvider
import com.example.data.local.entity.ClassEntity
import com.example.data.local.entity.CourseEntity
import com.example.data.local.entity.ExamSummaryEntity
import com.example.data.local.entity.NoticeEntity
import com.example.data.local.entity.StaffEntity
import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.TeacherEntity
import com.example.data.preferences.EmsPreferencesManager
import com.example.data.repository.EmsRepository
import com.example.domain.model.AppLanguage
import com.example.domain.model.EmsModule
import com.example.domain.model.EmsRole
import com.example.domain.model.InstitutionType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EmsMainViewModel(
  private val repository: EmsRepository,
  private val database: EmsDatabase,
) : ViewModel() {

  private val _isSeeded = MutableStateFlow(false)
  private val _authOpState = MutableStateFlow<AuthOperationState>(AuthOperationState.Idle)
  val authOpState: StateFlow<AuthOperationState> = _authOpState.asStateFlow()

  private val _recoveryEmail = MutableStateFlow("")

  init {
    viewModelScope.launch {
      repository.initializeApp()
      _isSeeded.value = true
    }
  }

  fun getDatabase(): EmsDatabase = database

  @OptIn(ExperimentalCoroutinesApi::class)
  private val coreScopedData =
    repository.preferencesFlow.flatMapLatest { prefs ->
      val instId = prefs.activeInstitutionId
      combine(
        repository.observeInstitution(instId),
        repository.observeStudents(instId),
        repository.observeTeachers(instId),
        repository.observeClasses(instId),
        repository.observeCourses(instId),
        repository.observeNotices(instId),
        repository.observeExams(instId),
        repository.observeDashboardMetrics(instId),
      ) { array ->
        @Suppress("UNCHECKED_CAST")
        CoreBundle(
          activeInstitution = array[0] as com.example.domain.model.Institution?,
          students = array[1] as List<com.example.domain.model.StudentRecord>,
          teachers = array[2] as List<com.example.domain.model.TeacherRecord>,
          classes = array[3] as List<com.example.domain.model.ClassSummary>,
          courses = array[4] as List<com.example.domain.model.CourseRecord>,
          notices = array[5] as List<com.example.domain.model.NoticeItem>,
          exams = array[6] as List<com.example.domain.model.ExamSummary>,
          metrics = array[7] as com.example.domain.model.DashboardMetrics,
        )
      }
    }

  @OptIn(ExperimentalCoroutinesApi::class)
  private val entityScopedData =
    repository.preferencesFlow.flatMapLatest { prefs ->
      val instId = prefs.activeInstitutionId
      combine(
        repository.observeTeacherEntities(instId),
        repository.observeStaffEntities(instId),
        repository.observeClassEntities(instId),
        repository.observeSubjects(instId),
      ) { teachers, staff, classes, subjects ->
        EntityBundle(teachers, staff, classes, subjects)
      }
    }

  val uiState: StateFlow<EmsWorkspaceUiState> =
    combine(
      _isSeeded,
      repository.preferencesFlow,
      repository.observeAllInstitutions(),
      repository.observeCurrentUser(),
      coreScopedData,
      entityScopedData,
      _recoveryEmail,
    ) { values ->
      val seeded = values[0] as Boolean
      val prefs = values[1] as com.example.data.preferences.EmsAppPreferences
      @Suppress("UNCHECKED_CAST")
      val institutions = values[2] as List<com.example.domain.model.Institution>
      val currentUser = values[3] as com.example.domain.model.EmsUser?
      val core = values[4] as CoreBundle
      val entities = values[5] as EntityBundle
      val recovery = values[6] as String

      EmsWorkspaceUiState(
        isInitialized = seeded,
        preferences = prefs,
        institutions = institutions,
        activeInstitution = core.activeInstitution ?: institutions.firstOrNull(),
        currentUser = currentUser,
        students = core.students,
        teachers = core.teachers,
        teacherEntities = entities.teachers,
        staffEntities = entities.staff,
        classes = core.classes,
        classEntities = entities.classes,
        subjects = entities.subjects,
        courses = core.courses,
        notices = core.notices,
        exams = core.exams,
        metrics = core.metrics,
        recoveryEmail = recovery,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000L),
      initialValue = EmsWorkspaceUiState(),
    )

  fun clearAuthMessage() {
    _authOpState.value = AuthOperationState.Idle
  }

  fun selectInstitution(institutionId: String) {
    viewModelScope.launch { repository.selectInstitution(institutionId) }
  }

  fun selectInstitutionType(
    type: InstitutionType,
    onExistingFound: () -> Unit = {},
    onNeedsRegistration: () -> Unit = {},
  ) {
    viewModelScope.launch {
      val existing = repository.selectInstitutionByType(type)
      repository.markOnboardingCompleted()
      if (existing != null) onExistingFound() else onNeedsRegistration()
    }
  }

  fun login(emailOrUsername: String, password: String, rememberMe: Boolean, onSuccess: () -> Unit) {
    viewModelScope.launch {
      _authOpState.value = AuthOperationState.Loading
      repository
        .loginWithCredentials(emailOrUsername, password, rememberMe)
        .onSuccess {
          _authOpState.value = AuthOperationState.Idle
          onSuccess()
        }
        .onFailure { err ->
          _authOpState.value = AuthOperationState.Error(err.message ?: "Login failed.")
        }
    }
  }

  fun quickDemoLogin(role: EmsRole, onSuccess: () -> Unit) {
    viewModelScope.launch {
      _authOpState.value = AuthOperationState.Loading
      val instId = uiState.value.activeInstitution?.id ?: ""
      repository
        .quickLoginAsRole(instId, role)
        .onSuccess {
          _authOpState.value = AuthOperationState.Idle
          onSuccess()
        }
        .onFailure { err ->
          _authOpState.value = AuthOperationState.Error(err.message ?: "Unable to switch role.")
        }
    }
  }

  fun register(
    fullName: String,
    email: String,
    phone: String,
    password: String,
    confirmPassword: String,
    role: EmsRole,
    institutionId: String,
    onSuccess: (needsProfileSetup: Boolean) -> Unit,
  ) {
    if (password != confirmPassword) {
      _authOpState.value = AuthOperationState.Error("Passwords do not match.")
      return
    }
    viewModelScope.launch {
      _authOpState.value = AuthOperationState.Loading
      repository
        .registerUser(fullName, email, phone, password, role, institutionId)
        .onSuccess { user ->
          _authOpState.value = AuthOperationState.Idle
          onSuccess(!user.isProfileComplete)
        }
        .onFailure { err ->
          _authOpState.value = AuthOperationState.Error(err.message ?: "Registration failed.")
        }
    }
  }

  fun requestPasswordRecovery(email: String, onVerified: () -> Unit) {
    viewModelScope.launch {
      _authOpState.value = AuthOperationState.Loading
      repository
        .verifyAccountForRecovery(email)
        .onSuccess { verifiedEmail ->
          _recoveryEmail.value = verifiedEmail
          _authOpState.value =
            AuthOperationState.SuccessMessage("Offline recovery PIN code: 482910 for $verifiedEmail.")
          onVerified()
        }
        .onFailure { err ->
          _authOpState.value = AuthOperationState.Error(err.message ?: "Account lookup failed.")
        }
    }
  }

  fun resetPassword(
    verificationCode: String,
    newPassword: String,
    confirmPassword: String,
    onSuccess: () -> Unit,
  ) {
    if (verificationCode.trim().length < 4) {
      _authOpState.value = AuthOperationState.Error("Enter the verification code (e.g. 482910).")
      return
    }
    if (newPassword != confirmPassword) {
      _authOpState.value = AuthOperationState.Error("Passwords do not match.")
      return
    }
    val email = _recoveryEmail.value
    if (email.isBlank()) {
      _authOpState.value = AuthOperationState.Error("No recovery email verified. Restart forgot password.")
      return
    }
    viewModelScope.launch {
      _authOpState.value = AuthOperationState.Loading
      repository
        .resetPassword(email, newPassword)
        .onSuccess {
          _authOpState.value =
            AuthOperationState.SuccessMessage("Password updated locally. You can now sign in.")
          onSuccess()
        }
        .onFailure { err ->
          _authOpState.value = AuthOperationState.Error(err.message ?: "Reset failed.")
        }
    }
  }

  fun changePassword(currentPass: String, newPass: String, onResult: (Result<Unit>) -> Unit) {
    val userId = uiState.value.currentUser?.id ?: return
    viewModelScope.launch { onResult(repository.changePassword(userId, currentPass, newPass)) }
  }

  fun setLocalPinLock(pin: String?, onResult: (Result<Unit>) -> Unit) {
    viewModelScope.launch { onResult(repository.setLocalPinLock(pin)) }
  }

  suspend fun verifyLocalPin(candidate: String): Boolean = repository.verifyLocalPin(candidate)

  fun saveInstitutionSetup(
    institutionId: String?,
    name: String,
    type: InstitutionType,
    motto: String,
    email: String,
    phone: String,
    address: String,
    sessionName: String,
    enabledModules: Set<EmsModule>,
    principalName: String = "",
    logoPath: String = "",
    onSuccess: () -> Unit,
  ) {
    viewModelScope.launch {
      _authOpState.value = AuthOperationState.Loading
      repository
        .saveInstitutionSetup(
          institutionId = institutionId,
          name = name,
          type = type,
          motto = motto,
          email = email,
          phone = phone,
          address = address,
          sessionName = sessionName,
          enabledModules = enabledModules,
          principalName = principalName,
          logoPath = logoPath,
        )
        .onSuccess {
          _authOpState.value = AuthOperationState.SuccessMessage("Institution configuration saved locally.")
          onSuccess()
        }
        .onFailure { err ->
          _authOpState.value = AuthOperationState.Error(err.message ?: "Unable to save setup.")
        }
    }
  }

  fun deleteInstitution(institutionId: String, onDeleted: () -> Unit = {}) {
    viewModelScope.launch {
      repository.deleteInstitution(institutionId)
      onDeleted()
    }
  }

  fun saveProfileSetup(
    fullName: String,
    phone: String,
    qualificationOrGrade: String,
    onSuccess: () -> Unit,
  ) {
    val userId = uiState.value.currentUser?.id ?: return
    viewModelScope.launch {
      _authOpState.value = AuthOperationState.Loading
      repository
        .saveUserProfile(userId, fullName, phone, qualificationOrGrade)
        .onSuccess {
          _authOpState.value = AuthOperationState.SuccessMessage("Profile updated.")
          onSuccess()
        }
        .onFailure { err ->
          _authOpState.value = AuthOperationState.Error(err.message ?: "Profile save failed.")
        }
    }
  }

  fun saveStudent(
    id: String,
    rollNumber: String,
    fullName: String,
    className: String,
    guardianName: String,
    guardianPhone: String,
    attendanceRate: Int,
    feePaid: Long,
    feeDue: Long,
    overallScore: Double,
    status: String,
    photoPath: String = "",
    monthlyFee: Long = 5000L,
    gender: String = "Male",
    dateOfBirth: String = "",
    address: String = "",
    onResult: (Result<Unit>) -> Unit,
  ) {
    val instId = uiState.value.activeInstitution?.id ?: return
    viewModelScope.launch {
      onResult(
        repository.saveStudent(
          id = id,
          institutionId = instId,
          rollNumber = rollNumber,
          fullName = fullName,
          className = className,
          guardianName = guardianName,
          guardianPhone = guardianPhone,
          attendanceRate = attendanceRate,
          feePaid = feePaid,
          feeDue = feeDue,
          overallScore = overallScore,
          status = status,
          photoPath = photoPath,
          monthlyFee = monthlyFee,
          gender = gender,
          dateOfBirth = dateOfBirth,
          address = address,
        )
      )
    }
  }

  fun promoteOrTransferStudent(
    studentId: String,
    newClassName: String,
    newStatus: String,
    onResult: (Result<Unit>) -> Unit,
  ) {
    val instId = uiState.value.activeInstitution?.id ?: return
    viewModelScope.launch {
      onResult(repository.promoteOrTransferStudent(instId, studentId, newClassName, newStatus))
    }
  }

  fun deleteStudent(id: String) {
    val instId = uiState.value.activeInstitution?.id ?: return
    viewModelScope.launch { repository.deleteStudent(id, instId) }
  }

  fun saveTeacher(entity: TeacherEntity, onResult: (Result<Unit>) -> Unit) {
    viewModelScope.launch { onResult(repository.saveTeacher(entity)) }
  }

  fun deleteTeacher(id: String) {
    val instId = uiState.value.activeInstitution?.id ?: return
    viewModelScope.launch { repository.deleteTeacher(id, instId) }
  }

  fun saveStaff(entity: StaffEntity, onResult: (Result<Unit>) -> Unit) {
    viewModelScope.launch { onResult(repository.saveStaff(entity)) }
  }

  fun deleteStaff(id: String) {
    val instId = uiState.value.activeInstitution?.id ?: return
    viewModelScope.launch { repository.deleteStaff(id, instId) }
  }

  fun saveClassAndSection(
    classId: String,
    className: String,
    gradeLevel: String,
    capacity: Int,
    sectionName: String,
    onResult: (Result<Unit>) -> Unit,
  ) {
    val instId = uiState.value.activeInstitution?.id ?: return
    viewModelScope.launch {
      onResult(repository.saveClassAndSection(classId, instId, className, gradeLevel, capacity, sectionName))
    }
  }

  fun deleteClass(id: String) {
    val instId = uiState.value.activeInstitution?.id ?: return
    viewModelScope.launch { repository.deleteClass(id, instId) }
  }

  fun saveSubject(entity: SubjectEntity, onResult: (Result<Unit>) -> Unit) {
    viewModelScope.launch { onResult(repository.saveSubject(entity)) }
  }

  fun deleteSubject(id: String) {
    val instId = uiState.value.activeInstitution?.id ?: return
    viewModelScope.launch { repository.deleteSubject(id, instId) }
  }

  fun saveCourse(entity: CourseEntity, onResult: (Result<Unit>) -> Unit) {
    viewModelScope.launch { onResult(repository.saveCourse(entity)) }
  }

  fun deleteCourse(id: String) {
    val instId = uiState.value.activeInstitution?.id ?: return
    viewModelScope.launch { repository.deleteCourse(id, instId) }
  }

  fun saveExam(entity: ExamSummaryEntity, onResult: (Result<Unit>) -> Unit) {
    viewModelScope.launch { onResult(repository.saveExam(entity)) }
  }

  fun deleteExam(id: String) {
    val instId = uiState.value.activeInstitution?.id ?: return
    viewModelScope.launch { repository.deleteExam(id, instId) }
  }

  fun saveNotice(entity: NoticeEntity, onResult: (Result<Unit>) -> Unit) {
    viewModelScope.launch { onResult(repository.saveNotice(entity)) }
  }

  fun deleteNotice(id: String) {
    val instId = uiState.value.activeInstitution?.id ?: return
    viewModelScope.launch { repository.deleteNotice(id, instId) }
  }

  fun switchRole(role: EmsRole) {
    val instId = uiState.value.activeInstitution?.id ?: return
    viewModelScope.launch { repository.switchRoleForPreview(instId, role) }
  }

  fun markNoticeRead(noticeId: String) {
    val instId = uiState.value.activeInstitution?.id ?: return
    viewModelScope.launch { repository.markNoticeRead(instId, noticeId) }
  }

  fun setDarkTheme(enabled: Boolean) {
    viewModelScope.launch { repository.setDarkTheme(enabled) }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { repository.setLanguage(language) }
  }

  fun markOnboardingCompleted() {
    viewModelScope.launch { repository.markOnboardingCompleted() }
  }

  fun logout(onLoggedOut: () -> Unit) {
    viewModelScope.launch {
      repository.logout()
      onLoggedOut()
    }
  }

  private data class CoreBundle(
    val activeInstitution: com.example.domain.model.Institution?,
    val students: List<com.example.domain.model.StudentRecord>,
    val teachers: List<com.example.domain.model.TeacherRecord>,
    val classes: List<com.example.domain.model.ClassSummary>,
    val courses: List<com.example.domain.model.CourseRecord>,
    val notices: List<com.example.domain.model.NoticeItem>,
    val exams: List<com.example.domain.model.ExamSummary>,
    val metrics: com.example.domain.model.DashboardMetrics,
  )

  private data class EntityBundle(
    val teachers: List<TeacherEntity>,
    val staff: List<StaffEntity>,
    val classes: List<ClassEntity>,
    val subjects: List<SubjectEntity>,
  )

  companion object {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
      initializer {
        val app =
          checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
        val db = EmsDatabaseProvider.get(app)
        val prefs = EmsPreferencesManager(app)
        EmsMainViewModel(EmsRepository(db, prefs), db)
      }
    }
  }
}
