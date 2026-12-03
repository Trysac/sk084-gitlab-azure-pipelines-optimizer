package io.github.trysac.gitlab_azure_pipelines_optimizer

/** A top-level YAML key with the half-open line range it owns. */
internal data class Block(
    val name: String,
    val start: Int,
    val end: Int,
) {
    val range: IntRange
        get() = start until end
}

private val topKey = Regex("""^([A-Za-z_.][^:\s]*):""")
private val commentTail = Regex("""\s+#.*$""")

private fun cleanLine(line: String): String =
    if (line.trimStart().startsWith("#")) "" else line.replace(commentTail, "").trimEnd()

/** Comment-free view of a YAML file with small line-based query helpers (no YAML parser). */
internal class Doc(
    raw: List<String>,
) {
    val lines: List<String> = raw.map(::cleanLine)
    val all: IntRange = lines.indices
    val blocks: List<Block> = findBlocks()

    private fun findBlocks(): List<Block> {
        val starts = all.filter { topKey.containsMatchIn(lines[it]) }
        return starts.mapIndexed { index, start ->
            val name =
                topKey
                    .find(lines[start])
                    ?.groupValues
                    ?.get(1)
                    .orEmpty()
            Block(name, start, starts.getOrElse(index + 1) { lines.size })
        }
    }

    fun hasKey(
        key: String,
        range: IntRange = all,
    ): Boolean {
        val re = Regex("""^\s*(?:-\s+)?""" + Regex.escape(key) + ":")
        return range.any { re.containsMatchIn(lines[it]) }
    }

    fun valueOf(
        key: String,
        range: IntRange,
    ): String? {
        val re = Regex("""^\s*(?:-\s+)?""" + Regex.escape(key) + """:\s*(\S.*)$""")
        val raw = range.firstNotNullOfOrNull { re.find(lines[it]) }?.groupValues?.get(1)
        return raw?.trim()?.trim('"', '\'')
    }

    fun indexOfMatch(
        regex: Regex,
        range: IntRange = all,
    ): Int? = range.firstOrNull { regex.containsMatchIn(lines[it]) }
}
