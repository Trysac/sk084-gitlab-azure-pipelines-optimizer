package io.github.trysac.gitlab_azure_pipelines_optimizer

import kotlin.system.exitProcess

/** Entry point of the `cioptim` command. */
public fun main(args: Array<String>) {
    val out = StringBuilder()
    val err = StringBuilder()
    val code = Cli.run(args.toList(), out, err)
    System.out.print(out)
    System.err.print(err)
    exitProcess(code)
}
