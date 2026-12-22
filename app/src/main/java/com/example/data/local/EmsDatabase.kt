package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.AcademicRecordsDao
import com.example.data.local.dao.AuthAndRoleDao
import com.example.data.local.dao.EmsOperationsDao
import com.example.data.local.dao.InstitutionDao
import com.example.data.local.entity.AcademicSessionEntity
import com.example.data.local.entity.AdmissionEntity
import com.example.data.local.entity.AttendanceRecordEntity
import com.example.data.local.entity.CertificateRecordEntity
import com.example.data.local.entity.ClassEntity
import com.example.data.local.entity.ComplaintEntity
import com.example.data.local.entity.CourseEntity
import com.example.data.local.entity.DepartmentProgramEntity
import com.example.data.local.entity.EventEntity
import com.example.data.local.entity.ExamMarkEntity
import com.example.data.local.entity.ExamSummaryEntity
import com.example.data.local.entity.ExpenseIncomeEntity
import com.example.data.local.entity.FeeStructureEntity
import com.example.data.local.entity.FeeTransactionEntity
import com.example.data.local.entity.GuardianEntity
import com.example.data.local.entity.HostelResidentEntity
import com.example.data.local.entity.HostelRoomEntity
import com.example.data.local.entity.InstitutionEntity
import com.example.data.local.entity.InternalMessageEntity
import com.example.data.local.entity.LeaveRequestEntity
import com.example.data.local.entity.LibraryBookEntity
import com.example.data.local.entity.LibraryIssueEntity
import com.example.data.local.entity.LocalDocumentEntity
import com.example.data.local.entity.NoticeEntity
import com.example.data.local.entity.PayrollRecordEntity
import com.example.data.local.entity.PermissionEntity
import com.example.data.local.entity.RoleEntity
import com.example.data.local.entity.RolePermissionCrossRef
import com.example.data.local.entity.SectionEntity
import com.example.data.local.entity.StaffEntity
import com.example.data.local.entity.StudentEntity
import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.TeacherEntity
import com.example.data.local.entity.TimetableSlotEntity
import com.example.data.local.entity.TransportRouteEntity
import com.example.data.local.entity.UserEntity

@Database(
  entities =
    [
      InstitutionEntity::class,
      AcademicSessionEntity::class,
      RoleEntity::class,
      PermissionEntity::class,
      RolePermissionCrossRef::class,
      UserEntity::class,
      GuardianEntity::class,
      ClassEntity::class,
      SectionEntity::class,
      SubjectEntity::class,
      CourseEntity::class,
      StudentEntity::class,
      TeacherEntity::class,
      StaffEntity::class,
      NoticeEntity::class,
      ExamSummaryEntity::class,
      AdmissionEntity::class,
      AttendanceRecordEntity::class,
      FeeStructureEntity::class,
      FeeTransactionEntity::class,
      ExpenseIncomeEntity::class,
      ExamMarkEntity::class,
      DepartmentProgramEntity::class,
      TimetableSlotEntity::class,
      LibraryBookEntity::class,
      LibraryIssueEntity::class,
      TransportRouteEntity::class,
      HostelRoomEntity::class,
      HostelResidentEntity::class,
      PayrollRecordEntity::class,
      LeaveRequestEntity::class,
      InternalMessageEntity::class,
      CertificateRecordEntity::class,
      LocalDocumentEntity::class,
      EventEntity::class,
      ComplaintEntity::class,
    ],
  version = 4,
  exportSchema = false,
)
abstract class EmsDatabase : RoomDatabase() {
  abstract fun institutionDao(): InstitutionDao

  abstract fun authAndRoleDao(): AuthAndRoleDao

  abstract fun academicRecordsDao(): AcademicRecordsDao

  abstract fun operationsDao(): EmsOperationsDao
}

