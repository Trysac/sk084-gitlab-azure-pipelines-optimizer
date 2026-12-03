# Architecture

## Purpose

`io.github.trysac:gitlab-azure-pipelines-optimizer` is a small Kotlin library, with the standard library as its only runtime dependency. It statically reviews GitLab CI (`.gitlab-ci.yml`) and Azure Pipelines (`azure-pipelines*.yml`) files and reports optimisation findings for caching, job ordering, rules, interruptible runs, clone depth and image pinning. It never executes pipelines and never uses the network.

## Shape

```text
caller code --> package io.github.trysac.gitlab_azure_pipelines_optimizer (src/main/kotlin)
                    |
                    +-- Scanner: walks the directory, reads files, dispatches to analysers
                    +-- GitlabAnalyzer, AzureAnalyzer: line-based rules over a Doc
                    +-- Doc, Heuristics: comment stripping, top-level key blocks, install and image detection
                    +-- Report: JSON and Markdown renderers
                    +-- Cli, Main: command line front end (the only code that prints or exits)
```

- **Public API**: `Scanner`, `Report`, `Cli`, `Text`, `Finding`, `RuleIds`, `BlankInputException`, `OptimizerException`, `UsageException`, `ScanException`. Everything else is `internal` or `private`.
- **Errors**: invalid input throws a documented subclass of `IllegalArgumentException` (`BlankInputException`, `ScanException`, `UsageException`). `Cli.run` converts them to exit code 2 and text on the error appendable.
- **Side effects**: `Scanner` reads regular files below the given directory. `Cli` writes to the `Appendable` arguments. Only `Main` writes to standard output and standard error and calls `exitProcess`.
- **Analysis**: `Doc` removes comment lines and trailing comments, then splits the file into top-level key blocks. Rules are heuristics over these lines; there is no YAML parser.

## Quality contract

The gates are defined in `scripts/Check.java`, and the test layout is described in [TESTING.md](TESTING.md).
