package kotlinbaza.data

import kotlinbaza.domain.PermissionEntity
import kotlinbaza.domain.ResourceEntity
import kotlinbaza.domain.UserEntity
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository

interface UserJpaRepository : JpaRepository<UserEntity, Long> {
    fun findByUsername(username: String): UserEntity?
}

interface ResourceJpaRepository : JpaRepository<ResourceEntity, Long> {
    fun findByTitle(title: String): ResourceEntity?
    fun existsByTitle(title: String): Boolean
}

interface PermissionJpaRepository : JpaRepository<PermissionEntity, Long> {
    fun findAllByUserId(userId: Long): List<PermissionEntity>

    @EntityGraph(attributePaths = ["user", "resource"])
    override fun findAll(): List<PermissionEntity>
}
