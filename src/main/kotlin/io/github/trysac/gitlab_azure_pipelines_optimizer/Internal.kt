package io.github.trysac.gitlab_azure_pipelines_optimizer

internal enum class Platform { GITLAB, AZURE }

internal class Sink(
    private val file: String,
) {
    val items: MutableList<Finding> = mutableListOf()

    fun add(
        line: Int,
        rule: String,
        message: String,
    ) {
        items.add(Finding(file, line, rule, "warning", message))
    }
}

internal object Messages {
    const val R01: String =
        "Dependencies are installed on every run without a cache; add a dependency cache (saving: high)."
    const val R02: String =
        "Work waits for the previous stage without consuming its output; " +
            "declare needs (GitLab) or dependsOn (Azure) (saving: medium)."
    const val R03: String = "No rules, paths or branch filters: the pipeline runs on every change (saving: high)."
    const val R04: String =
        "Superseded runs are not cancelled; use interruptible (GitLab) or " +
            "batch and autoCancel (Azure) (saving: medium)."
    const val R05: String =
        "Full clone; use a shallow clone via GIT_DEPTH (GitLab) or fetchDepth (Azure) (saving: low)."
    private const val R06: String =
        "Image is not pinned to a fixed version, which invalidates caches; pin a tag or digest (saving: medium)."

    fun unpinned(ref: String): String = R06 + " Image: " + clip(ref)
}