val MIGRATION_1_2 =
  object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
      db.execSQL("DROP TABLE IF EXISTS `sync_queue`")
      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `admissions` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `applicantName` TEXT NOT NULL, `guardianName` TEXT NOT NULL, `phone` TEXT NOT NULL, `targetClass` TEXT NOT NULL, `previousSchool` TEXT NOT NULL, `documentsVerified` INTEGER NOT NULL, `status` TEXT NOT NULL, `appliedDate` TEXT NOT NULL, `notes` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_admissions_institutionId` ON `admissions` (`institutionId`)")

      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `attendance_records` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `personType` TEXT NOT NULL, `personId` TEXT NOT NULL, `personName` TEXT NOT NULL, `classOrDept` TEXT NOT NULL, `dateLabel` TEXT NOT NULL, `status` TEXT NOT NULL, `remarks` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_attendance_records_institutionId` ON `attendance_records` (`institutionId`)")
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_attendance_records_personId` ON `attendance_records` (`personId`)")

      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `fee_structures` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `title` TEXT NOT NULL, `className` TEXT NOT NULL, `amount` INTEGER NOT NULL, `frequency` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_fee_structures_institutionId` ON `fee_structures` (`institutionId`)")

      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `fee_transactions` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `studentId` TEXT NOT NULL, `studentName` TEXT NOT NULL, `receiptNumber` TEXT NOT NULL, `amountPaid` INTEGER NOT NULL, `discount` INTEGER NOT NULL, `scholarshipNote` TEXT NOT NULL, `paymentMethod` TEXT NOT NULL, `dateLabel` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_fee_transactions_institutionId` ON `fee_transactions` (`institutionId`)")
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_fee_transactions_studentId` ON `fee_transactions` (`studentId`)")

      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `expense_income` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `entryType` TEXT NOT NULL, `title` TEXT NOT NULL, `category` TEXT NOT NULL, `amount` INTEGER NOT NULL, `dateLabel` TEXT NOT NULL, `notes` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_expense_income_institutionId` ON `expense_income` (`institutionId`)")

      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `exam_marks` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `examId` TEXT NOT NULL, `examTitle` TEXT NOT NULL, `studentId` TEXT NOT NULL, `studentName` TEXT NOT NULL, `subjectName` TEXT NOT NULL, `obtainedMarks` INTEGER NOT NULL, `maxMarks` INTEGER NOT NULL, `grade` TEXT NOT NULL, `remarks` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_exam_marks_institutionId` ON `exam_marks` (`institutionId`)")
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_exam_marks_examId` ON `exam_marks` (`examId`)")
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_exam_marks_studentId` ON `exam_marks` (`studentId`)")

      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `departments_programs` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `name` TEXT NOT NULL, `programType` TEXT NOT NULL, `headName` TEXT NOT NULL, `semesterOrDuration` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_departments_programs_institutionId` ON `departments_programs` (`institutionId`)")

      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `timetable_slots` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `dayOfWeek` TEXT NOT NULL, `timeSlot` TEXT NOT NULL, `className` TEXT NOT NULL, `subjectName` TEXT NOT NULL, `teacherName` TEXT NOT NULL, `roomName` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_timetable_slots_institutionId` ON `timetable_slots` (`institutionId`)")

      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `library_books` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `isbn` TEXT NOT NULL, `title` TEXT NOT NULL, `author` TEXT NOT NULL, `category` TEXT NOT NULL, `totalCopies` INTEGER NOT NULL, `availableCopies` INTEGER NOT NULL, `shelfCode` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_library_books_institutionId` ON `library_books` (`institutionId`)")

      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `library_issues` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `bookId` TEXT NOT NULL, `bookTitle` TEXT NOT NULL, `borrowerName` TEXT NOT NULL, `issueDate` TEXT NOT NULL, `dueDate` TEXT NOT NULL, `returnDate` TEXT NOT NULL, `fineAmount` INTEGER NOT NULL, `status` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_library_issues_institutionId` ON `library_issues` (`institutionId`)")
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_library_issues_bookId` ON `library_issues` (`bookId`)")

      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `transport_routes` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `routeName` TEXT NOT NULL, `vehicleNumber` TEXT NOT NULL, `driverName` TEXT NOT NULL, `driverPhone` TEXT NOT NULL, `assignedStudents` INTEGER NOT NULL, `maintenanceStatus` TEXT NOT NULL, `monthlyFee` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_transport_routes_institutionId` ON `transport_routes` (`institutionId`)")

      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `hostel_rooms` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `blockName` TEXT NOT NULL, `roomNumber` TEXT NOT NULL, `capacity` INTEGER NOT NULL, `occupiedCount` INTEGER NOT NULL, `monthlyFee` INTEGER NOT NULL, `status` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_hostel_rooms_institutionId` ON `hostel_rooms` (`institutionId`)")

      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `hostel_residents` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `roomId` TEXT NOT NULL, `roomNumber` TEXT NOT NULL, `studentName` TEXT NOT NULL, `rollNumber` TEXT NOT NULL, `feeStatus` TEXT NOT NULL, `attendanceStatus` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_hostel_residents_institutionId` ON `hostel_residents` (`institutionId`)")
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_hostel_residents_roomId` ON `hostel_residents` (`roomId`)")

      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `payroll_records` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `employeeName` TEXT NOT NULL, `roleTitle` TEXT NOT NULL, `monthLabel` TEXT NOT NULL, `basicSalary` INTEGER NOT NULL, `allowances` INTEGER NOT NULL, `deductions` INTEGER NOT NULL, `netSalary` INTEGER NOT NULL, `status` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_payroll_records_institutionId` ON `payroll_records` (`institutionId`)")

      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `leave_requests` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `applicantName` TEXT NOT NULL, `applicantType` TEXT NOT NULL, `leaveType` TEXT NOT NULL, `dateRange` TEXT NOT NULL, `reason` TEXT NOT NULL, `status` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_leave_requests_institutionId` ON `leave_requests` (`institutionId`)")

      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `internal_messages` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `senderName` TEXT NOT NULL, `recipientRole` TEXT NOT NULL, `subject` TEXT NOT NULL, `body` TEXT NOT NULL, `dateLabel` TEXT NOT NULL, `isRead` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_internal_messages_institutionId` ON `internal_messages` (`institutionId`)")

      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `certificates` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `certificateType` TEXT NOT NULL, `recipientName` TEXT NOT NULL, `referenceNo` TEXT NOT NULL, `issueDate` TEXT NOT NULL, `remarks` TEXT NOT NULL, `filePath` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_certificates_institutionId` ON `certificates` (`institutionId`)")

      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `local_documents` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `ownerId` TEXT NOT NULL, `ownerType` TEXT NOT NULL, `title` TEXT NOT NULL, `mimeType` TEXT NOT NULL, `fileUriOrPath` TEXT NOT NULL, `dateLabel` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_local_documents_institutionId` ON `local_documents` (`institutionId`)")

      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `events` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `title` TEXT NOT NULL, `category` TEXT NOT NULL, `dateLabel` TEXT NOT NULL, `venue` TEXT NOT NULL, `description` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_events_institutionId` ON `events` (`institutionId`)")

      db.execSQL(
        "CREATE TABLE IF NOT EXISTS `complaints` (`id` TEXT NOT NULL, `institutionId` TEXT NOT NULL, `submittedBy` TEXT NOT NULL, `category` TEXT NOT NULL, `subject` TEXT NOT NULL, `details` TEXT NOT NULL, `status` TEXT NOT NULL, `responseNote` TEXT NOT NULL, `dateLabel` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`institutionId`) REFERENCES `institutions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS `index_complaints_institutionId` ON `complaints` (`institutionId`)")
    }
  }

