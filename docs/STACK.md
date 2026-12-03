# Stack

## Used

| Tool | Why |
|---|---|
| Kotlin 2 (JVM 21) | Language of the library and CLI; JVM bytecode 21. |
| Gradle (Kotlin DSL) | Build, pinned in `build.gradle.kts`. The build is driven by `scripts/Gradle.java`. |
| Kotlin standard library | The only runtime dependency. Files are read with `java.nio.file`. |
| JUnit 5 and jqwik | Example-based tests and property tests (`TextPropertiesTest`). |
| ktlint (Spotless) and detekt | Formatting and static analysis gates. |
| Semgrep and gitleaks | Rule scanning and secret scanning run by the factory gates. |

## Discarded

| Tool | Why not |
|---|---|
| Maven | Gradle is the build the Kotlin tooling is made for. |
| Kotest | JUnit 5 and jqwik cover examples and properties. |
| Dokka | KDoc on public declarations is the documentation for this small library. |
| Shell scripts for gates | Not portable to Windows; the gates are a Java program. |

The runtime uses no YAML parser: the rules are line-based heuristics, so no YAML library is part of the stack.
