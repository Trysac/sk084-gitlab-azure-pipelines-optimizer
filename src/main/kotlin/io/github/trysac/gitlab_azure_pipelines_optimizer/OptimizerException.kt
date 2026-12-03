package io.github.trysac.gitlab_azure_pipelines_optimizer

/**
 * Base error of the library.
 *
 * @property code stable machine-readable error code
 */
public open class OptimizerException(
    public val code: String,
    message: String,
    cause: Throwable? = null,
) : IllegalArgumentException(message, cause)

/** Raised for an invalid command line (code `usage`). */
public class UsageException(
    message: String,
) : OptimizerException("usage", message)

/** Raised when the scanned tree cannot be analysed within the limits. */
public class ScanException(
    code: String,
    message: String,
    cause: Throwable? = null,
) : OptimizerException(code, message, cause)

internal const val MAX_SNIPPET = 80

/** Shortens untrusted text so that messages never carry more than a short snippet of input. */
internal fun clip(text: String): String = if (text.length <= MAX_SNIPPET) text else text.take(MAX_SNIPPET) + "..."
