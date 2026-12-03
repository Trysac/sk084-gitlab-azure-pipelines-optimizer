package io.github.trysac.gitlab_azure_pipelines_optimizer

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Tests of the report renderers, the install and image heuristics and the error helpers. */
class ReportAndHeuristicsTest {
    private val sample = Finding("a|b.yml", 3, RuleIds.R01, "warning", "say \"hi\"\n\ttab \\ \u0001")

    @Test
    fun jsonEmpty() {
        assertEquals("{\n  \"count\": 0,\n  \"findings\": []\n}\n", Report.json(emptyList()))
    }

    @Test
    fun jsonEscapes() {
        val json = Report.json(listOf(sample))
        assertTrue(json.contains("say \\\"hi\\\"\\n\\ttab \\\\ \\u0001"))
        assertTrue(json.contains("\"line\": 3"))
    }

    @Test
    fun markdownEscapesPipes() {
        val md = Report.markdown(listOf(sample))
        assertTrue(md.contains("| a\\|b.yml | 3 | SK084-R01 | warning |"))
        assertTrue(md.startsWith("# cioptim report\n\nFindings: 1\n"))
    }

    @Test
    fun unpinnedImages() {
        for (ref in listOf("node", "node:latest", "registry:5000/node", "\"node\"")) {
            assertTrue(Heuristics.isUnpinned(ref), ref)
        }
        for (ref in listOf("node:20", "node@sha256:abc", "\$IMAGE", "", "ghcr.example.org/team/app:1.2")) {
            assertFalse(Heuristics.isUnpinned(ref), ref)
        }
    }

    @Test
    fun installCommandsAndNeighbours() {
        for (cmd in listOf(
            "npm install",
            "npm ci",
            "yarn install",
            "pip install -r r.txt",
            "- npm i",
            "dotnet restore",
        )) {
            assertTrue(Heuristics.install.containsMatchIn(cmd), cmd)
        }
        for (cmd in listOf("npm init", "npm test", "echo uninstall", "npm ci_cache")) {
            assertFalse(Heuristics.install.containsMatchIn(cmd), cmd)
        }
    }

    @Test
    fun errorsCarryStableCodes() {
        assertEquals("usage", UsageException("x").code)
        assertEquals("io_error", ScanException("io_error", "x").code)
        assertEquals(83, clip("a".repeat(200)).length)
        assertEquals("short", clip("short"))
    }
}
