---
name: gitlab-azure-pipelines-optimizer
description: "Optimize GitLab CI and Azure Pipelines YAML: add caching, parallel jobs, rules/path filters, interruptible runs and shallow clones. Static review of pipeline files, offline. Use when a GitLab CI or Azure Pipelines run is slow or uses too many CI minutes."
---

# GitLab CI and Azure Pipelines optimizer (lite)

## When to use

- `.gitlab-ci.yml` or `azure-pipelines.yml` is present and runs are slow.
- The user says "speed up my pipeline" or "CI minutes too high".
- A pipeline reinstalls dependencies on every run.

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
