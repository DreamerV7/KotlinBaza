package kotlinbaza.data

import kotlinbaza.Permission
import kotlinbaza.PermissionRepository
import kotlinbaza.Resource
import kotlinbaza.ResourceRepository
import kotlinbaza.User
import kotlinbaza.UserRepository
import org.springframework.stereotype.Repository

@Repository
class JpaUserAdapter(private val repository: UserJpaRepository) : UserRepository {
    override fun findByLogin(login: String): User? =
        repository.findByUsername(login)?.let { User(it.username, it.passwordHash, it.salt) }
}

@Repository
class JpaResourceAdapter(private val repository: ResourceJpaRepository) : ResourceRepository {
    override fun findByPath(path: String): Resource? =
        repository.findByTitle(path)?.let { Resource(it.title, it.maxVolume) }
}

@Repository
class JpaPermissionAdapter(private val repository: PermissionJpaRepository) : PermissionRepository {
    override fun findAll(): List<Permission> =
        repository.findAll()
            .groupBy({ it.user.username to it.resource.title }, { it.action })
            .map { (key, actions) -> Permission(key.first, key.second, actions.toSet()) }
}
