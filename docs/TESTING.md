# Testing

## Running

```sh
java scripts/Gradle.java test   # JUnit 5 and jqwik tests
java scripts/Check.java         # the gates defined in scripts/Check.java
```

## Test files

All tests live in `src/test/kotlin/io/github/trysac/gitlab_azure_pipelines_optimizer/`.

- `Fixtures.kt`: inert sample pipelines written as Kotlin strings (`glOptimal`, `azOptimal`) and one mutation per rule for each platform (`glMutants`, `azMutants`). Samples are data only and are never executed.
- `ScannerTest.kt`: unit tests of `Scanner`. Each rule has a positive and a negative case on both platforms, GitLab and Azure findings are equivalent, CRLF line endings, sorting, skipped directories, nested paths, empty files, image pinning variants, and the size, file-count and not-a-directory errors.
- `CliTest.kt`: end-to-end tests of `Cli.run` covering JSON and Markdown output, exit codes 0, 1 and 2, usage errors, missing directories, invalid paths and deterministic output.
- `FixtureFilesTest.kt`: end-to-end tests over the optimal and mutated fixtures, including byte-identical output across two runs.
- `ReportAndHeuristicsTest.kt`: JSON escaping, Markdown pipe escaping, unpinned image detection, install command detection and error codes.
- `TextTest.kt` and `TextPropertiesTest.kt`: examples and jqwik properties (idempotence, no surrounding whitespace) for `Text.normalize`.
- `DocsLayoutTest.kt`: checks the README headings and line count, the presence of `docs/usage.md` and `docs/rules.md`, and the skill frontmatter. It asserts that the skill does not mention the private pack.

## Policy

- Tests exercise the public API and assert returned values, thrown exceptions and their messages.
- Tests are deterministic: they use temporary directories and make no network calls.
- Fixtures are kept inline in `Fixtures.kt`; no fixture files are stored under `src/test/resources`.
