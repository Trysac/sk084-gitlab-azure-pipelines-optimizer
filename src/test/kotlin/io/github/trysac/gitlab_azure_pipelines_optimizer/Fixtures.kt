package io.github.trysac.gitlab_azure_pipelines_optimizer

/** Inert sample pipelines used as test data (never executed). */
internal object Fixtures {
    const val GL_CACHE = "  cache:\n    key: npm\n    paths:\n      - .npm/\n"
    const val GL_NEEDS = "  needs:\n    - build\n"
    const val GL_ARTIFACTS = "  artifacts:\n    paths:\n      - dist/\n"
    const val GL_RULES = "  rules:\n    - changes:\n        - src/**\n"
    const val GL_WORKFLOW = "workflow:\n  auto_cancel:\n    on_new_commit: interruptible\n"
    const val GL_INTERRUPTIBLE = "  interruptible: true\n"

    const val AZ_CACHE =
        "          - task: Cache@2\n            inputs:\n              key: npm | package-lock.json\n" +
            "              path: .npm\n"
    const val AZ_DEPENDS = "    dependsOn: Build\n"
    const val AZ_PUBLISH = "          - publish: dist\n            artifact: dist\n"
    const val AZ_BATCH = "  batch: true\n"
    const val AZ_AUTOCANCEL = "  autoCancel: true\n"
    const val AZ_PATHS = "  paths:\n    include:\n      - src/*\n"

    val glOptimal: String =
        """
        stages:
          - build
          - test
        workflow:
          auto_cancel:
            on_new_commit: interruptible
        variables:
          GIT_DEPTH: "20"
        default:
          image: node:20.11-alpine
          interruptible: true
          cache:
            key: npm
            paths:
              - .npm/
        build:
          stage: build
          script:
            - npm ci
          rules:
            - changes:
                - src/**
          artifacts:
            paths:
              - dist/
        test:
          stage: test
          needs:
            - build
          script:
            - npm test
          rules:
            - changes:
                - src/**
        """.trimIndent() + "\n"

    val azOptimal: String =
        """
        trigger:
          batch: true
          branches:
            include:
              - main
          paths:
            include:
              - src/*
        pr:
          autoCancel: true
          paths:
            include:
              - src/*
        pool:
          vmImage: ubuntu-22.04
        stages:
          - stage: Build
            jobs:
              - job: build
                steps:
                  - checkout: self
                    fetchDepth: 1
                  - task: Cache@2
                    inputs:
                      key: npm | package-lock.json
                      path: .npm
                  - script: npm ci
                  - publish: dist
                    artifact: dist
          - stage: Test
            dependsOn: Build
            jobs:
              - job: test
                steps:
                  - script: npm test
        """.trimIndent() + "\n"

    fun drop(
        base: String,
        vararg parts: String,
    ): String {
        var result = base
        for (part in parts) {
            check(result.contains(part)) { "fixture part missing" }
            result = result.replace(part, "")
        }
        return result
    }

    val glMutants: Map<String, (String) -> String> =
        mapOf(
            RuleIds.R01 to { s: String -> drop(s, GL_CACHE) },
            RuleIds.R02 to { s: String -> drop(s, GL_NEEDS, GL_ARTIFACTS) },
            RuleIds.R03 to { s: String -> drop(s, GL_RULES, GL_WORKFLOW) },
            RuleIds.R04 to { s: String -> drop(s, GL_WORKFLOW, GL_INTERRUPTIBLE) },
            RuleIds.R05 to { s: String -> s.replace("GIT_DEPTH: \"20\"", "GIT_DEPTH: \"0\"") },
            RuleIds.R06 to { s: String -> s.replace("node:20.11-alpine", "node:latest") },
        )

    val azMutants: Map<String, (String) -> String> =
        mapOf(
            RuleIds.R01 to { s: String -> drop(s, AZ_CACHE) },
            RuleIds.R02 to { s: String -> drop(s, AZ_DEPENDS, AZ_PUBLISH) },
            RuleIds.R03 to { s: String -> drop(s, AZ_PATHS) },
            RuleIds.R04 to { s: String -> drop(s, AZ_BATCH, AZ_AUTOCANCEL) },
            RuleIds.R05 to { s: String -> s.replace("fetchDepth: 1", "fetchDepth: 0") },
            RuleIds.R06 to { s: String -> s.replace("ubuntu-22.04", "ubuntu-latest") },
        )
}
