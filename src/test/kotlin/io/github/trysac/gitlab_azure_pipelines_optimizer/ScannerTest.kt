package io.github.trysac.gitlab_azure_pipelines_optimizer

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

/** Unit tests of the scanner: every rule has a positive and a negative case on both platforms. */
class ScannerTest {
    @TempDir
    lateinit var dir: Path

    private fun ids(
        name: String,
        content: String,
    ): Set<String> {
        Files.writeString(dir.resolve(name), content)
        return Scanner.scan(dir).map { it.rule }.toSet()
    }

    @Test
    fun optimalPipelinesHaveNoFindings() {
        assertEquals(emptySet<String>(), ids(".gitlab-ci.yml", Fixtures.glOptimal))
        assertEquals(emptySet<String>(), ids("azure-pipelines.yml", Fixtures.azOptimal))
    }

    @Test
    fun gitlabRulesPositive() {
        for (rule in RuleIds.ALL) {
            val content = Fixtures.glMutants.getValue(rule)(Fixtures.glOptimal)
            assertEquals(setOf(rule), ids(".gitlab-ci.yml", content), rule)
        }
    }

    @Test
    fun azureRulesPositive() {
        for (rule in RuleIds.ALL) {
            val content = Fixtures.azMutants.getValue(rule)(Fixtures.azOptimal)
            assertEquals(setOf(rule), ids("azure-pipelines.yml", content), rule)
        }
    }

    @Test
    fun equivalentChangesGiveTheSameFinding() {
        for (rule in listOf(RuleIds.R01, RuleIds.R02, RuleIds.R03, RuleIds.R04, RuleIds.R05)) {
            Files.writeString(dir.resolve(".gitlab-ci.yml"), Fixtures.glMutants.getValue(rule)(Fixtures.glOptimal))
            val gitlab = Scanner.scan(dir).map { it.message }
            Files.delete(dir.resolve(".gitlab-ci.yml"))
            Files.writeString(dir.resolve("azure-pipelines.yml"), Fixtures.azMutants.getValue(rule)(Fixtures.azOptimal))
            val azure = Scanner.scan(dir).map { it.message }
            Files.delete(dir.resolve("azure-pipelines.yml"))
            assertEquals(gitlab, azure, rule)
        }
    }

    @Test
    fun artifactsWithoutNeedsAreNotFlaggedAsSerial() {
        val content = Fixtures.drop(Fixtures.glOptimal, Fixtures.GL_NEEDS)
        assertEquals(emptySet<String>(), ids(".gitlab-ci.yml", content))
    }

    @Test
    fun crlfLineEndingsAreHandled() {
        assertEquals(emptySet<String>(), ids(".gitlab-ci.yml", Fixtures.glOptimal.replace("\n", "\r\n")))
    }

    @Test
    fun reportsLineNumbersSortedAndSkipsOtherFiles() {
        Files.writeString(dir.resolve(".gitlab-ci.yml"), "build:\n  image: node:20\n  script:\n    - npm install\n")
        Files.writeString(dir.resolve("notes.yml"), "build:\n  script: npm install\n")
        Files.createDirectories(dir.resolve("node_modules"))
        Files.writeString(dir.resolve("node_modules/azure-pipelines.yml"), "steps:\n- script: npm install\n")
        val found = Scanner.scan(dir)
        assertEquals(
            listOf(1 to RuleIds.R03, 1 to RuleIds.R04, 1 to RuleIds.R05, 4 to RuleIds.R01),
            found.map {
                it.line to
                    it.rule
            },
        )
        assertEquals(setOf(".gitlab-ci.yml"), found.map { it.file }.toSet())
    }

    @Test
    fun nestedFilesUseSlashPaths() {
        Files.createDirectories(dir.resolve("svc/api"))
        Files.writeString(dir.resolve("svc/api/azure-pipelines.yaml"), "steps:\n  - script: npm install\n")
        assertEquals(setOf("svc/api/azure-pipelines.yaml"), Scanner.scan(dir).map { it.file }.toSet())
    }

    @Test
    fun emptyFileHasNoFindings() {
        assertEquals(emptySet<String>(), ids(".gitlab-ci.yml", "# only a comment\n"))
    }

    @Test
    fun imagePinningVariants() {
        val base = "stages: [test]\nvariables:\n  GIT_DEPTH: \"5\"\nrules_marker:\n  rules: []\n  interruptible: true\n"
        assertTrue(ids(".gitlab-ci.yml", base + "  image: node\n").contains(RuleIds.R06))
        assertTrue(ids(".gitlab-ci.yml", base + "  image:\n    name: registry:5000/node\n").contains(RuleIds.R06))
        assertTrue(!ids(".gitlab-ci.yml", base + "  image: node@sha256:abc\n").contains(RuleIds.R06))
        assertTrue(!ids(".gitlab-ci.yml", base + "  image: node:20\n").contains(RuleIds.R06))
    }

    @Test
    fun azureContainerImageAndTriggerNone() {
        val content =
            "trigger: none\nresources:\n  containers:\n    - container: app\n      image: node\n" +
                "pool:\n  vmImage: ubuntu-22.04\n"
        assertEquals(setOf(RuleIds.R05, RuleIds.R06), ids("azure-pipelines.yml", content))
    }

    @Test
    fun notADirectoryFails() {
        val error = assertThrows<ScanException> { Scanner.scan(dir.resolve("missing")) }
        assertEquals("not_a_directory", error.code)
    }

    @Test
    fun oversizedFileFails() {
        Files.write(dir.resolve(".gitlab-ci.yml"), ByteArray((Scanner.MAX_FILE_BYTES + 1).toInt()))
        val error = assertThrows<ScanException> { Scanner.scan(dir) }
        assertEquals("file_too_large", error.code)
    }

    @Test
    fun tooManyFilesFails() {
        for (i in 0..Scanner.MAX_FILES) {
            Files.createDirectories(dir.resolve("d$i"))
            Files.writeString(dir.resolve("d$i/azure-pipelines.yml"), "trigger: none\n")
        }
        val error = assertThrows<ScanException> { Scanner.scan(dir) }
        assertEquals("too_many_files", error.code)
    }
}
