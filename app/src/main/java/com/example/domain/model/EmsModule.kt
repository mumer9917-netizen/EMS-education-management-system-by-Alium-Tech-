package com.example.domain.model

enum class EmsModule(
  val title: String,
  val shortDescription: String,
) {
  STUDENTS("Students", "Records, admissions, guardians & promotion"),
  TEACHERS("Teachers & Staff", "Faculty, support staff, workload & salaries"),
  ADMISSIONS("Admissions", "Applications, verification & direct enrollment"),
  ATTENDANCE("Attendance", "Daily student & staff check-ins and reports"),
  FEES_ACCOUNTS("Fees & Accounts", "Vouchers, scholarships, dues, income & expense"),
  EXAMS_RESULTS("Examinations", "Schedules, marks entry, grading & report cards"),
  ACADEMICS("Academics", "Classes, sections, subjects, courses & programs"),
  TIMETABLE("Time Table", "Weekly class schedules, teachers & room slots"),
  LIBRARY("Library", "Books inventory, issue, return & overdue fines"),
  TRANSPORT("Transport", "Vehicles, drivers, routes & maintenance"),
  HOSTEL("Hostel", "Blocks, rooms, residents, fees & attendance"),
  HR_PAYROLL("HR & Payroll", "Employee salaries, deductions & leave requests"),
  COMMUNICATION("Communication", "Internal messages, announcements & alerts"),
  REPORTS_ANALYTICS("Reports & Analytics", "Academic, attendance & financial PDF/Excel exports"),
  CERTIFICATES("Certificates & Docs", "Character, transfer, bonafide PDFs & vault"),
  EVENTS("Events & Calendar", "Campus events, holidays & sports activities"),
  COMPLAINTS("Complaints & Feedback", "Ticket tracking, status & official responses"),
  NOTIFICATIONS("Local Notices", "Device-local reminders & notice board"),
  ACADEMIC_RESOURCES("Course Resources", "Courses, credits & department syllabi");

  companion object {
    fun fromNameOrNull(raw: String): EmsModule? =
      entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
  }
}
