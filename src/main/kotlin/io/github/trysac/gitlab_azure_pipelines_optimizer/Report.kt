package io.github.trysac.gitlab_azure_pipelines_optimizer

/** Renders findings as JSON or Markdown with a stable layout. */
public object Report {
    /** Renders [findings] as a JSON document ending with a newline. */
    public fun json(findings: List<Finding>): String {
        val sb = StringBuilder()
        sb.append("{\n  \"count\": ").append(findings.size).append(",\n  \"findings\": [")
        findings.forEachIndexed { index, f ->
            sb.append(if (index == 0) "\n" else ",\n")
            sb.append("    {\"file\": ").append(quote(f.file))
            sb.append(", \"line\": ").append(f.line)
            sb.append(", \"rule\": ").append(quote(f.rule))
            sb.append(", \"severity\": ").append(quote(f.severity))
            sb.append(", \"message\": ").append(quote(f.message)).append('}')
        }
        if (findings.isNotEmpty()) sb.append("\n  ")
        return sb.append("]\n}\n").toString()
    }

    /** Renders [findings] as a Markdown report ending with a newline. */
    public fun markdown(findings: List<Finding>): String {
        val sb = StringBuilder("# cioptim report\n\n")
        if (findings.isEmpty()) return sb.append("No findings.\n").toString()
        sb.append("Findings: ").append(findings.size).append("\n\n")
        sb.append("| File | Line | Rule | Severity | Message |\n|---|---|---|---|---|\n")
        for (f in findings) {
            sb
                .append("| ")
                .append(cell(f.file))
                .append(" | ")
                .append(f.line)
                .append(" | ")
                .append(f.rule)
            sb
                .append(" | ")
                .append(f.severity)
                .append(" | ")
                .append(cell(f.message))
                .append(" |\n")
        }
        return sb.toString()
    }

    private fun cell(text: String): String = text.replace("|", "\\|").replace("\n", " ")

    private fun quote(text: String): String {
        val sb = StringBuilder("\"")
        for (ch in text) {
            when {
                ch == '"' -> sb.append("\\\"")
                ch == '\\' -> sb.append("\\\\")
                ch == '\n' -> sb.append("\\n")
                ch == '\r' -> sb.append("\\r")
                ch == '\t' -> sb.append("\\t")
                ch.isISOControl() -> sb.append("\\u%04x".format(ch.code))
                else -> sb.append(ch)
            }
        }
        return sb.append('"').toString()
    }
}
