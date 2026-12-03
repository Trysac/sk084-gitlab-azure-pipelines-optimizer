package io.github.trysac.gitlab_azure_pipelines_optimizer

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

/**
 * End-to-end tests of the `cioptim` CLI: `--format json` and `--format md`, exit codes `0`, `1` and `2`,
 * and byte-identical output across `2` runs.
 */
class CliTest {
    @TempDir
    lateinit var dir: Path

    private fun run(args: List<String>): Triple<Int, String, String> {
        val out = StringBuilder()
        val err = StringBuilder()
        val code = Cli.run(args, out, err)
        return Triple(code, out.toString(), err.toString())
    }

    private fun scan(vararg extra: String): Triple<Int, String, String> =
        run(listOf("scan", dir.toString()) + extra.toList())

    @Test
    fun optimalPipelineExitsZero() {
        Files.writeString(dir.resolve(".gitlab-ci.yml"), Fixtures.glOptimal)
        val (code, out, err) = scan("--format", "json")
        assertEquals(0, code)
        assertTrue(out.startsWith("{\n  \"count\": 0,"))
        assertEquals("", err)
        assertEquals("# cioptim report\n\nNo findings.\n", scan("--format", "md").second)
    }

    @Test
    fun everyRuleExitsOneOnBothPlatforms() {
        for (rule in RuleIds.ALL) {
            Files.writeString(dir.resolve(".gitlab-ci.yml"), Fixtures.glMutants.getValue(rule)(Fixtures.glOptimal))
            val (code, out, _) = scan("--format", "json")
            assertEquals(1, code, rule)
            assertTrue(out.contains(rule))
            Files.delete(dir.resolve(".gitlab-ci.yml"))
            Files.writeString(dir.resolve("azure-pipelines.yml"), Fixtures.azMutants.getValue(rule)(Fixtures.azOptimal))
            assertEquals(1, scan("--format=md").first, rule)
            Files.delete(dir.resolve("azure-pipelines.yml"))
        }
    }

    @Test
    fun markdownTableAndDeterminism() {
        Files.writeString(dir.resolve(".gitlab-ci.yml"), "build:\n  image: node:20\n  script:\n    - npm install\n")
        val first = scan("--format", "md")
        val second = scan("--format", "md")
        assertEquals(1, first.first)
        assertEquals(first, second)
        assertTrue(first.second.contains("| .gitlab-ci.yml | 4 | SK084-R01 | warning |"))
        assertEquals(scan().second, scan("--format", "json").second)
    }

    @Test
    fun usageErrorsExitTwo() {
        val bad =
            listOf(
                emptyList(),
                listOf("check", "."),
                listOf("scan"),
                listOf("scan", ".", "--format", "xml"),
                listOf("scan", ".", "--bogus"),
                listOf("scan", ".", "extra"),
                listOf("scan", ".", "--format"),
            )
        for (args in bad) {
            val (code, out, err) = run(args)
            assertEquals(2, code, args.toString())
            assertEquals("", out)
            assertTrue(err.startsWith("cioptim: "))
            assertTrue(err.contains("usage: cioptim scan DIR"))
        }
    }

    @Test
    fun missingDirectoryExitsTwo() {
        val (code, _, err) = run(listOf("scan", dir.resolve("nope").toString()))
        assertEquals(2, code)
        assertTrue(err.contains("not a directory"))
    }

    @Test
    fun invalidPathExitsTwo() {
        val (code, _, err) = run(listOf("scan", "a\u0000b"))
        assertEquals(2, code)
        assertTrue(err.contains("invalid path"))
    }
}
