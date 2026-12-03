# Rules

The analysis is line based and heuristic: it does not parse YAML fully, ignores `include:` and `extends:`, and never executes anything.

## SK084-R01

**What:** dependencies (npm, yarn, pnpm, pip, bundle, composer, poetry, dotnet restore) are installed without a cache. **Why:** every run downloads them again. **Fix:** GitLab `cache:` (job or `default`), Azure `Cache@2`. **Caveat:** GitLab checks per top-level block; a cache set only through `extends` is not seen.

## SK084-R02

**What:** work in a later stage that waits for the previous stage although it declares no `needs`/`dependencies` (GitLab) or `dependsOn` (Azure). **Why:** independent work runs in series. **Fix:** add `needs: []` or `dependsOn: []`. **Caveat:** skipped when an earlier job or stage publishes artifacts, and for deploy-like jobs (`environment`, `trigger`, `deployment`).

## SK084-R03

**What:** no `rules`, `only`, `except` or `workflow` (GitLab) or no `paths:` filter (Azure, unless `trigger: none`). **Why:** the pipeline runs on every change. **Fix:** `rules: - changes:` or trigger `paths`. **Caveat:** file level; one finding on line 1.

## SK084-R04

**What:** no `interruptible` or `auto_cancel` (GitLab), no `batch` or `autoCancel` (Azure). **Why:** superseded runs keep consuming minutes. **Fix:** `interruptible: true`, `autoCancel: true`. **Caveat:** deploy jobs should usually not be interruptible.

## SK084-R05

**What:** full clone: `GIT_DEPTH` missing or `0`, `fetchDepth: 0` or missing. **Why:** the whole history is fetched. **Fix:** `GIT_DEPTH: "20"`, `fetchDepth: 1`. **Caveat:** keep full history when a job needs tags or `git log`.

## SK084-R06

**What:** an image without a tag, with `latest`, or an Azure `vmImage` ending in `-latest`. **Why:** the image changes underneath and invalidates caches. **Fix:** pin a version tag or digest. **Caveat:** images using variables are not judged.
