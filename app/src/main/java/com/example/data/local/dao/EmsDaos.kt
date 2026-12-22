package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.AcademicSessionEntity
import com.example.data.local.entity.ClassEntity
import com.example.data.local.entity.CourseEntity
import com.example.data.local.entity.ExamSummaryEntity
import com.example.data.local.entity.GuardianEntity
import com.example.data.local.entity.InstitutionEntity
import com.example.data.local.entity.NoticeEntity
import com.example.data.local.entity.PermissionEntity
import com.example.data.local.entity.RoleEntity
import com.example.data.local.entity.RolePermissionCrossRef
import com.example.data.local.entity.SectionEntity
import com.example.data.local.entity.StaffEntity
import com.example.data.local.entity.StudentEntity
import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.TeacherEntity
import com.example.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InstitutionDao {
  @Query("SELECT * FROM institutions ORDER BY createdAt ASC")
  fun observeAllInstitutions(): Flow<List<InstitutionEntity>>

  @Query("SELECT * FROM institutions ORDER BY createdAt ASC")
  suspend fun getAllInstitutionsSnapshot(): List<InstitutionEntity>

  @Query("SELECT * FROM institutions WHERE id = :id LIMIT 1")
  fun observeInstitutionById(id: String): Flow<InstitutionEntity?>

  @Query("SELECT * FROM institutions WHERE id = :id LIMIT 1")
  suspend fun getInstitutionById(id: String): InstitutionEntity?

  @Query("SELECT COUNT(*) FROM institutions")
  suspend fun countInstitutions(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertInstitution(institution: InstitutionEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSessions(sessions: List<AcademicSessionEntity>)

  @Query("SELECT * FROM academic_sessions WHERE institutionId = :institutionId ORDER BY createdAt DESC")
  fun observeSessions(institutionId: String): Flow<List<AcademicSessionEntity>>

  @Query("DELETE FROM institutions WHERE id = :id OR type = 'UNIVERSITY'")
  suspend fun deleteUniversityInstitutions(id: String = "inst_university_04")

  @Query("DELETE FROM institutions WHERE id = :id")
  suspend fun deleteInstitutionById(id: String)
}

@Dao
interface AuthAndRoleDao {
  @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
  suspend fun findUserByEmail(email: String): UserEntity?

  @Query("SELECT * FROM users ORDER BY createdAt ASC")
  suspend fun getAllUsersSnapshot(): List<UserEntity>

  @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
  fun observeUserById(userId: String): Flow<UserEntity?>

  @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
  suspend fun getUserById(userId: String): UserEntity?

  @Query("SELECT * FROM users WHERE institutionId = :institutionId ORDER BY createdAt ASC")
  fun observeUsersByInstitution(institutionId: String): Flow<List<UserEntity>>

  @Query("SELECT * FROM users WHERE institutionId = :institutionId AND role = :role LIMIT 1")
  suspend fun findFirstUserForRole(institutionId: String, role: String): UserEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertUser(user: UserEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertUsers(users: List<UserEntity>)

  @Update
  suspend fun updateUser(user: UserEntity)

  @Query("SELECT COUNT(*) FROM roles")
  suspend fun countRoles(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertRoles(roles: List<RoleEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPermissions(permissions: List<PermissionEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertRolePermissions(crossRefs: List<RolePermissionCrossRef>)
}

@Dao
interface AcademicRecordsDao {
  @Query("SELECT * FROM students WHERE institutionId = :institutionId ORDER BY rollNumber ASC")
  fun observeStudents(institutionId: String): Flow<List<StudentEntity>>

  @Query("SELECT * FROM students ORDER BY rollNumber ASC")
  suspend fun getAllStudentsSnapshot(): List<StudentEntity>

  @Query("SELECT * FROM students WHERE institutionId = :institutionId ORDER BY rollNumber ASC")
  suspend fun getStudentsSnapshotByInstitution(institutionId: String): List<StudentEntity>

  @Query("SELECT * FROM students WHERE id = :id AND institutionId = :institutionId LIMIT 1")
  suspend fun getStudentById(id: String, institutionId: String): StudentEntity?

  @Query("SELECT * FROM teachers WHERE institutionId = :institutionId ORDER BY employeeCode ASC")
  fun observeTeachers(institutionId: String): Flow<List<TeacherEntity>>

  @Query("SELECT * FROM teachers ORDER BY employeeCode ASC")
  suspend fun getAllTeachersSnapshot(): List<TeacherEntity>

  @Query("SELECT * FROM staff WHERE institutionId = :institutionId ORDER BY employeeCode ASC")
  fun observeStaff(institutionId: String): Flow<List<StaffEntity>>

  @Query("SELECT * FROM classes WHERE institutionId = :institutionId ORDER BY name ASC")
  fun observeClasses(institutionId: String): Flow<List<ClassEntity>>

  @Query("SELECT * FROM classes ORDER BY name ASC")
  suspend fun getAllClassesSnapshot(): List<ClassEntity>

  @Query("SELECT * FROM sections WHERE institutionId = :institutionId")
  fun observeSections(institutionId: String): Flow<List<SectionEntity>>

  @Query("SELECT * FROM subjects WHERE institutionId = :institutionId ORDER BY name ASC")
  fun observeSubjects(institutionId: String): Flow<List<SubjectEntity>>

  @Query("SELECT * FROM courses WHERE institutionId = :institutionId ORDER BY code ASC")
  fun observeCourses(institutionId: String): Flow<List<CourseEntity>>

  @Query("SELECT * FROM guardians WHERE institutionId = :institutionId")
  fun observeGuardians(institutionId: String): Flow<List<GuardianEntity>>

  @Query("SELECT * FROM notices WHERE institutionId = :institutionId ORDER BY createdAt DESC")
  fun observeNotices(institutionId: String): Flow<List<NoticeEntity>>

  @Query("SELECT * FROM notices ORDER BY createdAt DESC")
  suspend fun getAllNoticesSnapshot(): List<NoticeEntity>

  @Query("SELECT * FROM exam_summaries WHERE institutionId = :institutionId ORDER BY createdAt DESC")
  fun observeExams(institutionId: String): Flow<List<ExamSummaryEntity>>

  @Query("SELECT * FROM exam_summaries ORDER BY createdAt DESC")
  suspend fun getAllExamsSnapshot(): List<ExamSummaryEntity>

  @Query("UPDATE notices SET isRead = 1 WHERE id = :noticeId AND institutionId = :institutionId")
  suspend fun markNoticeRead(noticeId: String, institutionId: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertStudent(student: StudentEntity)

  @Query("DELETE FROM students WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteStudent(id: String, institutionId: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertTeacher(teacher: TeacherEntity)

  @Query("DELETE FROM teachers WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteTeacher(id: String, institutionId: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertStaff(staff: StaffEntity)

  @Query("DELETE FROM staff WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteStaff(id: String, institutionId: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertClass(cls: ClassEntity)

  @Query("DELETE FROM classes WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteClass(id: String, institutionId: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSection(section: SectionEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSubject(subject: SubjectEntity)

  @Query("DELETE FROM subjects WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteSubject(id: String, institutionId: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCourse(course: CourseEntity)

  @Query("DELETE FROM courses WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteCourse(id: String, institutionId: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertExam(exam: ExamSummaryEntity)

  @Query("DELETE FROM exam_summaries WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteExam(id: String, institutionId: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertNotice(notice: NoticeEntity)

  @Query("DELETE FROM notices WHERE id = :id AND institutionId = :institutionId")
  suspend fun deleteNotice(id: String, institutionId: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertGuardians(guardians: List<GuardianEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertClasses(classes: List<ClassEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSections(sections: List<SectionEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSubjects(subjects: List<SubjectEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCourses(courses: List<CourseEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertStudents(students: List<StudentEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTeachers(teachers: List<TeacherEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertStaff(staff: List<StaffEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertNotices(notices: List<NoticeEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertExams(exams: List<ExamSummaryEntity>)
}
