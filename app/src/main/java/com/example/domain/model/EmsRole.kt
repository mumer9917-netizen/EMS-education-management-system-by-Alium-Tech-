package com.example.domain.model

enum class EmsPermission(val title: String) {
  MANAGE_INSTITUTION("Manage Institution Settings"),
  MANAGE_USERS_ROLES("Manage Users & Roles"),
  VIEW_STUDENTS("View Student Records"),
  EDIT_STUDENTS("Manage Student Records"),
  VIEW_TEACHERS("View Faculty Records"),
  EDIT_TEACHERS("Manage Faculty Records"),
  MARK_ATTENDANCE("Mark Attendance"),
  VIEW_ATTENDANCE("View Attendance"),
  MANAGE_FEES("Manage Fees & Accounts"),
  VIEW_FEES("View Fee Status"),
  MANAGE_EXAMS("Manage Exams & Grading"),
  VIEW_EXAMS("View Exam Schedules & Results"),
  MANAGE_TIMETABLE("Manage Timetable"),
  VIEW_TIMETABLE("View Timetable"),
  MANAGE_LIBRARY("Manage Library Inventory"),
  VIEW_LIBRARY("Access Library Catalog"),
  MANAGE_TRANSPORT("Manage Fleet & Routes"),
  VIEW_TRANSPORT("View Transport Routes"),
  MANAGE_HOSTEL("Manage Hostel Rooms"),
  MANAGE_HR_PAYROLL("Manage HR & Payroll"),
  VIEW_REPORTS("View Reports & Analytics"),
  SEND_NOTIFICATIONS("Broadcast Notifications"),
}

