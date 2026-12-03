package io.github.trysac.gitlab_azure_pipelines_optimizer

/** Line-based rules for `.gitlab-ci.yml`. */
internal object GitlabAnalyzer {
    private val reserved =
        setOf(
            "stages",
            "variables",
            "default",
            "workflow",
            "include",
            "image",
            "services",
            "cache",
            "before_script",
            "after_script",
        )
    private val defaultStages = listOf(".pre", "build", "test", "deploy", ".post")
    private val filters = listOf("rules", "only", "except", "workflow")
    private val waiting = listOf("needs", "dependencies", "environment", "trigger")
    private val depth = Regex("""^\s*GIT_DEPTH:\s*["']?(\d+)""")

    private data class Job(
        val block: Block,
        val stage: Int,
        val artifacts: Boolean,
    )

    fun analyze(
        file: String,
        doc: Doc,
    ): List<Finding> {
        if (doc.blocks.isEmpty()) return emptyList()
        val sink = Sink(file)
        installWithoutCache(sink, doc)
        serialJobs(sink, doc)
        if (filters.none { doc.hasKey(it) }) sink.add(1, RuleIds.R03, Messages.R03)
        if (!doc.hasKey("interruptible") && !doc.hasKey("auto_cancel")) sink.add(1, RuleIds.R04, Messages.R04)
        fullClone(sink, doc)
        unpinnedImages(sink, doc)
        return sink.items
    }

    private fun installWithoutCache(
        sink: Sink,
        doc: Doc,
    ) {
        val globalCache =
            doc.blocks.any {
                it.name == "cache" || (
                    it.name == "default" &&
                        doc.hasKey(
                            "cache",
                            it.range,
                        )
                )
            }
        if (globalCache) return
        for (block in doc.blocks) {
            val cached = doc.hasKey("cache", block.range)
            val at = doc.indexOfMatch(Heuristics.install, block.range)
            if (!cached && at != null) sink.add(at + 1, RuleIds.R01, Messages.R01)
        }
    }

    private fun stageList(doc: Doc): List<String> {
        val block = doc.blocks.firstOrNull { it.name == "stages" } ?: return defaultStages
        val inline = doc.lines[block.start].substringAfter(':').trim()
        val items =
            if (inline.startsWith("[")) {
                inline.trim('[', ']').split(',')
            } else {
                ((block.start + 1) until block.end)
                    .map {
                        doc.lines[it].trim()
                    }.filter { it.startsWith("-") }
                    .map { it.removePrefix("-") }
            }
        return items.map { it.trim().trim('"', '\'') }.filter { it.isNotEmpty() }
    }

    private fun serialJobs(
        sink: Sink,
        doc: Doc,
    ) {
        val stages = stageList(doc)
        val jobs =
            doc.blocks.filter { it.name !in reserved && !it.name.startsWith(".") }.map {
                Job(it, stages.indexOf(doc.valueOf("stage", it.range) ?: "test"), doc.hasKey("artifacts", it.range))
            }
        for (job in jobs) {
            val earlier = jobs.filter { it.stage in 0 until job.stage }
            val waits = waiting.any { doc.hasKey(it, job.block.range) }
            if (earlier.isNotEmpty() && earlier.none { it.artifacts } && !waits) {
                sink.add(job.block.start + 1, RuleIds.R02, Messages.R02)
            }
        }
    }

    private fun fullClone(
        sink: Sink,
        doc: Doc,
    ) {
        val at = doc.indexOfMatch(depth)
        val zero =
            at != null && depth
                .find(doc.lines[at])
                ?.groupValues
                ?.get(1)
                ?.toIntOrNull() == 0
        when {
            at == null -> sink.add(1, RuleIds.R05, Messages.R05)
            zero -> sink.add(at + 1, RuleIds.R05, Messages.R05)
        }
    }

    private fun unpinnedImages(
        sink: Sink,
        doc: Doc,
    ) {
        Heuristics.imageRefs(doc).filter { Heuristics.isUnpinned(it.second) }.forEach {
            sink.add(it.first + 1, RuleIds.R06, Messages.unpinned(it.second))
        }
    }
}
