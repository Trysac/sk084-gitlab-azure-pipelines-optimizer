package io.github.trysac.gitlab_azure_pipelines_optimizer

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

/** End-to-end tests over fixture files kept on disk (inert samples, never executed). */
class FixtureFilesTest {
    @TempDir
    lateinit var dir: Path

    private fun fixture(name: String): String =
        if (name.startsWith("gitlab")) Fixtures.glOptimal else Fixtures.azOptimal

    private fun scan(): Triple<Int, String, String> {
        val out = StringBuilder()
        val err = StringBuilder()
        val code = Cli.run(listOf("scan", dir.toString(), "--format", "json"), out, err)
        return Triple(code, out.toString(), err.toString())
    }

    private fun clear() {
        Files.list(dir).use { s -> s.forEach { Files.delete(it) } }
    }

    @Test
    fun optimalFixturesAreNegativeForEveryRule() {
        Files.writeString(dir.resolve(".gitlab-ci.yml"), fixture("gitlab-ci.yml"))
        Files.writeString(dir.resolve("azure-pipelines.yml"), fixture("azure-pipelines.yml"))
        val (code, out, _) = scan()
        assertEquals(0, code)
        for (rule in RuleIds.ALL) assertTrue(!out.contains("\"$rule\""), rule)
    }

    @Test
    fun mutatedFixturesArePositiveForEveryRule() {
        for (rule in RuleIds.ALL) {
            clear()
            Files.writeString(
                dir.resolve(".gitlab-ci.yml"),
                Fixtures.glMutants.getValue(rule)(fixture("gitlab-ci.yml")),
            )
            val gl = scan()
            assertEquals(1, gl.first, rule)
            assertTrue(gl.second.contains(rule), rule)
            clear()
            Files.writeString(
                dir.resolve("azure-pipelines.yml"),
                Fixtures.azMutants.getValue(rule)(fixture("azure-pipelines.yml")),
            )
            val az = scan()
            assertEquals(1, az.first, rule)
            assertTrue(az.second.contains(rule), rule)
        }
    }

    @Test
    fun outputIsByteIdenticalAcrossTwoRuns() {
        Files.writeString(
            dir.resolve(".gitlab-ci.yml"),
            Fixtures.glMutants.getValue(RuleIds.R01)(fixture("gitlab-ci.yml")),
        )
        Files.writeString(
            dir.resolve("azure-pipelines.yml"),
            Fixtures.azMutants.getValue(RuleIds.R03)(fixture("azure-pipelines.yml")),
        )
        val first = scan().second.toByteArray()
        val second = scan().second.toByteArray()
        assertTrue(first.contentEquals(second))
    }
}
