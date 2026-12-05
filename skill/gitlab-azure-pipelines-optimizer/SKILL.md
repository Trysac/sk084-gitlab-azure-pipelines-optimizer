---
name: gitlab-azure-pipelines-optimizer
description: "Optimize GitLab CI and Azure Pipelines YAML: add caching, parallel jobs, rules/path filters, interruptible runs and shallow clones. Static review of pipeline files, offline. Use when a GitLab CI or Azure Pipelines run is slow or uses too many CI minutes."
metadata:
  version: "1.0.0"
---

# GitLab CI and Azure Pipelines optimizer (lite)

## When to use

- `.gitlab-ci.yml` or `azure-pipelines.yml` is present and runs are slow.
- The user says "speed up my pipeline" or "CI minutes too high".
- A pipeline reinstalls dependencies on every run.

## When NOT to use

- GitHub Actions workflows: this optimizer reads GitLab CI and Azure Pipelines YAML; for workflow security use agent-ci-hardening.
- Security of the pipeline (tokens, untrusted input): use agent-ci-hardening.
- Flaky tests that cause reruns: use flaky-test-triage.
- Measured timing data: the review is static and offline; confirm gains with real run times.
- Delivery metrics across the team: use dora-delivery-metrics-review.

## Agent flow

1. Locate the pipeline files.
2. Run the lite scripts on them (below). If the `cioptim` CLI is installed, `cioptim scan .` covers all six rules.
3. Review each finding with a qualitative saving.
4. Apply a cache and path filters.
5. Keep the deployment semantics unchanged.
6. Write a Markdown report with before and after.

## Scripts

```
sh scripts/scan.sh .gitlab-ci.yml azure-pipelines.yml
```

Prints `file:line: RULE message`. Covers SK084-R01 (install without cache) and SK084-R03 (no rules or path filters). Exit 0 no findings, 1 findings, 2 usage error.

See `references/checklist.md` for the manual checklist of all six rules. Defensive use on your own pipelines only.
