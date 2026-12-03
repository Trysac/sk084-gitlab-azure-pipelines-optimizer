# Line-based heuristic analysis of pipeline YAML without a parser

Status: accepted (generated, pending human review)

## Context

The CLI must analyse GitLab CI and Azure Pipelines files offline and deterministically, and no runtime dependencies are allowed, so there is no YAML library.

## Decision

Use a small comment-stripping Doc view with top-level block detection and key and regex queries. Each rule is a named heuristic per platform. Both platforms share messages so equivalent changes yield the same finding. Limits (1 MiB per file, 1000 files, depth 20) raise typed ScanException errors under a common OptimizerException base with a stable code.

## Consequences

The tool is dependency-free, fast and byte-stable. It cannot resolve include, extends or anchors, so rules are documented as heuristics with caveats. A full parser could replace Doc later without changing the public API.
