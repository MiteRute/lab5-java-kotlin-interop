package ua.kpi.comsys.polyglot.kotlin

import java.io.IOException
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.future.future
import ua.kpi.comsys.polyglot.java.JavaServerLogRepository
import ua.kpi.comsys.polyglot.java.LogAnalysisReport
import ua.kpi.comsys.polyglot.java.LogChunkRequest

class ServerTelemetryProcessor(
    private val repository: JavaServerLogRepository
) {
    private val loomDispatcher = Executors.newVirtualThreadPerTaskExecutor().asCoroutineDispatcher()

    suspend fun analyzeServerLogs(request: LogChunkRequest): LogAnalysisReport = coroutineScope {
        val startTime = System.currentTimeMillis()

        val results = (request.startChunk()..request.endChunk()).map { index ->
            async(loomDispatcher) {
                val chunk = repository.fetchLogChunk(request.serverId(), index) ?: ""
                val errorsCount = countOccurrences(chunk, "ERROR")
                val warningsCount = countOccurrences(chunk, "WARN")
                Pair(errorsCount, warningsCount)
            }
        }.awaitAll()

        val totalErrors = results.sumOf { it.first }
        val totalWarnings = results.sumOf { it.second }

        LogAnalysisReport(
            request.serverId(),
            totalErrors,
            totalWarnings,
            System.currentTimeMillis() - startTime
        )
    }

    @JvmOverloads
    @Throws(IOException::class)
    fun analyzeLogsAsync(
        serverId: String,
        startChunk: Int = 0,
        endChunk: Int = 5
    ): CompletableFuture<LogAnalysisReport> = CoroutineScope(loomDispatcher).future {
        analyzeServerLogs(LogChunkRequest(serverId, startChunk, endChunk))
    }

    private fun countOccurrences(text: String, word: String): Int =
        text.split("\\s+".toRegex()).count { it.equals(word, ignoreCase = true) }
}