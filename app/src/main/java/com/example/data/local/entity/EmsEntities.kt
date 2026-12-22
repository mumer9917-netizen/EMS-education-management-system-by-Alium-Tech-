package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "institutions")
data class InstitutionEntity(
  @PrimaryKey val id: String,
  val name: String,
  val type: String,
  val motto: String,
  val email: String,
  val phone: String,
  val address: String,
  val activeSessionName: String,
  val enabledModulesCsv: String,
  val createdAt: Long,
  val updatedAt: Long,
  val principalName: String = "",
  val logoPath: String = "",
)

@Entity(
  tableName = "academic_sessions",
  foreignKeys =
    [
      ForeignKey(
        entity = InstitutionEntity::class,
        parentColumns = ["id"],
        childColumns = ["institutionId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index("institutionId")],
)
data class AcademicSessionEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val name: String,
  val startDate: String,
  val endDate: String,
  val isCurrent: Boolean,
  val createdAt: Long,
)

@Entity(tableName = "roles")
data class RoleEntity(
  @PrimaryKey val id: String,
  val title: String,
  val description: String,
)

@Entity(tableName = "permissions")
data class PermissionEntity(
  @PrimaryKey val id: String,
  val title: String,
)

@Entity(
  tableName = "role_permissions",
  primaryKeys = ["roleId", "permissionId"],
  indices = [Index("permissionId")],
)
data class RolePermissionCrossRef(
  val roleId: String,
  val permissionId: String,
)

@Entity(
  tableName = "users",
  foreignKeys =
    [
      ForeignKey(
        entity = InstitutionEntity::class,
        parentColumns = ["id"],
        childColumns = ["institutionId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index("institutionId"), Index(value = ["email"], unique = true)],
)
data class UserEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val fullName: String,
  val email: String,
  val phone: String,
  val passwordHash: String,
  val role: String,
  val qualificationOrGrade: String,
  val isProfileComplete: Boolean,
  val createdAt: Long,
  val updatedAt: Long,
)

@Entity(
  tableName = "guardians",
  foreignKeys =
    [
      ForeignKey(
        entity = InstitutionEntity::class,
        parentColumns = ["id"],
        childColumns = ["institutionId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index("institutionId")],
)
data class GuardianEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val userId: String?,
  val fullName: String,
  val relation: String,
  val phone: String,
  val email: String,
  val address: String,
  val createdAt: Long,
)

@Entity(
  tableName = "classes",
  foreignKeys =
    [
      ForeignKey(
        entity = InstitutionEntity::class,
        parentColumns = ["id"],
        childColumns = ["institutionId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index("institutionId")],
)
data class ClassEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val sessionId: String,
  val name: String,
  val gradeLevel: String,
  val capacity: Int,
  val createdAt: Long,
)

@Entity(
  tableName = "sections",
  foreignKeys =
    [
      ForeignKey(
        entity = ClassEntity::class,
        parentColumns = ["id"],
        childColumns = ["classId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index("institutionId"), Index("classId")],
)
data class SectionEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val classId: String,
  val name: String,
  val classTeacherId: String?,
  val createdAt: Long,
)

@Entity(
  tableName = "subjects",
  foreignKeys =
    [
      ForeignKey(
        entity = ClassEntity::class,
        parentColumns = ["id"],
        childColumns = ["classId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index("institutionId"), Index("classId")],
)
data class SubjectEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val classId: String,
  val name: String,
  val code: String,
  val creditHours: Int,
  val createdAt: Long,
)

@Entity(
  tableName = "courses",
  foreignKeys =
    [
      ForeignKey(
        entity = InstitutionEntity::class,
        parentColumns = ["id"],
        childColumns = ["institutionId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index("institutionId")],
)
data class CourseEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val code: String,
  val title: String,
  val department: String,
  val instructorId: String?,
  val credits: Int,
  val createdAt: Long,
)

@Entity(
  tableName = "students",
  foreignKeys =
    [
      ForeignKey(
        entity = InstitutionEntity::class,
        parentColumns = ["id"],
        childColumns = ["institutionId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index("institutionId"), Index("classId"), Index("guardianId")],
)
data class StudentEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val userId: String?,
  val rollNumber: String,
  val fullName: String,
  val classId: String,
  val className: String,
  val sectionId: String?,
  val guardianId: String?,
  val guardianName: String,
  val guardianPhone: String,
  val attendanceRate: Int,
  val feePaid: Long,
  val feeDue: Long,
  val overallScore: Double,
  val status: String,
  val createdAt: Long,
  val photoPath: String = "",
  val monthlyFee: Long = 5000L,
  val gender: String = "Male",
  val dateOfBirth: String = "",
  val address: String = "",
)

@Entity(
  tableName = "teachers",
  foreignKeys =
    [
      ForeignKey(
        entity = InstitutionEntity::class,
        parentColumns = ["id"],
        childColumns = ["institutionId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index("institutionId")],
)
data class TeacherEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val userId: String?,
  val employeeCode: String,
  val fullName: String,
  val department: String,
  val qualification: String,
  val phone: String,
  val salary: Long,
  val createdAt: Long,
)

@Entity(
  tableName = "staff",
  foreignKeys =
    [
      ForeignKey(
        entity = InstitutionEntity::class,
        parentColumns = ["id"],
        childColumns = ["institutionId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index("institutionId")],
)
data class StaffEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val userId: String?,
  val employeeCode: String,
  val fullName: String,
  val designation: String,
  val department: String,
  val phone: String,
  val salary: Long,
  val createdAt: Long,
)

@Entity(
  tableName = "notices",
  foreignKeys =
    [
      ForeignKey(
        entity = InstitutionEntity::class,
        parentColumns = ["id"],
        childColumns = ["institutionId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index("institutionId")],
)
data class NoticeEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val title: String,
  val category: String,
  val dateLabel: String,
  val accentHex: Long,
  val isRead: Boolean,
  val createdAt: Long,
)

@Entity(
  tableName = "exam_summaries",
  foreignKeys =
    [
      ForeignKey(
        entity = InstitutionEntity::class,
        parentColumns = ["id"],
        childColumns = ["institutionId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index("institutionId")],
)
data class ExamSummaryEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val title: String,
  val examDate: String,
  val className: String,
  val status: String,
  val maxScore: Int,
  val averageScore: Double,
  val createdAt: Long,
)

@Entity(
  tableName = "sync_queue",
  indices = [Index("institutionId")],
)
data class SyncQueueEntity(
  @PrimaryKey val id: String,
  val institutionId: String,
  val entityType: String,
  val entityId: String,
  val action: String,
  val createdAt: Long,
)
