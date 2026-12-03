# gitlab-azure-pipelines-optimizer

Teams running GitLab CI or Azure Pipelines often spend CI minutes reinstalling dependencies on every run, running independent jobs in series, and starting every pipeline on every change. `cioptim` statically reviews pipeline YAML files and reports these patterns with a qualitative saving estimate. It is a deterministic Kotlin library and CLI. It never runs a pipeline, never uses the network and never reads environment variables.

## Install

Requires JDK 21 and the Kotlin standard library. Build the classes with `java scripts/Gradle.java build`. The build produces no installable distribution, so run the entry point with a classpath:

```
alias cioptim='java -cp build/classes/kotlin/main:<kotlin-stdlib.jar> io.github.trysac.gitlab_azure_pipelines_optimizer.MainKt'
```

The lite agent skill in `skill/gitlab-azure-pipelines-optimizer/` runs its POSIX sh and awk scripts without building the CLI. It covers rules SK084-R01 and SK084-R03 only.

## Usage

```
cioptim scan DIR [--format json|md]
```

Library use from Kotlin:

```kotlin
import io.github.trysac.gitlab_azure_pipelines_optimizer.Report
import io.github.trysac.gitlab_azure_pipelines_optimizer.Scanner
import java.nio.file.Path

fun main() {
    val findings = Scanner.scan(Path.of("."))
    print(Report.markdown(findings))
}
```

The JSON report has a `count` and a `findings` array; each finding has `file`, `line`, `rule`, `severity` (always `warning`) and `message`. The Markdown report is a table with the same fields. Rules: SK084-R01 dependency install without cache; SK084-R02 independent jobs in series; SK084-R03 no rules or path filters; SK084-R04 no interruptible or auto-cancel setting; SK084-R05 full clone where a shallow one is enough; SK084-R06 image without a pinned version.

## Public API

- `Scanner.scan(dir: Path): List<Finding>` finds `.gitlab-ci.yml` and `azure-pipelines*.yml`/`.yaml` files below `dir` and returns findings sorted by file, line and rule.
- `Report.json(findings)` and `Report.markdown(findings)` render findings.
- `Cli.run(args, out, err): Int` implements the command line and returns the exit code.
- `Text.normalize(input): String` trims and lower-cases text; it throws `BlankInputException` (message `input is blank`) for blank input.
- `RuleIds` holds the rule ids `R01` to `R06` and `ALL`.
- Errors: `ScanException` with codes `not_a_directory`, `too_many_files`, `file_too_large` and `io_error`; `UsageException` with code `usage`. Both extend `OptimizerException`, which exposes `code`.
- Limits: 1 MiB per file, 1000 pipeline files per scan, directory depth 20. The `.git` and `node_modules` directories are skipped. Analysis is line-based, not a full YAML parse.

## Exit codes

| Code | Meaning |
|---|---|
| 0 | no findings |
| 1 | findings |
| 2 | usage error, invalid path or scan error |

## Security

See [docs/SECURITY.md](docs/SECURITY.md) for the threat model and limits.
