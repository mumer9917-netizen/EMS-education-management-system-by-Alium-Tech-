package com.example.domain.model

data class Institution(
  val id: String,
  val name: String,
  val type: InstitutionType,
  val motto: String,
  val email: String,
  val phone: String,
  val address: String,
  val activeSessionName: String,
  val enabledModules: Set<EmsModule>,
  val createdAt: Long,
  val updatedAt: Long,
  val principalName: String = "",
  val logoPath: String = "",
)

data class EmsUser(
  val id: String,
  val institutionId: String,
  val fullName: String,
  val email: String,
  val phone: String,
  val role: EmsRole,
  val qualificationOrGrade: String,
  val isProfileComplete: Boolean,
  val createdAt: Long,
)

data class StudentRecord(
  val id: String,
  val institutionId: String,
  val rollNumber: String,
  val fullName: String,
  val className: String,
  val guardianName: String,
  val guardianPhone: String,
  val attendanceRate: Int,
  val feePaid: Long,
  val feeDue: Long,
  val overallScore: Double,
  val status: String,
  val photoPath: String = "",
  val monthlyFee: Long = 5000L,
  val gender: String = "Male",
  val dateOfBirth: String = "",
  val address: String = "",
)

data class TeacherRecord(
  val id: String,
  val institutionId: String,
  val employeeCode: String,
  val fullName: String,
  val department: String,
  val qualification: String,
  val phone: String,
)

data class ClassSummary(
  val id: String,
  val institutionId: String,
  val name: String,
  val sectionName: String,
  val capacity: Int,
)

data class CourseRecord(
  val id: String,
  val institutionId: String,
  val code: String,
  val title: String,
  val department: String,
  val credits: Int,
)

data class NoticeItem(
  val id: String,
  val institutionId: String,
  val title: String,
  val category: String,
  val dateLabel: String,
  val accentHex: Long,
  val isRead: Boolean,
)

data class ExamSummary(
  val id: String,
  val institutionId: String,
  val title: String,
  val examDate: String,
  val className: String,
  val status: String,
  val averageScore: Double,
)

data class DashboardMetrics(
  val totalStudents: Int,
  val totalTeachers: Int,
  val totalClasses: Int,
  val averageAttendance: Int,
  val totalFeeCollected: Long,
  val totalFeeDue: Long,
  val successRate: Int,
  val pendingSyncCount: Int,
)

enum class AppLanguage(val code: String, val displayLabel: String, val isRtl: Boolean) {
  ENGLISH("en", "English (LTR)", false),
  URDU("ur", "اردو (RTL)", true);

  companion object {
    fun fromCode(code: String): AppLanguage =
      entries.firstOrNull { it.code == code } ?: ENGLISH
  }
}
