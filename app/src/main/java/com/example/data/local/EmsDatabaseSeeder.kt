package com.example.data.local

import androidx.room.withTransaction
import com.example.data.local.entity.PermissionEntity
import com.example.data.local.entity.RoleEntity
import com.example.data.local.entity.RolePermissionCrossRef
import com.example.domain.model.EmsPermission
import com.example.domain.model.EmsRole
import com.example.security.KeystoreCryptoManager

object PasswordHasher {
  fun hash(password: String): String = KeystoreCryptoManager.hashSecret(password)
}

/**
 * Seeds ONLY structural RBAC metadata (roles & permissions).
 * Zero demo institutions, users, students, teachers, fees, attendance, or academic data are seeded
 * so the application starts completely clean for real institutional setup.
 */
class EmsDatabaseSeeder(private val db: EmsDatabase) {
  suspend fun seedIfEmpty() {
    val authDao = db.authAndRoleDao()
    if (authDao.countRoles() > 0) return

    db.withTransaction {
      if (authDao.countRoles() > 0) return@withTransaction
      authDao.insertRoles(EmsRole.entries.map { RoleEntity(it.name, it.title, it.description) })
      authDao.insertPermissions(EmsPermission.entries.map { PermissionEntity(it.name, it.title) })
      authDao.insertRolePermissions(
        EmsRole.entries.flatMap { role ->
          role.permissions.map { perm -> RolePermissionCrossRef(role.name, perm.name) }
        }
      )
    }
  }
}