enum class EmsRole(
  val title: String,
  val shortTag: String,
  val description: String,
  val permissions: Set<EmsPermission>,
  val visibleModules: List<EmsModule>,
) {
  SUPER_ADMIN(
    title = "Super Admin",
    shortTag = "Super Admin",
    description = "Full multi-institution governance, modules, roles & system analytics",
    permissions = EmsPermission.entries.toSet(),
    visibleModules = EmsModule.entries.toList(),
  ),
  INSTITUTION_ADMIN(
    title = "Institution Admin",
    shortTag = "Admin",
    description = "Campus operations, admissions, fees, staff & academic setup",
    permissions = EmsPermission.entries.toSet(),
    visibleModules = EmsModule.entries.toList(),
  ),
  PRINCIPAL(
    title = "Principal",
    shortTag = "Principal",
    description = "Academic leadership, faculty oversight, exams & campus discipline",
    permissions =
      setOf(
        EmsPermission.MANAGE_INSTITUTION,
        EmsPermission.VIEW_STUDENTS,
        EmsPermission.EDIT_STUDENTS,
        EmsPermission.VIEW_TEACHERS,
        EmsPermission.EDIT_TEACHERS,
        EmsPermission.VIEW_ATTENDANCE,
        EmsPermission.VIEW_FEES,
        EmsPermission.MANAGE_EXAMS,
        EmsPermission.VIEW_EXAMS,
        EmsPermission.MANAGE_TIMETABLE,
        EmsPermission.VIEW_TIMETABLE,
        EmsPermission.VIEW_LIBRARY,
        EmsPermission.VIEW_TRANSPORT,
        EmsPermission.VIEW_REPORTS,
        EmsPermission.SEND_NOTIFICATIONS,
      ),
    visibleModules =
      listOf(
        EmsModule.STUDENTS,
        EmsModule.TEACHERS,
        EmsModule.ADMISSIONS,
        EmsModule.ATTENDANCE,
        EmsModule.ACADEMICS,
        EmsModule.EXAMS_RESULTS,
        EmsModule.TIMETABLE,
        EmsModule.REPORTS_ANALYTICS,
        EmsModule.CERTIFICATES,
        EmsModule.COMMUNICATION,
        EmsModule.EVENTS,
        EmsModule.COMPLAINTS,
      ),
  ),
  DIRECTOR(
    title = "Director",
    shortTag = "Director",
    description = "Executive KPIs, financial health, payroll & strategic growth",
    permissions =
      setOf(
        EmsPermission.MANAGE_INSTITUTION,
        EmsPermission.VIEW_STUDENTS,
        EmsPermission.VIEW_TEACHERS,
        EmsPermission.VIEW_ATTENDANCE,
        EmsPermission.VIEW_FEES,
        EmsPermission.VIEW_EXAMS,
        EmsPermission.MANAGE_HR_PAYROLL,
        EmsPermission.VIEW_REPORTS,
        EmsPermission.SEND_NOTIFICATIONS,
      ),
    visibleModules =
      listOf(
        EmsModule.REPORTS_ANALYTICS,
        EmsModule.FEES_ACCOUNTS,
        EmsModule.HR_PAYROLL,
        EmsModule.STUDENTS,
        EmsModule.TEACHERS,
        EmsModule.ADMISSIONS,
        EmsModule.EXAMS_RESULTS,
        EmsModule.ATTENDANCE,
        EmsModule.COMMUNICATION,
        EmsModule.EVENTS,
        EmsModule.COMPLAINTS,
      ),
  ),
  TEACHER(
    title = "Teacher",
    shortTag = "Teacher",
    description = "Class attendance, timetable, exams grading & academic handouts",
    permissions =
      setOf(
        EmsPermission.VIEW_STUDENTS,
        EmsPermission.MARK_ATTENDANCE,
        EmsPermission.VIEW_ATTENDANCE,
        EmsPermission.MANAGE_EXAMS,
        EmsPermission.VIEW_EXAMS,
        EmsPermission.VIEW_TIMETABLE,
        EmsPermission.VIEW_LIBRARY,
        EmsPermission.SEND_NOTIFICATIONS,
      ),
    visibleModules =
      listOf(
        EmsModule.ATTENDANCE,
        EmsModule.TIMETABLE,
        EmsModule.STUDENTS,
        EmsModule.EXAMS_RESULTS,
        EmsModule.ACADEMICS,
        EmsModule.LIBRARY,
        EmsModule.COMMUNICATION,
        EmsModule.EVENTS,
      ),
  ),
  STUDENT(
    title = "Student",
    shortTag = "Student",
    description = "Personal attendance, timetable, exam results, fees & library",
    permissions =
      setOf(
        EmsPermission.VIEW_ATTENDANCE,
        EmsPermission.VIEW_FEES,
        EmsPermission.VIEW_EXAMS,
        EmsPermission.VIEW_TIMETABLE,
        EmsPermission.VIEW_LIBRARY,
        EmsPermission.VIEW_TRANSPORT,
      ),
    visibleModules =
      listOf(
        EmsModule.ATTENDANCE,
        EmsModule.TIMETABLE,
        EmsModule.EXAMS_RESULTS,
        EmsModule.FEES_ACCOUNTS,
        EmsModule.LIBRARY,
        EmsModule.ACADEMICS,
        EmsModule.TRANSPORT,
        EmsModule.COMMUNICATION,
        EmsModule.EVENTS,
        EmsModule.COMPLAINTS,
      ),
  ),
  PARENT(
    title = "Parent",
    shortTag = "Parent",
    description = "Ward progress, attendance alerts, fee vouchers & bus tracking",
    permissions =
      setOf(
        EmsPermission.VIEW_ATTENDANCE,
        EmsPermission.VIEW_FEES,
        EmsPermission.VIEW_EXAMS,
        EmsPermission.VIEW_TIMETABLE,
        EmsPermission.VIEW_TRANSPORT,
      ),
    visibleModules =
      listOf(
        EmsModule.ATTENDANCE,
        EmsModule.FEES_ACCOUNTS,
        EmsModule.EXAMS_RESULTS,
        EmsModule.TIMETABLE,
        EmsModule.TRANSPORT,
        EmsModule.COMMUNICATION,
        EmsModule.EVENTS,
        EmsModule.COMPLAINTS,
      ),
  ),
  ACCOUNTANT(
    title = "Accountant",
    shortTag = "Accountant",
    description = "Fee collection, pending dues, staff payroll & financial reports",
    permissions =
      setOf(
        EmsPermission.VIEW_STUDENTS,
        EmsPermission.MANAGE_FEES,
        EmsPermission.VIEW_FEES,
        EmsPermission.MANAGE_HR_PAYROLL,
        EmsPermission.VIEW_REPORTS,
      ),
    visibleModules =
      listOf(
        EmsModule.FEES_ACCOUNTS,
        EmsModule.HR_PAYROLL,
        EmsModule.REPORTS_ANALYTICS,
        EmsModule.STUDENTS,
        EmsModule.COMMUNICATION,
      ),
  ),
  LIBRARIAN(
    title = "Librarian",
    shortTag = "Librarian",
    description = "Catalog management, book circulation, e-books & journals",
    permissions =
      setOf(
        EmsPermission.VIEW_STUDENTS,
        EmsPermission.VIEW_TEACHERS,
        EmsPermission.MANAGE_LIBRARY,
        EmsPermission.VIEW_LIBRARY,
      ),
    visibleModules =
      listOf(
        EmsModule.LIBRARY,
        EmsModule.ACADEMICS,
        EmsModule.STUDENTS,
        EmsModule.COMMUNICATION,
      ),
  ),
  TRANSPORT_MANAGER(
    title = "Transport Manager",
    shortTag = "Transport",
    description = "Fleet routes, driver rosters, fuel logs & student shuttles",
    permissions =
      setOf(
        EmsPermission.VIEW_STUDENTS,
        EmsPermission.MANAGE_TRANSPORT,
        EmsPermission.VIEW_TRANSPORT,
      ),
    visibleModules =
      listOf(
        EmsModule.TRANSPORT,
        EmsModule.STUDENTS,
        EmsModule.COMMUNICATION,
      ),
  );

  fun hasPermission(permission: EmsPermission): Boolean = permission in permissions

  companion object {
    fun fromNameOrDefault(raw: String): EmsRole =
      entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: STUDENT
  }
}
