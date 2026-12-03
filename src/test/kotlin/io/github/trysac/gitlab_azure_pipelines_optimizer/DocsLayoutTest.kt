package io.github.trysac.gitlab_azure_pipelines_optimizer

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

/** Checks the public documentation layout named by the acceptance criteria. */
class DocsLayoutTest {
    private val readme = File("README.md").readText()

    @Test
    fun readmeHasRequiredSections() {
        for (heading in listOf("## Install", "## Usage", "## Exit codes")) {
            assertTrue(readme.lines().contains(heading), "README.md lacks $heading")
        }
        assertTrue(readme.trimEnd('\n').lines().size <= 70, "README.md is too long")
    }

    @Test
    fun docsFilesExist() {
        for (path in listOf("docs/usage.md", "docs/rules.md")) {
            assertTrue(File(path).isFile, "$path missing")
        }
    }

    @Test
    fun publicSkillDoesNotReferencePrivatePack() {
        val skill = File("skill/gitlab-azure-pipelines-optimizer/SKILL.md").readText()
        for (private in listOf("pro/gitlab-azure-pipelines-optimizer/", "templates/report.md", "pro/listing.md")) {
            assertTrue(!skill.contains(private), "public SKILL.md must not mention $private")
        }
    }

    @Test
    fun liteSkillUsesDescriptionWithUseWhen() {
        val skill = File("skill/gitlab-azure-pipelines-optimizer/SKILL.md").readText()
        val description =
            "Optimize GitLab CI and Azure Pipelines YAML: add caching, parallel jobs, rules/path filters, " +
                "interruptible runs and shallow clones. Static review of pipeline files, offline. " +
                "Use when a GitLab CI or Azure Pipelines run is slow or uses too many CI minutes."
        assertTrue(skill.contains("name: gitlab-azure-pipelines-optimizer\n"), "name missing")
        assertTrue(skill.contains("description: \"$description\"\n"), "description not verbatim")
    }
}
