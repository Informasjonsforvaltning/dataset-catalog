package no.fdk.datasetcatalog.migration

import no.fdk.datasetcatalog.utils.ApiTestContext
import no.fdk.datasetcatalog.utils.DB_PASSWORD
import no.fdk.datasetcatalog.utils.DB_USER
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.springframework.core.io.ClassPathResource
import org.springframework.jdbc.datasource.init.ScriptUtils
import java.sql.Connection
import java.sql.DriverManager
import kotlin.test.assertEquals

private const val ACTIVITY_TYPE = "https://data.norge.no/vocabulary/provenance-activity-type"

@Tag("contract")
class ProvenanceMigrationTest : ApiTestContext() {
    @Test
    fun `provenance is migrated to wasGeneratedBy and isAuthoritative`() {
        DriverManager.getConnection(postgresJdbcUrl, DB_USER, DB_PASSWORD).use { conn ->
            conn.createStatement().use { statement ->
                statement.execute("DROP SCHEMA IF EXISTS provenance_migration CASCADE")
                statement.execute("CREATE SCHEMA provenance_migration")
                statement.execute("SET search_path TO provenance_migration")
                statement.execute("CREATE TABLE datasets (id text PRIMARY KEY, data jsonb)")
                statement.execute(
                    """
                    INSERT INTO datasets (id, data) VALUES
                        ('bruker', '{"provenance": "http://data.brreg.no/datakatalog/provinens/bruker"}'),
                        ('tredjepart', '{"provenance": "http://data.brreg.no/datakatalog/provinens/tredjepart"}'),
                        ('vedtak', '{"provenance": "http://data.brreg.no/datakatalog/provenance/vedtak"}'),
                        ('nasjonal', '{"provenance": "http://data.brreg.no/datakatalog/provinens/nasjonal"}'),
                        ('existing', '{"provenance": "http://data.brreg.no/datakatalog/provinens/bruker", "wasGeneratedBy": ["$ACTIVITY_TYPE#ai-creation"]}'),
                        ('unknown', '{"provenance": "http://example.com/other"}'),
                        ('none', '{}')
                    """,
                )
            }

            ScriptUtils.executeSqlScript(conn, ClassPathResource("db/migration/V4__migrate_provenance_to_was_generated_by.sql"))

            assertEquals(
                mapOf(
                    "bruker" to """["$ACTIVITY_TYPE#collecting-from-user"]""",
                    "tredjepart" to """["$ACTIVITY_TYPE#collecting-from-third-party"]""",
                    "vedtak" to """["$ACTIVITY_TYPE#administrative-decision"]""",
                    "nasjonal" to null,
                    "existing" to """["$ACTIVITY_TYPE#ai-creation"]""",
                    "unknown" to null,
                    "none" to null,
                ),
                conn.valuesOf("wasGeneratedBy"),
            )
            assertEquals(
                mapOf(
                    "bruker" to null,
                    "tredjepart" to null,
                    "vedtak" to null,
                    "nasjonal" to "true",
                    "existing" to null,
                    "unknown" to null,
                    "none" to null,
                ),
                conn.valuesOf("isAuthoritative"),
            )

            conn.createStatement().use { it.execute("DROP SCHEMA provenance_migration CASCADE") }
        }
    }

    private fun Connection.valuesOf(field: String): Map<String, String?> = createStatement().use { statement ->
        statement.executeQuery("SELECT id, data -> '$field' AS value FROM datasets").use { result ->
            generateSequence { if (result.next()) result.getString("id") to result.getString("value") else null }
                .toMap()
        }
    }
}
