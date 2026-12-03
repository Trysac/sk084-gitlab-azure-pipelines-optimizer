package io.github.trysac.gitlab_azure_pipelines_optimizer

import java.nio.file.InvalidPathException
import java.nio.file.Path

/** Command line front end of `cioptim`: `cioptim scan DIR [--format json|md]`. */
public object Cli {
    private const val USAGE = "usage: cioptim scan DIR [--format json|md]\n"
    private val formats = setOf("json", "md")

    private data class Options(
        val dir: String,
        val format: String,
    )

    /**
     * Runs the CLI with [args], writing the report to [out] and diagnostics to [err].
     *
     * @return `0` without findings, `1` with findings, `2` on a usage or scan error
     */
    public fun run(
        args: List<String>,
        out: Appendable,
        err: Appendable,
    ): Int =
        try {
            val options = parse(args)
            val findings = Scanner.scan(Path.of(options.dir))
            out.append(if (options.format == "md") Report.markdown(findings) else Report.json(findings))
            if (findings.isEmpty()) 0 else 1
        } catch (e: UsageException) {
            err.append("cioptim: ").append(e.message).append('\n')
            err.append(USAGE)
            2
        } catch (e: OptimizerException) {
            err.append("cioptim: ").append(e.message).append('\n')
            2
        } catch (e: InvalidPathException) {
            err.append("cioptim: invalid path (").append(clip(e.reason)).append(")\n")
            2
        }

    private fun usage(message: String): Nothing = throw UsageException(message)

    private fun parse(args: List<String>): Options {
        if (args.firstOrNull() != "scan") usage("expected the command scan")
        var dir: String? = null
        var format = "json"
        var i = 1
        while (i < args.size) {
            val arg = args[i]
            when {
                arg == "--format" -> {
                    format = args.getOrNull(i + 1) ?: usage("--format needs a value")
                    i += 1
                }

                arg.startsWith("--format=") -> {
                    format = arg.removePrefix("--format=")
                }

                arg.startsWith("-") -> {
                    usage("unknown option: " + clip(arg))
                }

                dir == null -> {
                    dir = arg
                }

                else -> {
                    usage("unexpected argument: " + clip(arg))
                }
            }
            i += 1
        }
        if (format !in formats) usage("format must be json or md")
        return Options(dir ?: usage("missing DIR"), format)
    }
}