val MIGRATION_2_3 =
  object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
      db.execSQL("ALTER TABLE `students` ADD COLUMN `photoPath` TEXT NOT NULL DEFAULT ''")
      db.execSQL("ALTER TABLE `students` ADD COLUMN `monthlyFee` INTEGER NOT NULL DEFAULT 5000")
      db.execSQL("ALTER TABLE `students` ADD COLUMN `gender` TEXT NOT NULL DEFAULT 'Male'")
      db.execSQL("ALTER TABLE `students` ADD COLUMN `dateOfBirth` TEXT NOT NULL DEFAULT ''")
      db.execSQL("ALTER TABLE `students` ADD COLUMN `address` TEXT NOT NULL DEFAULT ''")

      db.execSQL("ALTER TABLE `admissions` ADD COLUMN `photoPath` TEXT NOT NULL DEFAULT ''")
      db.execSQL("ALTER TABLE `admissions` ADD COLUMN `gender` TEXT NOT NULL DEFAULT 'Male'")
      db.execSQL("ALTER TABLE `admissions` ADD COLUMN `dateOfBirth` TEXT NOT NULL DEFAULT ''")
      db.execSQL("ALTER TABLE `admissions` ADD COLUMN `address` TEXT NOT NULL DEFAULT ''")
      db.execSQL("ALTER TABLE `admissions` ADD COLUMN `monthlyFee` INTEGER NOT NULL DEFAULT 5000")

      db.execSQL("ALTER TABLE `fee_transactions` ADD COLUMN `billingMonth` TEXT NOT NULL DEFAULT 'Dec 2026'")
      db.execSQL("ALTER TABLE `fee_transactions` ADD COLUMN `feeStatus` TEXT NOT NULL DEFAULT 'Paid'")

      db.execSQL("DELETE FROM `institutions` WHERE `id` = 'inst_university_04' OR `type` = 'UNIVERSITY'")
    }
  }

val MIGRATION_3_4 =
  object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
      db.execSQL("ALTER TABLE `institutions` ADD COLUMN `principalName` TEXT NOT NULL DEFAULT ''")
      db.execSQL("ALTER TABLE `institutions` ADD COLUMN `logoPath` TEXT NOT NULL DEFAULT ''")
      db.execSQL(
        "DELETE FROM `institutions` WHERE `id` IN ('inst_school_01', 'inst_academy_02', 'inst_college_03', 'inst_university_04')"
      )
    }
  }

object EmsDatabaseProvider {
  @Volatile private var instance: EmsDatabase? = null

  fun get(context: Context): EmsDatabase {
    return instance
      ?: synchronized(this) {
        instance
          ?: Room.databaseBuilder(
              context.applicationContext,
              EmsDatabase::class.java,
              "ems_local.db",
            )
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
            .fallbackToDestructiveMigration(true)
            .build()
            .also { instance = it }
      }
  }
}
