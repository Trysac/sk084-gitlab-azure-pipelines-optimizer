# Checklist

- R01: every dependency install has a cache (GitLab `cache:`, Azure `Cache@2`).
- R02: independent jobs or stages do not wait for each other (`needs`, `dependsOn`).
- R03: the pipeline has `rules:changes` or trigger `paths`.
- R04: jobs are `interruptible: true`; Azure uses `autoCancel` and `batch`.
- R05: shallow clone (`GIT_DEPTH`, `fetchDepth: 1`).
- R06: images use a fixed tag or digest, never `latest`.

Keep deploy ordering and approvals as they are.
