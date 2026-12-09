package kotlinbaza.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint

@Entity
@Table(name = "access_users")
open class UserEntity(
    @Column(nullable = false, unique = true) open var username: String = "",
    @Column(name = "password_hash", nullable = false, length = 64) open var passwordHash: String = "",
    @Column(nullable = false) open var salt: String = ""
) {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    open var id: Long? = null
}

@Entity
@Table(name = "access_resources")
open class ResourceEntity(
    @Column(nullable = false, unique = true, length = 1024) open var title: String = "",
    @Column(name = "max_volume", nullable = false) open var maxVolume: Int = 0
) {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    open var id: Long? = null
}

@Entity
@Table(
    name = "access_permissions",
    uniqueConstraints = [UniqueConstraint(columnNames = ["user_id", "resource_id", "action"])]
)
open class PermissionEntity(
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    open var user: UserEntity = UserEntity(),
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resource_id", nullable = false)
    open var resource: ResourceEntity = ResourceEntity(),
    @Column(nullable = false, length = 16) open var action: String = ""
) {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    open var id: Long? = null
}
