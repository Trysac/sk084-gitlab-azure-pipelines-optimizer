package io.github.trysac.gitlab_azure_pipelines_optimizer

/** Heuristics shared by both platforms. */
internal object Heuristics {
    private val commands =
        listOf(
            """npm\s+(?:install|ci|i)""",
            """yarn\s+install""",
            """pnpm\s+(?:install|i)""",
            """pip3?\s+install""",
            """bundle\s+install""",
            """composer\s+install""",
            """poetry\s+install""",
            """dotnet\s+restore""",
        )

    val install: Regex = Regex("""\b(?:""" + commands.joinToString("|") + """)(?:\s|$)""")

    private val imageKey = Regex("""^\s*(?:-\s+)?image:\s*(.*)$""")
    private val nameKey = Regex("""^\s+name:\s*(\S.*)$""")

    /** True when an image reference has no tag, uses `latest`, and has no digest or variable. */
    fun isUnpinned(image: String): Boolean {
        val ref = image.trim().trim('"', '\'')
        val last = ref.substringAfterLast('/')
        val pinned =
            ref.isEmpty() ||
                ref.contains('$') ||
                ref.contains("@sha256:") ||
                (last.contains(':') && !last.endsWith(":latest"))
        return !pinned
    }

    /** Line index and reference of every `image:` entry, including the nested `name:` form. */
    fun imageRefs(doc: Doc): List<Pair<Int, String>> =
        doc.all.mapNotNull { i ->
            val value =
                imageKey
                    .find(doc.lines[i])
                    ?.groupValues
                    ?.get(1)
                    ?.trim()
            when {
                value == null -> {
                    null
                }

                value.isNotEmpty() -> {
                    i to value
                }

                else -> {
                    doc.lines
                        .getOrNull(i + 1)
                        ?.let { nameKey.find(it) }
                        ?.groupValues
                        ?.get(1)
                        ?.let { (i + 1) to it }
                }
            }
        }
}
