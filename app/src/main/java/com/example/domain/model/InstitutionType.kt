package com.example.domain.model

enum class InstitutionType(
  val displayName: String,
  val subtitle: String,
  val defaultModules: Set<EmsModule>,
) {
  SCHOOL(
    displayName = "School",
    subtitle = "K-12 classes, admissions, attendance, fees & transport",
    defaultModules =
      setOf(
        EmsModule.STUDENTS,
        EmsModule.TEACHERS,
        EmsModule.ADMISSIONS,
        EmsModule.ATTENDANCE,
        EmsModule.FEES_ACCOUNTS,
        EmsModule.EXAMS_RESULTS,
        EmsModule.ACADEMICS,
        EmsModule.TIMETABLE,
        EmsModule.LIBRARY,
        EmsModule.TRANSPORT,
        EmsModule.COMMUNICATION,
        EmsModule.REPORTS_ANALYTICS,
        EmsModule.CERTIFICATES,
        EmsModule.EVENTS,
        EmsModule.COMPLAINTS,
      ),
  ),
  ACADEMY(
    displayName = "Academy",
    subtitle = "Coaching batches, admissions, test series, fees & analytics",
    defaultModules =
      setOf(
        EmsModule.STUDENTS,
        EmsModule.TEACHERS,
        EmsModule.ADMISSIONS,
        EmsModule.ATTENDANCE,
        EmsModule.FEES_ACCOUNTS,
        EmsModule.EXAMS_RESULTS,
        EmsModule.ACADEMICS,
        EmsModule.TIMETABLE,
        EmsModule.COMMUNICATION,
        EmsModule.REPORTS_ANALYTICS,
        EmsModule.CERTIFICATES,
        EmsModule.EVENTS,
        EmsModule.COMPLAINTS,
      ),
  ),
  COLLEGE(
    displayName = "College",
    subtitle = "Intermediate & degree programs, labs, hostel, library & exams",
    defaultModules = EmsModule.entries.toSet(),
  );

  companion object {
    fun fromNameOrDefault(raw: String): InstitutionType =
      when {
        raw.equals("UNIVERSITY", ignoreCase = true) -> COLLEGE
        else -> entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SCHOOL
      }
  }
}
