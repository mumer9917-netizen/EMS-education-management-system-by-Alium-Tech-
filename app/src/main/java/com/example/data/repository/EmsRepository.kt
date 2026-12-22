package com.example.data.repository

import com.example.data.local.EmsDatabase
import com.example.data.local.EmsDatabaseSeeder
import com.example.data.local.PasswordHasher
import com.example.data.local.entity.AcademicSessionEntity
import com.example.data.local.entity.ClassEntity
import com.example.data.local.entity.CourseEntity
import com.example.data.local.entity.ExamSummaryEntity
import com.example.data.local.entity.InstitutionEntity
import com.example.data.local.entity.NoticeEntity
import com.example.data.local.entity.SectionEntity
import com.example.data.local.entity.StaffEntity
import com.example.data.local.entity.StudentEntity
import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.TeacherEntity
import com.example.data.local.entity.UserEntity
import com.example.data.preferences.EmsAppPreferences
import com.example.data.preferences.EmsPreferencesManager
import com.example.domain.model.AppLanguage
import com.example.domain.model.ClassSummary
import com.example.domain.model.CourseRecord
import com.example.domain.model.DashboardMetrics
import com.example.domain.model.EmsModule
import com.example.domain.model.EmsRole
import com.example.domain.model.EmsUser
import com.example.domain.model.ExamSummary
import com.example.domain.model.Institution
import com.example.domain.model.InstitutionType
import com.example.domain.model.NoticeItem
import com.example.domain.model.StudentRecord
import com.example.domain.model.TeacherRecord
import com.example.security.KeystoreCryptoManager
import java.util.UUID
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class EmsRepository(
  private val db: EmsDatabase,
  private val prefs: EmsPreferencesManager,
) {
  private val institutionDao = db.institutionDao()
  private val authDao = db.authAndRoleDao()
  private val recordsDao = db.academicRecordsDao()

  val preferencesFlow: Flow<EmsAppPreferences> = prefs.preferencesFlow

  suspend fun initializeApp() {
    EmsDatabaseSeeder(db).seedIfEmpty()
    institutionDao.deleteUniversityInstitutions()
    val institutions = institutionDao.getAllInstitutionsSnapshot()
    val currentPrefs = prefs.preferencesFlow.first()
    val validInstId =
      institutions.firstOrNull { it.id == currentPrefs.activeInstitutionId }?.id
        ?: institutions.firstOrNull()?.id
        ?: ""
    if (validInstId != currentPrefs.activeInstitutionId) {
      prefs.setActiveInstitution(validInstId)
    }
    val activeUid = currentPrefs.activeUserId
    if (!activeUid.isNullOrBlank() && authDao.getUserById(activeUid) == null) {
      prefs.setActiveUser(null)
    }
  }

  fun observeAllInstitutions(): Flow<List<Institution>> =
    institutionDao.observeAllInstitutions().map { list -> list.map { it.toDomain() } }

  fun observeInstitution(institutionId: String): Flow<Institution?> =
    institutionDao.observeInstitutionById(institutionId).map { it?.toDomain() }

  @OptIn(ExperimentalCoroutinesApi::class)
  fun observeCurrentUser(): Flow<EmsUser?> =
    prefs.preferencesFlow.flatMapLatest { appPrefs ->
      val uid = appPrefs.activeUserId
      if (uid.isNullOrBlank()) flowOf(null) else authDao.observeUserById(uid).map { it?.toDomain() }
    }

  fun observeStudents(institutionId: String): Flow<List<StudentRecord>> =
    recordsDao.observeStudents(institutionId).map { list ->
      list.map {
        StudentRecord(
          id = it.id,
          institutionId = it.institutionId,
          rollNumber = it.rollNumber,
          fullName = it.fullName,
          className = it.className,
          guardianName = it.guardianName,
          guardianPhone = it.guardianPhone,
          attendanceRate = it.attendanceRate,
          feePaid = it.feePaid,
          feeDue = it.feeDue,
          overallScore = it.overallScore,
          status = it.status,
          photoPath = it.photoPath,
          monthlyFee = it.monthlyFee,
          gender = it.gender,
          dateOfBirth = it.dateOfBirth,
          address = it.address,
        )
      }
    }

  fun observeTeachers(institutionId: String): Flow<List<TeacherRecord>> =
    recordsDao.observeTeachers(institutionId).map { list ->
      list.map {
        TeacherRecord(
          id = it.id,
          institutionId = it.institutionId,
          employeeCode = it.employeeCode,
          fullName = it.fullName,
          department = it.department,
          qualification = it.qualification,
          phone = it.phone,
        )
      }
    }

  fun observeTeacherEntities(institutionId: String): Flow<List<TeacherEntity>> =
    recordsDao.observeTeachers(institutionId)

  fun observeStaffEntities(institutionId: String): Flow<List<StaffEntity>> =
    recordsDao.observeStaff(institutionId)

  fun observeClassEntities(institutionId: String): Flow<List<ClassEntity>> =
    recordsDao.observeClasses(institutionId)

  fun observeSectionEntities(institutionId: String): Flow<List<SectionEntity>> =
    recordsDao.observeSections(institutionId)

  fun observeSubjects(institutionId: String): Flow<List<SubjectEntity>> =
    recordsDao.observeSubjects(institutionId)

  fun observeClasses(institutionId: String): Flow<List<ClassSummary>> =
    combine(
      recordsDao.observeClasses(institutionId),
      recordsDao.observeSections(institutionId),
    ) { classes, sections ->
      classes.map { cls ->
        val secNames = sections.filter { it.classId == cls.id }.joinToString(", ") { it.name }
        ClassSummary(
          id = cls.id,
          institutionId = cls.institutionId,
          name = cls.name,
          sectionName = secNames.ifBlank { cls.gradeLevel },
          capacity = cls.capacity,
        )
      }
    }

  fun observeCourses(institutionId: String): Flow<List<CourseRecord>> =
    recordsDao.observeCourses(institutionId).map { list ->
      list.map {
        CourseRecord(
          id = it.id,
          institutionId = it.institutionId,
          code = it.code,
          title = it.title,
          department = it.department,
          credits = it.credits,
        )
      }
    }

  fun observeNotices(institutionId: String): Flow<List<NoticeItem>> =
    recordsDao.observeNotices(institutionId).map { list ->
      list.map {
        NoticeItem(
          id = it.id,
          institutionId = it.institutionId,
          title = it.title,
          category = it.category,
          dateLabel = it.dateLabel,
          accentHex = it.accentHex,
          isRead = it.isRead,
        )
      }
    }

  fun observeExams(institutionId: String): Flow<List<ExamSummary>> =
    recordsDao.observeExams(institutionId).map { list ->
      list.map {
        ExamSummary(
          id = it.id,
          institutionId = it.institutionId,
          title = it.title,
          examDate = it.examDate,
          className = it.className,
          status = it.status,
          averageScore = it.averageScore,
        )
      }
    }

  fun observeDashboardMetrics(institutionId: String): Flow<DashboardMetrics> =
    combine(
      recordsDao.observeStudents(institutionId),
      recordsDao.observeTeachers(institutionId),
      recordsDao.observeClasses(institutionId),
    ) { students, teachers, classes ->
      val avgAttendance =
        if (students.isEmpty()) 0 else students.map { it.attendanceRate }.average().toInt()
      val totalCollected = students.sumOf { it.feePaid }
      val totalDue = students.sumOf { it.feeDue }
      val avgSuccess =
        if (students.isEmpty()) 0 else students.map { it.overallScore }.average().toInt().coerceIn(0, 100)

      DashboardMetrics(
        totalStudents = students.size,
        totalTeachers = teachers.size,
        totalClasses = classes.size,
        averageAttendance = avgAttendance,
        totalFeeCollected = totalCollected,
        totalFeeDue = totalDue,
        successRate = avgSuccess,
        pendingSyncCount = 0,
      )
    }

  // Auth & Local Security
  suspend fun loginWithCredentials(
    emailOrUsername: String,
    password: String,
    rememberMe: Boolean,
  ): Result<EmsUser> {
    val cleanEmail = emailOrUsername.trim().lowercase()
    if (cleanEmail.isBlank() || password.isBlank()) {
      return Result.failure(IllegalArgumentException("Please enter your email/username and password."))
    }
    val user = authDao.findUserByEmail(cleanEmail)
      ?: return Result.failure(IllegalArgumentException("No account found for $cleanEmail."))
    if (user.passwordHash != PasswordHasher.hash(password)) {
      return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
    }
    prefs.setActiveInstitution(user.institutionId)
    prefs.setActiveUser(user.id, if (rememberMe) cleanEmail else "")
    prefs.setOnboardingCompleted(true)
    return Result.success(user.toDomain())
  }

  suspend fun quickLoginAsRole(institutionId: String, role: EmsRole): Result<EmsUser> {
    if (institutionId.isBlank() || institutionDao.getInstitutionById(institutionId) == null) {
      return Result.failure(IllegalStateException("Please register or select an institution first."))
    }
    val existingForRole = authDao.findFirstUserForRole(institutionId, role.name)
    val user =
      existingForRole
        ?: run {
          val now = System.currentTimeMillis()
          val newUser =
            UserEntity(
              id = "usr_${UUID.randomUUID().toString().take(8)}",
              institutionId = institutionId,
              fullName = role.title,
              email = "${role.name.lowercase()}.${institutionId.takeLast(4)}@campus.local",
              phone = "",
              passwordHash = PasswordHasher.hash(UUID.randomUUID().toString()),
              role = role.name,
              qualificationOrGrade = role.description,
              isProfileComplete = true,
              createdAt = now,
              updatedAt = now,
            )
          authDao.upsertUser(newUser)
          newUser
        }
    prefs.setActiveInstitution(user.institutionId)
    prefs.setActiveUser(user.id, user.email)
    prefs.setOnboardingCompleted(true)
    return Result.success(user.toDomain())
  }

  suspend fun registerUser(
    fullName: String,
    email: String,
    phone: String,
    password: String,
    role: EmsRole,
    institutionId: String,
  ): Result<EmsUser> {
    val cleanName = fullName.trim()
    val cleanEmail = email.trim().lowercase()
    val cleanPhone = phone.trim()
    if (cleanName.length < 2) {
      return Result.failure(IllegalArgumentException("Full name must be at least 2 characters."))
    }
    if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
      return Result.failure(IllegalArgumentException("Please enter a valid email address."))
    }
    if (password.length < 6) {
      return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
    }
    if (authDao.findUserByEmail(cleanEmail) != null) {
      return Result.failure(IllegalArgumentException("An account with this email already exists."))
    }

    val now = System.currentTimeMillis()
    val entity =
      UserEntity(
        id = "usr_${UUID.randomUUID().toString().take(10)}",
        institutionId = institutionId,
        fullName = cleanName,
        email = cleanEmail,
        phone = cleanPhone.ifBlank { "+92 300 0000000" },
        passwordHash = PasswordHasher.hash(password),
        role = role.name,
        qualificationOrGrade = role.title,
        isProfileComplete = false,
        createdAt = now,
        updatedAt = now,
      )
    authDao.upsertUser(entity)
    prefs.setActiveInstitution(institutionId)
    prefs.setActiveUser(entity.id, cleanEmail)
    prefs.setOnboardingCompleted(true)
    return Result.success(entity.toDomain())
  }

  suspend fun verifyAccountForRecovery(email: String): Result<String> {
    val cleanEmail = email.trim().lowercase()
    if (!cleanEmail.contains("@")) {
      return Result.failure(IllegalArgumentException("Please enter a valid registered email address."))
    }
    val user = authDao.findUserByEmail(cleanEmail)
      ?: return Result.failure(IllegalArgumentException("No account found with $cleanEmail."))
    return Result.success(user.email)
  }

  suspend fun resetPassword(email: String, newPassword: String): Result<Unit> {
    if (newPassword.length < 6) {
      return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
    }
    val user = authDao.findUserByEmail(email.trim().lowercase())
      ?: return Result.failure(IllegalArgumentException("Account could not be found."))
    authDao.updateUser(
      user.copy(passwordHash = PasswordHasher.hash(newPassword), updatedAt = System.currentTimeMillis())
    )
    return Result.success(Unit)
  }

  suspend fun changePassword(userId: String, currentPass: String, newPass: String): Result<Unit> {
    val user = authDao.getUserById(userId)
      ?: return Result.failure(IllegalArgumentException("Active account not found."))
    if (user.passwordHash != PasswordHasher.hash(currentPass)) {
      return Result.failure(IllegalArgumentException("Current password is incorrect."))
    }
    if (newPass.length < 6) {
      return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
    }
    authDao.updateUser(
      user.copy(passwordHash = PasswordHasher.hash(newPass), updatedAt = System.currentTimeMillis())
    )
    return Result.success(Unit)
  }

  suspend fun setLocalPinLock(pin: String?): Result<Unit> {
    if (pin.isNullOrBlank()) {
      prefs.setPinLock(false, "")
      return Result.success(Unit)
    }
    if (pin.length !in 4..6 || !pin.all { it.isDigit() }) {
      return Result.failure(IllegalArgumentException("PIN must be 4 to 6 digits."))
    }
    val encrypted = KeystoreCryptoManager.encryptText(pin)
    prefs.setPinLock(true, encrypted)
    return Result.success(Unit)
  }

  suspend fun verifyLocalPin(candidate: String): Boolean {
    val current = prefs.preferencesFlow.first()
    if (!current.isPinLockEnabled) return true
    return KeystoreCryptoManager.verifyEncryptedSecret(candidate, current.encryptedPin)
  }

  suspend fun selectInstitution(institutionId: String) {
    prefs.setActiveInstitution(institutionId)
  }

  suspend fun selectInstitutionByType(type: InstitutionType): Institution? {
    val existing =
      institutionDao.getAllInstitutionsSnapshot().firstOrNull { it.type == type.name }
    if (existing != null) {
      prefs.setActiveInstitution(existing.id)
      return existing.toDomain()
    }
    return null
  }

  suspend fun saveInstitutionSetup(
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
  ): Result<Institution> {
    val cleanName = name.trim()
    if (cleanName.length < 3) {
      return Result.failure(IllegalArgumentException("Institution name must be at least 3 characters."))
    }
    if (principalName.trim().length < 2) {
      return Result.failure(IllegalArgumentException("Principal / Director name is required."))
    }
    if (address.trim().length < 3) {
      return Result.failure(IllegalArgumentException("Complete campus address is required."))
    }
    if (phone.trim().length < 6) {
      return Result.failure(IllegalArgumentException("Valid contact phone number is required."))
    }
    val modulesToSave = enabledModules.ifEmpty { type.defaultModules }
    val now = System.currentTimeMillis()
    val targetId = institutionId?.takeIf { it.isNotBlank() } ?: "inst_${UUID.randomUUID().toString().take(8)}"
    val existing = institutionDao.getInstitutionById(targetId)
    val entity =
      InstitutionEntity(
        id = targetId,
        name = cleanName,
        type = type.name,
        motto = motto.trim(),
        email = email.trim(),
        phone = phone.trim(),
        address = address.trim(),
        activeSessionName = sessionName.trim().ifBlank { "2026 - 2027" },
        enabledModulesCsv = modulesToSave.joinToString(",") { it.name },
        createdAt = existing?.createdAt ?: now,
        updatedAt = now,
        principalName = principalName.trim(),
        logoPath = logoPath.trim(),
      )
    institutionDao.upsertInstitution(entity)
    institutionDao.insertSessions(
      listOf(
        AcademicSessionEntity(
          id = "sess_${targetId.takeLast(6)}",
          institutionId = targetId,
          name = entity.activeSessionName,
          startDate = "2026",
          endDate = "2027",
          isCurrent = true,
          createdAt = now,
        )
      )
    )
    prefs.setActiveInstitution(targetId)
    prefs.setOnboardingCompleted(true)
    return Result.success(entity.toDomain())
  }

  suspend fun deleteInstitution(institutionId: String) {
    institutionDao.deleteInstitutionById(institutionId)
    val remaining = institutionDao.getAllInstitutionsSnapshot()
    val currentPrefs = prefs.preferencesFlow.first()
    if (currentPrefs.activeInstitutionId == institutionId) {
      prefs.setActiveInstitution(remaining.firstOrNull()?.id ?: "")
    }
    val activeUid = currentPrefs.activeUserId
    if (!activeUid.isNullOrBlank() && authDao.getUserById(activeUid) == null) {
      prefs.setActiveUser(null)
    }
  }

  suspend fun saveUserProfile(
    userId: String,
    fullName: String,
    phone: String,
    qualificationOrGrade: String,
  ): Result<EmsUser> {
    if (fullName.trim().length < 2) {
      return Result.failure(IllegalArgumentException("Name cannot be empty."))
    }
    val current = authDao.getUserById(userId)
      ?: return Result.failure(IllegalArgumentException("Active user not found."))
    val updated =
      current.copy(
        fullName = fullName.trim(),
        phone = phone.trim().ifBlank { current.phone },
        qualificationOrGrade = qualificationOrGrade.trim().ifBlank { current.qualificationOrGrade },
        isProfileComplete = true,
        updatedAt = System.currentTimeMillis(),
      )
    authDao.updateUser(updated)
    return Result.success(updated.toDomain())
  }

  suspend fun switchRoleForPreview(institutionId: String, role: EmsRole): Result<EmsUser> =
    quickLoginAsRole(institutionId, role)

  // Core Entity CRUD
  suspend fun saveStudent(
    id: String,
    institutionId: String,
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
  ): Result<Unit> {
    if (fullName.trim().length < 2 || rollNumber.trim().isBlank()) {
      return Result.failure(IllegalArgumentException("Student name and roll number are required."))
    }
    val now = System.currentTimeMillis()
    val entity =
      StudentEntity(
        id = id.ifBlank { "stu_${UUID.randomUUID().toString().take(8)}" },
        institutionId = institutionId,
        userId = null,
        rollNumber = rollNumber.trim(),
        fullName = fullName.trim(),
        classId = "cls_custom",
        className = className.trim().ifBlank { "General" },
        sectionId = null,
        guardianId = null,
        guardianName = guardianName.trim().ifBlank { "Guardian" },
        guardianPhone = guardianPhone.trim(),
        attendanceRate = attendanceRate.coerceIn(0, 100),
        feePaid = feePaid.coerceAtLeast(0L),
        feeDue = feeDue.coerceAtLeast(0L),
        overallScore = overallScore.coerceIn(0.0, 100.0),
        status = status.ifBlank { "Active" },
        createdAt = now,
        photoPath = photoPath,
        monthlyFee = monthlyFee.coerceAtLeast(0L),
        gender = gender.ifBlank { "Male" },
        dateOfBirth = dateOfBirth.trim(),
        address = address.trim(),
      )
    recordsDao.upsertStudent(entity)
    return Result.success(Unit)
  }

  suspend fun promoteOrTransferStudent(
    institutionId: String,
    studentId: String,
    newClassName: String,
    newStatus: String,
  ): Result<Unit> {
    val existing = recordsDao.getStudentById(studentId, institutionId)
      ?: return Result.failure(IllegalArgumentException("Student record not found."))
    recordsDao.upsertStudent(
      existing.copy(
        className = newClassName.trim().ifBlank { existing.className },
        status = newStatus.trim().ifBlank { existing.status },
      )
    )
    return Result.success(Unit)
  }

  suspend fun deleteStudent(id: String, institutionId: String) =
    recordsDao.deleteStudent(id, institutionId)

  suspend fun saveTeacher(entity: TeacherEntity): Result<Unit> {
    if (entity.fullName.trim().length < 2 || entity.employeeCode.isBlank()) {
      return Result.failure(IllegalArgumentException("Teacher name and code are required."))
    }
    recordsDao.upsertTeacher(entity)
    return Result.success(Unit)
  }

  suspend fun deleteTeacher(id: String, institutionId: String) =
    recordsDao.deleteTeacher(id, institutionId)

  suspend fun saveStaff(entity: StaffEntity): Result<Unit> {
    if (entity.fullName.trim().length < 2 || entity.employeeCode.isBlank()) {
      return Result.failure(IllegalArgumentException("Staff name and code are required."))
    }
    recordsDao.upsertStaff(entity)
    return Result.success(Unit)
  }

  suspend fun deleteStaff(id: String, institutionId: String) =
    recordsDao.deleteStaff(id, institutionId)

  suspend fun saveClassAndSection(
    classId: String,
    institutionId: String,
    className: String,
    gradeLevel: String,
    capacity: Int,
    sectionName: String,
  ): Result<Unit> {
    if (className.trim().length < 2) {
      return Result.failure(IllegalArgumentException("Class name is required."))
    }
    val now = System.currentTimeMillis()
    val cid = classId.ifBlank { "cls_${UUID.randomUUID().toString().take(8)}" }
    recordsDao.upsertClass(
      ClassEntity(cid, institutionId, "sess_01", className.trim(), gradeLevel.trim(), capacity.coerceAtLeast(1), now)
    )
    if (sectionName.isNotBlank()) {
      recordsDao.upsertSection(
        SectionEntity("sec_${cid.takeLast(6)}", institutionId, cid, sectionName.trim(), null, now)
      )
    }
    return Result.success(Unit)
  }

  suspend fun deleteClass(id: String, institutionId: String) =
    recordsDao.deleteClass(id, institutionId)

  suspend fun saveSubject(entity: SubjectEntity): Result<Unit> {
    if (entity.name.trim().length < 2) {
      return Result.failure(IllegalArgumentException("Subject name is required."))
    }
    recordsDao.upsertSubject(entity)
    return Result.success(Unit)
  }

  suspend fun deleteSubject(id: String, institutionId: String) =
    recordsDao.deleteSubject(id, institutionId)

  suspend fun saveCourse(entity: CourseEntity): Result<Unit> {
    if (entity.title.trim().length < 2 || entity.code.isBlank()) {
      return Result.failure(IllegalArgumentException("Course code and title are required."))
    }
    recordsDao.upsertCourse(entity)
    return Result.success(Unit)
  }

  suspend fun deleteCourse(id: String, institutionId: String) =
    recordsDao.deleteCourse(id, institutionId)

  suspend fun saveExam(entity: ExamSummaryEntity): Result<Unit> {
    if (entity.title.trim().length < 2) {
      return Result.failure(IllegalArgumentException("Exam title is required."))
    }
    recordsDao.upsertExam(entity)
    return Result.success(Unit)
  }

  suspend fun deleteExam(id: String, institutionId: String) =
    recordsDao.deleteExam(id, institutionId)

  suspend fun saveNotice(entity: NoticeEntity): Result<Unit> {
    if (entity.title.trim().length < 2) {
      return Result.failure(IllegalArgumentException("Announcement title is required."))
    }
    recordsDao.upsertNotice(entity)
    return Result.success(Unit)
  }

  suspend fun deleteNotice(id: String, institutionId: String) =
    recordsDao.deleteNotice(id, institutionId)

  suspend fun markNoticeRead(institutionId: String, noticeId: String) =
    recordsDao.markNoticeRead(noticeId, institutionId)

  suspend fun setDarkTheme(enabled: Boolean) = prefs.setDarkTheme(enabled)

  suspend fun setLanguage(language: AppLanguage) = prefs.setLanguage(language)

  suspend fun markOnboardingCompleted() = prefs.setOnboardingCompleted(true)

  suspend fun logout() = prefs.setActiveUser(null)

  private fun InstitutionEntity.toDomain(): Institution {
    val modules =
      enabledModulesCsv
        .split(",")
        .mapNotNull { EmsModule.fromNameOrNull(it.trim()) }
        .toSet()
        .ifEmpty { InstitutionType.fromNameOrDefault(type).defaultModules }
    return Institution(
      id = id,
      name = name,
      type = InstitutionType.fromNameOrDefault(type),
      motto = motto,
      email = email,
      phone = phone,
      address = address,
      activeSessionName = activeSessionName,
      enabledModules = modules,
      createdAt = createdAt,
      updatedAt = updatedAt,
      principalName = principalName,
      logoPath = logoPath,
    )
  }

  private fun UserEntity.toDomain(): EmsUser =
    EmsUser(
      id = id,
      institutionId = institutionId,
      fullName = fullName,
      email = email,
      phone = phone,
      role = EmsRole.fromNameOrDefault(role),
      qualificationOrGrade = qualificationOrGrade,
      isProfileComplete = isProfileComplete,
      createdAt = createdAt,
    )
}
