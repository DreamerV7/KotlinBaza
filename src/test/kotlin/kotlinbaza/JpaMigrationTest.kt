package kotlinbaza

import kotlinbaza.data.PermissionJpaRepository
import kotlinbaza.data.ResourceJpaRepository
import kotlinbaza.data.UserJpaRepository
import kotlinbaza.domain.PermissionEntity
import kotlinbaza.domain.ResourceEntity
import kotlinbaza.domain.UserEntity
import org.flywaydb.core.Flyway
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import org.h2.tools.RunScript

@SpringBootTest(properties = [
    "spring.datasource.url=jdbc:h2:mem:application-test",
    "kotlinbaza.cli.enabled=false"
])
class JpaMigrationTest {
    @Autowired private lateinit var users: UserJpaRepository
    @Autowired private lateinit var resources: ResourceJpaRepository
    @Autowired private lateinit var permissions: PermissionJpaRepository

    @Test
    @Transactional
    fun shouldPersistAllThreeEntitiesAndFindRelatedPermissions() {
        val user = users.saveAndFlush(UserEntity("carol", "hash", "salt"))
        val resource = resources.saveAndFlush(ResourceEntity("D", 10))
        val grant = permissions.saveAndFlush(PermissionEntity(user, resource, "read"))

        assertNotNull(user.id)
        assertNotNull(resource.id)
        assertNotNull(grant.id)
        assertEquals(user.id, users.findByUsername("carol")?.id)
        assertTrue(resources.existsByTitle("D"))
        assertEquals(listOf(grant.id), permissions.findAllByUserId(requireNotNull(user.id)).map { it.id })
    }

    @Test
    fun shouldPreserveExistingDataAndApplyMigrationsOnlyOnce(@TempDir directory: Path) {
        val url = "jdbc:h2:" + directory.resolve("legacy").toString().replace('\\', '/')
        DriverManager.getConnection(url, "sa", "").use { connection ->
            for (file in listOf("scripts/init.sql", "scripts/fill.sql")) {
                Files.newBufferedReader(Path.of(file)).use { RunScript.execute(connection, it) }
            }
            connection.createStatement().use {
                it.executeUpdate("UPDATE resources SET max_volume = 42 WHERE path = 'A'")
                it.executeUpdate("DELETE FROM permissions WHERE user_login = 'alice' AND action = 'read'")
            }
        }

        val flyway = Flyway.configure().dataSource(url, "sa", "")
            .baselineOnMigrate(true).baselineVersion("0").load()
        assertEquals(3, flyway.migrate().migrationsExecuted)
        assertEquals(0, flyway.migrate().migrationsExecuted)
        DriverManager.getConnection(url, "sa", "").use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery("SELECT max_volume FROM access_resources WHERE title = 'A'").use {
                    assertTrue(it.next())
                    assertEquals(42, it.getInt(1))
                }
                statement.executeQuery("SELECT COUNT(*) FROM access_permissions").use {
                    assertTrue(it.next())
                    assertEquals(2, it.getInt(1))
                }
            }
        }
    }
}
