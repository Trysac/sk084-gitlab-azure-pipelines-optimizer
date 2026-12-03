# Usage

```
cioptim scan DIR [--format json|md]
```

- `DIR`: directory searched recursively for `.gitlab-ci.yml` (and `*.gitlab-ci.yml`) and `azure-pipelines*.yml` or `.yaml` files. `.git` and `node_modules` are skipped.
- `--format json` (default) or `--format md`; `--format=md` is also accepted.
- Output goes to standard output, sorted by file, line and rule, so two runs on the same input are byte-identical.
- Diagnostics go to standard error.

## Limits

Files larger than 1048576 bytes, more than 1000 pipeline files or directories deeper than 20 levels are rejected with a typed `ScanException` (codes `file_too_large`, `too_many_files`, `io_error`, `not_a_directory`).

## Exit codes

- `0` no findings
- `1` findings
- `2` usage error or unreadable input

## Library

`Scanner.scan(Path)` returns `List<Finding>`; `Report.json` and `Report.markdown` render them; `Cli.run(args, out, err)` returns the exit code.
