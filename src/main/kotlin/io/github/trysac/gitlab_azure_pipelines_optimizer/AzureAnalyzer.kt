package io.github.trysac.gitlab_azure_pipelines_optimizer

/** Line-based rules for `azure-pipelines.yml`. */
internal object AzureAnalyzer {
    private val cacheTask = Regex("""\bCache@\d""")
    private val stageStart = Regex("""^\s*-\s+stage:""")
    private val publish = Regex("""\bpublish:|PublishBuildArtifacts|PublishPipelineArtifact""")
    private val triggerNone = Regex("""^trigger:\s*["']?none""")
    private val checkoutNone = Regex("""^\s*-\s+checkout:\s*["']?none""")
    private val fetchDepth = Regex("""^\s*(?:-\s+)?fetchDepth:\s*["']?(\d+)""")
    private val vmImage = Regex("""^\s*vmImage:\s*["']?([^"'\s]+)""")

    fun analyze(
        file: String,
        doc: Doc,
    ): List<Finding> {
        if (doc.blocks.isEmpty()) return emptyList()
        val sink = Sink(file)
        val ci = doc.indexOfMatch(triggerNone) == null
        installWithoutCache(sink, doc)
        implicitStageChain(sink, doc)
        if (ci && !doc.hasKey("paths")) sink.add(1, RuleIds.R03, Messages.R03)
        if (ci && !doc.hasKey("autoCancel") && !doc.hasKey("batch")) sink.add(1, RuleIds.R04, Messages.R04)
        fullClone(sink, doc)
        unpinned(sink, doc)
        return sink.items
    }

    private fun installWithoutCache(
        sink: Sink,
        doc: Doc,
    ) {
        if (doc.lines.any { cacheTask.containsMatchIn(it) }) return
        doc.all.filter { Heuristics.install.containsMatchIn(doc.lines[it]) }.forEach {
            sink.add(it + 1, RuleIds.R01, Messages.R01)
        }
    }

    private fun implicitStageChain(
        sink: Sink,
        doc: Doc,
    ) {
        val starts = doc.all.filter { stageStart.containsMatchIn(doc.lines[it]) }
        starts.forEachIndexed { index, start ->
            if (index > 0) {
                val range = start until starts.getOrElse(index + 1) { doc.lines.size }
                val declared = doc.hasKey("dependsOn", range) || doc.hasKey("deployment", range)
                val produces = (starts[0] until start).any { publish.containsMatchIn(doc.lines[it]) }
                if (!declared && !produces) sink.add(start + 1, RuleIds.R02, Messages.R02)
            }
        }
    }

    private fun fullClone(
        sink: Sink,
        doc: Doc,
    ) {
        val depths = doc.all.filter { fetchDepth.containsMatchIn(doc.lines[it]) }
        if (depths.isEmpty()) {
            if (doc.indexOfMatch(checkoutNone) == null) sink.add(1, RuleIds.R05, Messages.R05)
        } else {
            depths
                .filter {
                    fetchDepth
                        .find(doc.lines[it])
                        ?.groupValues
                        ?.get(1)
                        ?.toIntOrNull() == 0
                }.forEach { sink.add(it + 1, RuleIds.R05, Messages.R05) }
        }
    }

    private fun unpinned(
        sink: Sink,
        doc: Doc,
    ) {
        val images = Heuristics.imageRefs(doc).filter { Heuristics.isUnpinned(it.second) }
        val latest =
            doc.all.mapNotNull { i ->
                vmImage
                    .find(doc.lines[i])
                    ?.groupValues
                    ?.get(1)
                    ?.takeIf { it.endsWith("-latest") }
                    ?.let { i to it }
            }
        (images + latest).sortedBy { it.first }.forEach {
            sink.add(it.first + 1, RuleIds.R06, Messages.unpinned(it.second))
        }
    }
}
