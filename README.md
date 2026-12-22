# EMS — Education Management System (100% Offline Edition)

**Tagline:** *Happy Institute, Happy Future.*  
**Prepared by:** Alium Tech  

## Overview
EMS (Education Management System) is a native Kotlin & Jetpack Compose Android application designed for **Schools, Academies, Colleges, and Universities**. It operates **100% offline** in Airplane Mode with zero internet permissions, zero cloud dependencies, and full institution-level data isolation stored in a local Room SQLite database.

## Key Features
- **Liquid Glass UI**: AMOLED dark & frosted light themes, English (LTR) & Urdu (RTL) support.
- **4 Institution Types**: School, Academy, College, University with strict `institutionId` isolation.
- **10 User Roles**: Super Admin, Institution Admin, Principal, Director, Teacher, Student, Parent, Accountant, Librarian, Transport Manager.
- **Complete Offline Modules**:
  - Students (Admissions, Profiles, Guardians, Local Documents, Promotion/Transfer)
  - Teachers & Staff (Faculty, Support Staff, Qualifications & Salaries)
  - Admissions (Verification, Approval -> Auto-Enrollment Transaction)
  - Attendance (Daily Student & Staff check-ins, Present/Absent/Late/Leave)
  - Fees & Accounts (Structures, Receipts, Scholarships/Discounts, Income/Expense Ledger, PDF Vouchers)
  - Examinations (Schedules, Marks Entry with Auto-Grading, PDF Report Cards)
  - Academics & Timetable (Classes, Sections, Subjects, Courses, Departments/Programs, Weekly Slots)
  - Library (Catalog, Transactional Issue/Return Stock Updates, Overdue Fines)
  - Transport (Routes, Vehicles, Drivers, Maintenance Status)
  - Hostel (Blocks, Rooms, Occupancy, Residents, Fee/Attendance Status)
  - HR & Payroll (Salary Slips with Net Calculation, Leave Approvals)
  - Communication, Events & Calendar, Complaints & Feedback, Local Notifications
  - Reports & Analytics (Canvas KPI Charts, PDF & Excel `.xls` SAF Exports)
  - Certificates & Local Document Vault (Character, Transfer, Bonafide, Custom PDFs)
- **Offline Security & Backup**:
  - Android Keystore AES-GCM encrypted PIN Lock & Salted SHA-256 local credentials
  - SAF JSON Backup & Restore with SHA-256 checksum verification

## GitHub Actions APK Workflow
`.github/workflows/android.yml` builds and tests the app automatically and generates `EMS-debug.apk` (or signed `EMS.apk` when `RELEASE_KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` secrets are configured).
