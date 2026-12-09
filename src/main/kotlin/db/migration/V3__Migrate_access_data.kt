package db.migration

import org.flywaydb.core.api.migration.BaseJavaMigration
import org.flywaydb.core.api.migration.Context
import org.springframework.core.io.ClassPathResource
import org.springframework.jdbc.datasource.init.ScriptUtils

class V3__Migrate_access_data : BaseJavaMigration() {
    override fun migrate(context: Context) {
        val connection = context.connection
        val hasLegacyData = connection.metaData
            .getTables(null, "PUBLIC", "APP_USERS", arrayOf("TABLE"))
            .use { it.next() }

        if (!hasLegacyData) {
            ScriptUtils.executeSqlScript(connection, ClassPathResource("db/seed.sql"))
            return
        }

        connection.createStatement().use { statement ->
            statement.executeUpdate("""
                INSERT INTO access_users (username, password_hash, salt)
                SELECT login, password_hash, salt FROM app_users
            """.trimIndent())
            statement.executeUpdate("""
                INSERT INTO access_resources (title, max_volume)
                SELECT path, max_volume FROM resources
            """.trimIndent())
            statement.executeUpdate("""
                INSERT INTO access_permissions (user_id, resource_id, action)
                SELECT u.id, r.id, p.action FROM permissions p
                JOIN access_users u ON u.username = p.user_login
                JOIN access_resources r ON r.title = p.resource_path
            """.trimIndent())
        }
    }
}
