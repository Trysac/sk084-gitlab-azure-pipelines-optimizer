# Project record

## Objective

Help teams reduce GitLab CI and Azure Pipelines minutes and waiting time by statically detecting six optimisation patterns in pipeline YAML: uncached dependency installs, serial independent jobs, missing rules or path filters, missing interruptible or auto-cancel settings, full clones, and unpinned images.

## Scope

- In scope: the `cioptim scan DIR [--format json|md]` command, the `Scanner`, `Report`, `Text` and `RuleIds` API, and the lite skill in `skill/`.
- Out of scope: GitHub Actions, measuring real pipeline run times, migrating pipelines between platforms, and running or contacting any CI service.

## Timeline

| Date | Event |
|---|---|
| 2026 | Repository created from the factory utility template. |

## Effort metrics

Measured values only; a value that has not been measured stays "pending measurement".

| Metric | Value |
|---|---|
| Tokens (input / output) | 806098 / 101724 |
| Hours (human) | pending measurement |
| Cost (USD) | 1.1223 |

## Factory run sk084 (measured from API usage)

| Date (UTC) | Phase | Model | Batch | Input | Output | Cache write | Cache read | Cost (USD) |
|---|---|---|---|---|---|---|---|---|
| 2026-12-03 | generation | claude-sonnet-5-5 | yes | 4515 | 74799 | 7259 | 0 | 0.3930 |
| 2026-12-03 | fix-1 | claude-sonnet-5-5 | no | 22 | 3927 | 15631 | 221939 | 0.1456 |
| 2026-12-03 | fix-2 | claude-sonnet-5-5 | no | 12 | 1605 | 9651 | 101625 | 0.0938 |
| 2026-12-03 | audit | claude-sonnet-5-5 | no | 12 | 6401 | 28833 | 122521 | 0.1484 |
| 2026-12-03 | fix-3 | claude-sonnet-5-5 | no | 18 | 5954 | 24339 | 221269 | 0.2496 |
| 2026-12-03 | fix-4 | claude-sonnet-5-5 | no | 12 | 1179 | 9470 | 101703 | 0.0848 |
| 2026-12-03 | docs | claude-haiku-5-5 | no | 32450 | 7859 | 0 | 0 | 0.0072 |

Total: $1.1223. Prices: Anthropic list prices. Providers serve the current version of each model id, so the date tells which version answered; versions, launch stages and price sources per line are in the factory's model register (docs/MODELS.md).
