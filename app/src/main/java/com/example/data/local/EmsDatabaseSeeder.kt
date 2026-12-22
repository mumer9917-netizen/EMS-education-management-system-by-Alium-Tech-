package com.example.data.local

import androidx.room.withTransaction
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
import com.example.domain.model.EmsPermission
import com.example.domain.model.EmsRole
import com.example.domain.model.InstitutionType
import com.example.security.KeystoreCryptoManager

object PasswordHasher {
  fun hash(password: String): String = KeystoreCryptoManager.hashSecret(password)
}

class EmsDatabaseSeeder(private val db: EmsDatabase) {
  suspend fun seedIfEmpty() {
    val institutionDao = db.institutionDao()
    if (institutionDao.countInstitutions() > 0) return

    db.withTransaction {
      if (institutionDao.countInstitutions() > 0) return@withTransaction
      val now = System.currentTimeMillis()
      val defaultPass = PasswordHasher.hash("ems12345")

      val authDao = db.authAndRoleDao()
      authDao.insertRoles(EmsRole.entries.map { RoleEntity(it.name, it.title, it.description) })
      authDao.insertPermissions(EmsPermission.entries.map { PermissionEntity(it.name, it.title) })
      authDao.insertRolePermissions(
        EmsRole.entries.flatMap { role ->
          role.permissions.map { perm -> RolePermissionCrossRef(role.name, perm.name) }
        }
      )

      val school =
        InstitutionEntity(
          id = "inst_school_01",
          name = "Beacon Horizon School",
          type = InstitutionType.SCHOOL.name,
          motto = "Happy Institute, Happy Learning",
          email = "info@beaconhorizon.edu",
          phone = "+92 300 1234567",
          address = "Sector G-11, Islamabad",
          activeSessionName = "2026 - 2027",
          enabledModulesCsv = InstitutionType.SCHOOL.defaultModules.joinToString(",") { it.name },
          createdAt = now,
          updatedAt = now,
        )
      val academy =
        InstitutionEntity(
          id = "inst_academy_02",
          name = "Apex Excellence Academy",
          type = InstitutionType.ACADEMY.name,
          motto = "Smart Coaching, Bright Future",
          email = "admissions@apexacademy.edu",
          phone = "+92 321 7654321",
          address = "Model Town, Lahore",
          activeSessionName = "Evening Batch 2026",
          enabledModulesCsv = InstitutionType.ACADEMY.defaultModules.joinToString(",") { it.name },
          createdAt = now,
          updatedAt = now,
        )
      val college =
        InstitutionEntity(
          id = "inst_college_03",
          name = "Crescent Science College",
          type = InstitutionType.COLLEGE.name,
          motto = "Knowledge, Discipline & Innovation",
          email = "office@crescentcollege.edu",
          phone = "+92 333 9876543",
          address = "Gulshan-e-Iqbal, Karachi",
          activeSessionName = "Session 2026 - 2028",
          enabledModulesCsv = InstitutionType.COLLEGE.defaultModules.joinToString(",") { it.name },
          createdAt = now,
          updatedAt = now,
        )
      val university =
        InstitutionEntity(
          id = "inst_university_04",
          name = "National Tech University",
          type = InstitutionType.UNIVERSITY.name,
          motto = "Research • Leadership • Future",
          email = "registrar@ntu.edu",
          phone = "+92 51 9087654",
          address = "University Avenue, Islamabad",
          activeSessionName = "Fall 2026",
          enabledModulesCsv = InstitutionType.UNIVERSITY.defaultModules.joinToString(",") { it.name },
          createdAt = now,
          updatedAt = now,
        )

      listOf(school, academy, college, university).forEach { institutionDao.upsertInstitution(it) }

      institutionDao.insertSessions(
        listOf(
          AcademicSessionEntity("sess_01", school.id, "2026 - 2027", "Apr 2026", "Mar 2027", true, now),
          AcademicSessionEntity("sess_02", academy.id, "Evening Batch 2026", "Jun 2026", "Dec 2026", true, now),
          AcademicSessionEntity("sess_03", college.id, "Session 2026 - 2028", "Aug 2026", "May 2028", true, now),
          AcademicSessionEntity("sess_04", university.id, "Fall 2026", "Sep 2026", "Jan 2027", true, now),
        )
      )

      authDao.insertUsers(
        listOf(
          UserEntity("usr_super", school.id, "Muhammad Umer", "umer@ems.edu", "+92 300 1110001", defaultPass, EmsRole.SUPER_ADMIN.name, "M.Phil EdTech", true, now, now),
          UserEntity("usr_admin", school.id, "Muhammad Umer", "admin@ems.edu", "+92 300 1110002", defaultPass, EmsRole.INSTITUTION_ADMIN.name, "Campus Admin", true, now, now),
          UserEntity("usr_principal", school.id, "Dr. Ayesha Siddiqui", "principal@ems.edu", "+92 300 1110003", defaultPass, EmsRole.PRINCIPAL.name, "Ph.D Education", true, now, now),
          UserEntity("usr_director", school.id, "Tariq Mahmood", "director@ems.edu", "+92 300 1110004", defaultPass, EmsRole.DIRECTOR.name, "MBA Finance", true, now, now),
          UserEntity("usr_teacher", school.id, "Dr. Sana Malik", "teacher@ems.edu", "+92 300 1110005", defaultPass, EmsRole.TEACHER.name, "M.Sc Mathematics", true, now, now),
          UserEntity("usr_student", school.id, "Ayesha Khan", "student@ems.edu", "+92 300 1234567", defaultPass, EmsRole.STUDENT.name, "Class 10-A", true, now, now),
          UserEntity("usr_parent", school.id, "Imran Khan", "parent@ems.edu", "+92 300 2223344", defaultPass, EmsRole.PARENT.name, "Guardian (Ayesha Khan)", true, now, now),
          UserEntity("usr_accountant", school.id, "Bilal Qureshi", "accountant@ems.edu", "+92 300 3334455", defaultPass, EmsRole.ACCOUNTANT.name, "ACCA Finance", true, now, now),
          UserEntity("usr_librarian", school.id, "Hina Farooq", "librarian@ems.edu", "+92 300 4445566", defaultPass, EmsRole.LIBRARIAN.name, "MLIS Information", true, now, now),
          UserEntity("usr_transport", school.id, "Kamran Raza", "transport@ems.edu", "+92 300 5556677", defaultPass, EmsRole.TRANSPORT_MANAGER.name, "Fleet Operations", true, now, now),
          UserEntity("usr_acad_admin", academy.id, "Zainab Tariq", "academy@ems.edu", "+92 321 7654321", defaultPass, EmsRole.INSTITUTION_ADMIN.name, "Director", true, now, now),
          UserEntity("usr_col_admin", college.id, "Prof. Hamza Ali", "college@ems.edu", "+92 333 9876543", defaultPass, EmsRole.PRINCIPAL.name, "Dean of Sciences", true, now, now),
          UserEntity("usr_uni_admin", university.id, "Dr. Salman Noor", "university@ems.edu", "+92 51 9087654", defaultPass, EmsRole.SUPER_ADMIN.name, "Vice Chancellor", true, now, now),
        )
      )

      val recordsDao = db.academicRecordsDao()
      recordsDao.insertGuardians(
        listOf(
          GuardianEntity("grd_01", school.id, "usr_parent", "Imran Khan", "Father", "0300-1234567", "parent@ems.edu", "Kamoke, Pakistan", now),
          GuardianEntity("grd_02", school.id, null, "Nadeem Raza", "Father", "0301-9988776", "nadeem@mail.com", "Model Town", now),
        )
      )
      recordsDao.insertClasses(
        listOf(
          ClassEntity("cls_s_10", school.id, "sess_01", "Class 10-A", "Grade 10", 45, now),
          ClassEntity("cls_s_9", school.id, "sess_01", "Class 9-B", "Grade 9", 42, now),
          ClassEntity("cls_s_11", school.id, "sess_01", "Class 11-A", "Grade 11", 40, now),
          ClassEntity("cls_a_1", academy.id, "sess_02", "MDCAT Alpha", "Pre-Medical", 60, now),
          ClassEntity("cls_c_1", college.id, "sess_03", "F.Sc Pre-Eng", "Year 1", 55, now),
          ClassEntity("cls_u_1", university.id, "sess_04", "BS Computer Science", "Semester 5", 50, now),
        )
      )
      recordsDao.insertSections(
        listOf(
          SectionEntity("sec_s_10a", school.id, "cls_s_10", "Section A", "tch_01", now),
          SectionEntity("sec_s_9b", school.id, "cls_s_9", "Section B", "tch_02", now),
          SectionEntity("sec_u_cs", university.id, "cls_u_1", "Morning Cohort", "tch_u_1", now),
        )
      )
      recordsDao.insertSubjects(
        listOf(
          SubjectEntity("sub_1", school.id, "cls_s_10", "Mathematics", "MATH-101", 5, now),
          SubjectEntity("sub_2", school.id, "cls_s_10", "Physics", "PHY-102", 4, now),
          SubjectEntity("sub_3", school.id, "cls_s_10", "Computer Science", "CS-103", 4, now),
        )
      )
      recordsDao.insertCourses(
        listOf(
          CourseEntity("crs_1", school.id, "MATH-10", "Applied Mathematics", "Sciences", "tch_01", 4, now),
          CourseEntity("crs_2", school.id, "CS-10", "Foundations of Computing", "IT & Computing", "tch_04", 3, now),
          CourseEntity("crs_3", academy.id, "BIO-MC", "MDCAT Intensive Biology", "Medical Prep", "tch_a_1", 5, now),
          CourseEntity("crs_4", college.id, "PHY-11", "Classical Mechanics & Optics", "Physics", "tch_c_1", 4, now),
          CourseEntity("crs_5", university.id, "CS-301", "Distributed Systems", "Computer Science", "tch_u_1", 3, now),
        )
      )
      recordsDao.insertTeachers(
        listOf(
          TeacherEntity("tch_01", school.id, "usr_teacher", "TCH001", "Dr. Sana Malik", "Mathematics", "Ph.D Applied Math", "0300-4411223", 115000L, now),
          TeacherEntity("tch_02", school.id, null, "TCH002", "Mr. Ahmed Raza", "Physics", "M.Phil Physics", "0301-5522334", 95000L, now),
          TeacherEntity("tch_03", school.id, null, "TCH003", "Mrs. Ayesha Javed", "English", "M.A English Lit", "0302-6633445", 88000L, now),
          TeacherEntity("tch_04", school.id, null, "TCH004", "Mr. Usman Ali", "Computer Science", "MS CS", "0303-7744556", 98000L, now),
          TeacherEntity("tch_a_1", academy.id, null, "ACA001", "Prof. Saad Rehman", "Biology", "MBBS / M.Phil", "0321-1122334", 125000L, now),
          TeacherEntity("tch_c_1", college.id, null, "COL001", "Dr. Nadia Kamran", "Chemistry", "Ph.D Chemistry", "0333-4455667", 110000L, now),
          TeacherEntity("tch_u_1", university.id, null, "UNI001", "Dr. Faisal Shah", "Computer Science", "Ph.D AI Systems", "0345-8899001", 185000L, now),
        )
      )
      recordsDao.insertStaff(
        listOf(
          StaffEntity("stf_01", school.id, "usr_accountant", "STF001", "Bilal Qureshi", "Senior Accountant", "Finance", "0300-3334455", 85000L, now),
          StaffEntity("stf_02", school.id, "usr_librarian", "STF002", "Hina Farooq", "Chief Librarian", "Library", "0300-4445566", 72000L, now),
          StaffEntity("stf_03", school.id, "usr_transport", "STF003", "Kamran Raza", "Transport Supervisor", "Fleet & Logistics", "0300-5556677", 68000L, now),
        )
      )
      recordsDao.insertStudents(
        listOf(
          StudentEntity("stu_01", school.id, "usr_student", "STU001", "Ayesha Khan", "cls_s_10", "Class 10-A", "sec_s_10a", "grd_01", "Imran Khan", "0300-1234567", 96, 18000L, 7000L, 92.5, "Active", now),
          StudentEntity("stu_02", school.id, null, "STU002", "Ali Raza", "cls_s_9", "Class 9-B", "sec_s_9b", "grd_02", "Nadeem Raza", "0301-9988776", 94, 25000L, 0L, 88.0, "Active", now),
          StudentEntity("stu_03", school.id, null, "STU003", "Fatima Zahra", "cls_s_11", "Class 11-A", null, null, "Zahid Mehmood", "0302-4433221", 98, 22000L, 3000L, 95.0, "Active", now),
          StudentEntity("stu_04", school.id, null, "STU004", "Muhammad Asif", "cls_s_10", "Class 10-A", "sec_s_10a", null, "Tariq Asif", "0304-7788990", 91, 15000L, 10000L, 84.5, "Active", now),
          StudentEntity("stu_05", academy.id, null, "ACA101", "Hamza Yousaf", "cls_a_1", "MDCAT Alpha", null, null, "Yousaf Shah", "0321-8899771", 97, 35000L, 5000L, 91.0, "Active", now),
          StudentEntity("stu_06", college.id, null, "COL201", "Zainab Noor", "cls_c_1", "F.Sc Pre-Eng", null, null, "Noor Alam", "0333-6655443", 95, 40000L, 8000L, 89.5, "Active", now),
          StudentEntity("stu_07", university.id, null, "UNI501", "Sara Khan", "cls_u_1", "BS Computer Science", "sec_u_cs", null, "Farhan Khan", "0345-1122998", 96, 85000L, 0L, 93.4, "Active", now),
        )
      )
      recordsDao.insertNotices(
        listOf(
          NoticeEntity("not_1", school.id, "Final Exam Schedule Announced", "Exams", "Dec 20, 2026", 0xFF00E676, false, now - 1000),
          NoticeEntity("not_2", school.id, "Fee Reminder: Last Date is Dec 25, 2026", "Fees", "Dec 18, 2026", 0xFF2979FF, false, now - 2000),
          NoticeEntity("not_3", school.id, "Winter Vacation from Dec 30, 2026", "General", "Dec 15, 2026", 0xFFD500F9, false, now - 3000),
          NoticeEntity("not_4", academy.id, "MDCAT Grand Mock Test on Sunday 9 AM", "Exams", "Dec 21, 2026", 0xFF00E5FF, false, now - 1000),
          NoticeEntity("not_5", college.id, "Annual Science Fair Registration Open", "Events", "Dec 19, 2026", 0xFFFFD54F, false, now - 1500),
          NoticeEntity("not_6", university.id, "Fall Semester Capstone Project Defense", "Academics", "Dec 22, 2026", 0xFF00E676, false, now - 1000),
        )
      )
      recordsDao.insertExams(
        listOf(
          ExamSummaryEntity("exm_1", school.id, "Mid Term Exam", "Jun 10, 2026", "Class 10-A", "Published", 100, 91.5, now - 1000),
          ExamSummaryEntity("exm_2", school.id, "Final Exam", "Dec 26, 2026", "All Classes", "Scheduled", 100, 92.5, now - 2000),
          ExamSummaryEntity("exm_3", school.id, "Annual Exam", "Mar 20, 2027", "All Classes", "Upcoming", 100, 89.0, now - 3000),
          ExamSummaryEntity("exm_4", academy.id, "Grand Mock Assessment", "Dec 28, 2026", "MDCAT Alpha", "Scheduled", 200, 174.0, now - 1000),
          ExamSummaryEntity("exm_5", college.id, "Pre-Board Practical", "Jan 12, 2027", "F.Sc Pre-Eng", "Upcoming", 100, 88.2, now - 1000),
          ExamSummaryEntity("exm_6", university.id, "Fall Final Examination", "Jan 18, 2027", "BS Computer Science", "Scheduled", 100, 90.8, now - 1000),
        )
      )

      // Seed Part 2 Operational Records per Institution
      val ops = db.operationsDao()
      ops.upsertAdmission(AdmissionEntity("adm_1", school.id, "Zara Tariq", "Tariq Jamil", "0300-7766554", "Class 10-A", "City Grammar", true, "Pending", "Dec 19, 2026", "Transfer certificate verified.", now))
      ops.upsertAdmission(AdmissionEntity("adm_2", school.id, "Saad Bilal", "Bilal Ahmed", "0322-9988112", "Class 9-B", "Al-Noor School", false, "Pending", "Dec 20, 2026", "Awaiting previous mark sheet.", now - 500))
      ops.upsertAdmission(AdmissionEntity("adm_3", academy.id, "Hira Saleem", "Saleem Akhtar", "0312-4455112", "MDCAT Alpha", "KIPS Prep", true, "Pending", "Dec 21, 2026", "Evening batch applicant.", now))

      ops.upsertAttendance(AttendanceRecordEntity("att_1", school.id, "Student", "stu_01", "Ayesha Khan", "Class 10-A", "Dec 21, 2026", "Present", "On time", now))
      ops.upsertAttendance(AttendanceRecordEntity("att_2", school.id, "Student", "stu_02", "Ali Raza", "Class 9-B", "Dec 21, 2026", "Present", "On time", now - 200))
      ops.upsertAttendance(AttendanceRecordEntity("att_3", school.id, "Student", "stu_04", "Muhammad Asif", "Class 10-A", "Dec 21, 2026", "Late", "10 min late", now - 300))
      ops.upsertAttendance(AttendanceRecordEntity("att_4", school.id, "Staff", "tch_01", "Dr. Sana Malik", "Mathematics", "Dec 21, 2026", "Present", "Full day", now - 400))

      ops.upsertFeeStructure(FeeStructureEntity("fs_1", school.id, "Tuition & Lab Fee", "Class 10-A", 25000L, "Term", now))
      ops.upsertFeeStructure(FeeStructureEntity("fs_2", school.id, "Tuition Fee", "Class 9-B", 22000L, "Term", now - 100))
      ops.upsertFeeStructure(FeeStructureEntity("fs_3", academy.id, "Batch Package", "MDCAT Alpha", 40000L, "Term", now))
      ops.upsertFeeStructure(FeeStructureEntity("fs_4", university.id, "Semester Credit Fee", "BS Computer Science", 85000L, "Semester", now))

      ops.upsertFeeTransaction(FeeTransactionEntity("ft_1", school.id, "stu_01", "Ayesha Khan", "RCP-2026-101", 18000L, 1000L, "Merit 10% Discount", "Bank Transfer", "Dec 12, 2026", now))
      ops.upsertFeeTransaction(FeeTransactionEntity("ft_2", school.id, "stu_02", "Ali Raza", "RCP-2026-102", 25000L, 0L, "", "Cash", "Dec 15, 2026", now - 1000))
      ops.upsertFeeTransaction(FeeTransactionEntity("ft_3", university.id, "stu_07", "Sara Khan", "RCP-UNI-501", 85000L, 0L, "", "Bank Transfer", "Dec 10, 2026", now))

      ops.upsertExpenseIncome(ExpenseIncomeEntity("ei_1", school.id, "Income", "December Fee Collection", "Tuition", 80000L, "Dec 18, 2026", "Verified offline vouchers", now))
      ops.upsertExpenseIncome(ExpenseIncomeEntity("ei_2", school.id, "Expense", "Science Lab Apparatus", "Supplies", 18500L, "Dec 16, 2026", "Physics optics kits", now - 500))
      ops.upsertExpenseIncome(ExpenseIncomeEntity("ei_3", school.id, "Expense", "Campus Electricity & Solar", "Utilities", 24000L, "Dec 14, 2026", "Monthly bill", now - 1000))

      ops.upsertExamMark(ExamMarkEntity("mk_1", school.id, "exm_1", "Mid Term Exam", "stu_01", "Ayesha Khan", "Mathematics", 95, 100, "A+", "Outstanding analytical work", now))
      ops.upsertExamMark(ExamMarkEntity("mk_2", school.id, "exm_1", "Mid Term Exam", "stu_01", "Ayesha Khan", "Physics", 91, 100, "A+", "Excellent practicals", now - 200))
      ops.upsertExamMark(ExamMarkEntity("mk_3", school.id, "exm_1", "Mid Term Exam", "stu_03", "Fatima Zahra", "Computer Science", 96, 100, "A+", "Top of cohort", now - 400))

      ops.upsertDepartmentProgram(DepartmentProgramEntity("dp_1", school.id, "Sciences & STEM Wing", "Department", "Dr. Sana Malik", "Annual", now))
      ops.upsertDepartmentProgram(DepartmentProgramEntity("dp_2", college.id, "Faculty of Pre-Engineering", "Program", "Dr. Nadia Kamran", "2 Years", now))
      ops.upsertDepartmentProgram(DepartmentProgramEntity("dp_3", university.id, "Department of Computer Science", "Department", "Dr. Faisal Shah", "8 Semesters", now))

      ops.upsertTimetableSlot(TimetableSlotEntity("tt_1", school.id, "Mon", "08:00 - 09:00", "Class 10-A", "Mathematics", "Dr. Sana Malik", "Room 101", now))
      ops.upsertTimetableSlot(TimetableSlotEntity("tt_2", school.id, "Mon", "09:00 - 10:00", "Class 10-A", "Physics", "Mr. Ahmed Raza", "Physics Lab", now - 100))
      ops.upsertTimetableSlot(TimetableSlotEntity("tt_3", school.id, "Tue", "10:00 - 11:00", "Class 9-B", "English", "Mrs. Ayesha Javed", "Room 104", now - 200))
      ops.upsertTimetableSlot(TimetableSlotEntity("tt_4", university.id, "Wed", "11:00 - 12:30", "BS Computer Science", "Distributed Systems", "Dr. Faisal Shah", "CS Auditorium", now))

      ops.upsertLibraryBook(LibraryBookEntity("bk_1", school.id, "978-0134685991", "Effective Kotlin & Architecture", "M. Moskala", "Computer Science", 12, 10, "A-12", now))
      ops.upsertLibraryBook(LibraryBookEntity("bk_2", school.id, "978-0321573513", "Algorithms & Logic", "R. Sedgewick", "Mathematics", 8, 7, "B-04", now - 200))
      ops.upsertLibraryBook(LibraryBookEntity("bk_3", college.id, "978-0073380711", "University Physics", "H. Young", "Physics", 15, 13, "P-09", now))

      ops.upsertLibraryIssue(LibraryIssueEntity("iss_1", school.id, "bk_1", "Effective Kotlin & Architecture", "Ayesha Khan", "Dec 10, 2026", "Dec 24, 2026", "", 0L, "Issued", now))
      ops.upsertLibraryIssue(LibraryIssueEntity("iss_2", school.id, "bk_2", "Algorithms & Logic", "Muhammad Asif", "Dec 01, 2026", "Dec 15, 2026", "", 250L, "Overdue", now - 500))

      ops.upsertTransportRoute(TransportRouteEntity("tr_1", school.id, "Route A — Sector G-11 & F-10", "ISB-EMS-104", "Kamran Raza", "0300-5556677", 34, "Active", 4500L, now))
      ops.upsertTransportRoute(TransportRouteEntity("tr_2", school.id, "Route B — Bahria & DHA Express", "ISB-EMS-208", "Tariq Mehmood", "0305-8899112", 28, "Service Due", 5500L, now - 300))

      ops.upsertHostelRoom(HostelRoomEntity("hr_1", school.id, "Iqbal Block", "B-101", 4, 3, 12000L, "Available", now))
      ops.upsertHostelRoom(HostelRoomEntity("hr_2", college.id, "Jinnah Wing", "J-204", 2, 2, 15000L, "Full", now))
      ops.upsertHostelRoom(HostelRoomEntity("hr_3", university.id, "Scholars Hall", "S-310", 2, 1, 18000L, "Available", now))

      ops.upsertHostelResident(HostelResidentEntity("res_1", school.id, "hr_1", "B-101", "Ali Raza", "STU002", "Paid", "Present", now))
      ops.upsertHostelResident(HostelResidentEntity("res_2", college.id, "hr_2", "J-204", "Zainab Noor", "COL201", "Due", "Present", now))

      ops.upsertPayroll(PayrollRecordEntity("pay_1", school.id, "Dr. Sana Malik", "Senior Math Faculty", "December 2026", 115000L, 12000L, 3500L, 123500L, "Paid", now))
      ops.upsertPayroll(PayrollRecordEntity("pay_2", school.id, "Bilal Qureshi", "Senior Accountant", "December 2026", 85000L, 8000L, 2000L, 91000L, "Pending", now - 200))

      ops.upsertLeaveRequest(LeaveRequestEntity("lv_1", school.id, "Mrs. Ayesha Javed", "Teacher", "Casual", "Dec 23 - Dec 24, 2026", "Family commitment", "Pending", now))

      ops.upsertMessage(InternalMessageEntity("msg_1", school.id, "Dr. Ayesha Siddiqui", "All Teachers", "Final Exam Paper Moderation", "Please submit sealed question papers to the examination cell before Dec 23.", "Dec 20, 2026", false, now))
      ops.upsertMessage(InternalMessageEntity("msg_2", school.id, "Bilal Qureshi", "Parents", "Term Fee Clearance Reminder", "Parents with pending balances can generate offline receipts from Accounts.", "Dec 19, 2026", true, now - 500))

      ops.upsertCertificate(CertificateRecordEntity("cert_1", school.id, "Bonafide", "Ayesha Khan", "EMS-CERT-2026-01", "Dec 18, 2026", "Confirmed regular student of Class 10-A with 96% attendance.", "", now))
      ops.upsertCertificate(CertificateRecordEntity("cert_2", school.id, "Character", "Fatima Zahra", "EMS-CERT-2026-02", "Dec 15, 2026", "Exemplary conduct and academic distinction.", "", now - 500))

      ops.upsertDocument(LocalDocumentEntity("doc_1", school.id, "stu_01", "Student", "Admission Form & Birth Certificate.pdf", "application/pdf", "local://ems_vault/stu_01_admission.pdf", "Apr 05, 2026", now))

      ops.upsertEvent(EventEntity("evt_1", school.id, "Annual Sports Gala & Prize Distribution", "Sports", "Jan 15, 2027", "Main Campus Ground", "Inter-house athletics, cricket & academic excellence awards.", now))
      ops.upsertEvent(EventEntity("evt_2", school.id, "Winter Break Holidays", "Holiday", "Dec 30 - Jan 05", "All Campuses", "Scheduled winter break for students and faculty.", now - 500))
      ops.upsertEvent(EventEntity("evt_3", university.id, "National AI & Robotics Expo", "Academic", "Feb 04, 2027", "NTU Main Auditorium", "Undergraduate research showcase.", now))

      ops.upsertComplaint(ComplaintEntity("cmp_1", school.id, "Imran Khan (Parent)", "Transport", "Route A Morning Timing", "Requesting 5-minute earlier pickup near G-11 Markaz.", "In Review", "Transport Manager reviewing stop schedule.", "Dec 19, 2026", now))
    }
  }
}
