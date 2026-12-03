package io.github.trysac.gitlab_azure_pipelines_optimizer

/**
 * One optimisation finding.
 *
 * @property file path of the pipeline file relative to the scanned directory, with `/` separators
 * @property line 1-based line number
 * @property rule rule id, for example `SK084-R01`
 * @property severity severity label
 * @property message human-readable explanation with a qualitative saving
 */
public data class Finding(
    val file: String,
    val line: Int,
    val rule: String,
    val severity: String,
    val message: String,
)

/** Identifiers of the rules implemented by the scanner. */
public object RuleIds {
    /** Dependencies installed without a cache. */
    public const val R01: String = "SK084-R01"

    /** Independent work run in series. */
    public const val R02: String = "SK084-R02"

    /** Pipeline without rules or path filters. */
    public const val R03: String = "SK084-R03"

    /** No interruptible or auto-cancel setting. */
    public const val R04: String = "SK084-R04"

    /** Full clone where a shallow one is enough. */
    public const val R05: String = "SK084-R05"

    /** Image without a pinned version. */
    public const val R06: String = "SK084-R06"

    /** Every rule id in order. */
    public val ALL: List<String> = listOf(R01, R02, R03, R04, R05, R06)
}
