# Security notes

## Threat model

The library reads pipeline files from a directory given by the caller. It never executes the analysed content, never opens network connections and never reads environment variables.

### Defended

- **Execution of analysed content**: pipeline YAML is treated as text. Nothing is evaluated, run or deserialised.
- **Network access**: the code makes no network calls.
- **Oversized input**: files larger than 1 MiB (1048576 bytes) are rejected with `file_too_large`.
- **Large trees**: more than 1000 pipeline files in one scan fail with `too_many_files`; directories deeper than 20 levels are not visited.
- **Skipped trees**: `.git` and `node_modules` directories are not scanned.
- **Echoing untrusted text**: paths and messages from input are cut to 80 characters with `clip` before they appear in errors and messages.
- **Report injection**: JSON output escapes quotes, backslashes and control characters; Markdown output escapes pipes and newlines in table cells.
- **Non-determinism**: findings are sorted by file, line and rule, so output is identical across runs.

### Not defended

- **Malicious YAML structure**: the rules are line-based heuristics, not a YAML parser. Crafted files can produce false positives or false negatives, and no parser-level validation is performed.
- **Symbolic links**: a pipeline file that is a symbolic link is read through the link, and the link target is read as the file content.
- **Files in the scanned tree**: other directories are scanned as given; access control is the caller's responsibility.
- **Output trust**: the CLI writes findings as plain text or JSON; consumers that render Markdown from other sources must sanitise it themselves.
- **Supply chain of the build**: the build and test dependencies are not verified beyond what the build configuration pins.

## Reporting

To report a vulnerability, see the repository security policy in [SECURITY.md](../SECURITY.md).
