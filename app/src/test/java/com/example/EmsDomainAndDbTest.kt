package com.example

import com.example.data.local.PasswordHasher
import com.example.domain.model.EmsModule
import com.example.domain.model.EmsPermission
import com.example.domain.model.EmsRole
import com.example.domain.model.InstitutionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EmsDomainAndDbTest {
  @Test
  fun allTenRoles_existAndEnforcePermissions() {
    assertEquals(10, EmsRole.entries.size)
    assertTrue(EmsRole.SUPER_ADMIN.hasPermission(EmsPermission.MANAGE_USERS_ROLES))
    assertTrue(EmsRole.TEACHER.hasPermission(EmsPermission.MARK_ATTENDANCE))
    assertFalse(EmsRole.STUDENT.hasPermission(EmsPermission.EDIT_STUDENTS))
    assertFalse(EmsRole.PARENT.hasPermission(EmsPermission.MANAGE_FEES))
    assertTrue(EmsRole.ACCOUNTANT.hasPermission(EmsPermission.MANAGE_FEES))
    assertTrue(EmsRole.LIBRARIAN.hasPermission(EmsPermission.MANAGE_LIBRARY))
    assertTrue(EmsRole.TRANSPORT_MANAGER.hasPermission(EmsPermission.MANAGE_TRANSPORT))
  }

  @Test
  fun allThreeInstitutionTypes_haveDistinctModulePresets() {
    assertEquals(3, InstitutionType.entries.size)
    assertTrue(EmsModule.TRANSPORT in InstitutionType.SCHOOL.defaultModules)
    assertTrue(EmsModule.HOSTEL in InstitutionType.COLLEGE.defaultModules)
    assertTrue(EmsModule.REPORTS_ANALYTICS in InstitutionType.ACADEMY.defaultModules)
    assertEquals(InstitutionType.COLLEGE, InstitutionType.fromNameOrDefault("UNIVERSITY"))
  }

  @Test
  fun passwordHasher_isDeterministicAndNonPlaintext() {
    val hash1 = PasswordHasher.hash("ems12345")
    val hash2 = PasswordHasher.hash("ems12345")
    val hashDifferent = PasswordHasher.hash("otherPass")
    assertEquals(hash1, hash2)
    assertNotEquals("ems12345", hash1)
    assertNotEquals(hash1, hashDifferent)
  }
}
