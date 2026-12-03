package io.github.trysac.gitlab_azure_pipelines_optimizer

import java.io.IOException
import java.io.UncheckedIOException
import java.nio.file.Files
import java.nio.file.Path

/** Finds pipeline files below a directory and analyses them offline, without running anything. */
public object Scanner {
    /** Largest accepted pipeline file in bytes. */
    public const val MAX_FILE_BYTES: Long = 1_048_576L

    /** Largest accepted number of pipeline files in one scan. */
    public const val MAX_FILES: Int = 1000

    /** Deepest directory level that is visited. */
    public const val MAX_DEPTH: Int = 20

    private val skipped = setOf(".git", "node_modules")

    private data class Candidate(
        val relative: String,
        val path: Path,
        val platform: Platform,
    )

    /**
     * Scans [dir] for `.gitlab-ci.yml` and `azure-pipelines.yml` files.
     *
     * @return findings sorted by file, line and rule
     * @throws ScanException when [dir] is not a directory or a limit is exceeded
     */
    public fun scan(dir: Path): List<Finding> {
        if (!Files.isDirectory(dir)) {
            throw ScanException("not_a_directory", "not a directory: " + clip(dir.toString()))
        }
        val found = candidates(dir)
        if (found.size > MAX_FILES) {
            throw ScanException("too_many_files", "more than $MAX_FILES pipeline files")
        }
        return found
            .flatMap { analyze(it) }
            .sortedWith(compareBy<Finding>({ it.file }, { it.line }, { it.rule }))
    }

    private fun candidates(dir: Path): List<Candidate> =
        try {
            Files.walk(dir, MAX_DEPTH).use { stream ->
                stream
                    .filter { Files.isRegularFile(it) }
                    .toList()
                    .mapNotNull { toCandidate(dir, it) }
                    .sortedBy { it.relative }
            }
        } catch (e: IOException) {
            throw ScanException("io_error", "cannot list directory", e)
        } catch (e: UncheckedIOException) {
            throw ScanException("io_error", "cannot list directory", e)
        }

    private fun toCandidate(
        dir: Path,
        path: Path,
    ): Candidate? {
        val parts = dir.relativize(path).map { it.toString() }
        val platform = platformOf(parts.last())
        return if (platform == null ||
            parts.any { it in skipped }
        ) {
            null
        } else {
            Candidate(parts.joinToString("/"), path, platform)
        }
    }

    private fun platformOf(name: String): Platform? =
        when {
            name.endsWith(".gitlab-ci.yml") -> Platform.GITLAB
            name.startsWith("azure-pipelines") && (name.endsWith(".yml") || name.endsWith(".yaml")) -> Platform.AZURE
            else -> null
        }

    private fun analyze(candidate: Candidate): List<Finding> {
        val doc = Doc(read(candidate).lines())
        return when (candidate.platform) {
            Platform.GITLAB -> GitlabAnalyzer.analyze(candidate.relative, doc)
            Platform.AZURE -> AzureAnalyzer.analyze(candidate.relative, doc)
        }
    }

    private fun read(candidate: Candidate): String {
        try {
            if (Files.size(candidate.path) > MAX_FILE_BYTES) {
                throw ScanException("file_too_large", "file exceeds $MAX_FILE_BYTES bytes: " + clip(candidate.relative))
            }
            return String(Files.readAllBytes(candidate.path), Charsets.UTF_8)
        } catch (e: IOException) {
            throw ScanException("io_error", "cannot read " + clip(candidate.relative), e)
        }
    }
}
