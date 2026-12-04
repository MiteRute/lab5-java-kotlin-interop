package ua.kpi.comsys.polyglot;

import org.junit.jupiter.api.Test;
import ua.kpi.comsys.polyglot.java.JavaServerLogRepository;
import ua.kpi.comsys.polyglot.java.LogAnalysisReport;
import ua.kpi.comsys.polyglot.java.LogChunkRequest;
import ua.kpi.comsys.polyglot.kotlin.RepositoryExtensionsKt;
import ua.kpi.comsys.polyglot.kotlin.ServerTelemetryProcessor;

import static org.junit.jupiter.api.Assertions.*;

class InteropTest {

    @Test
    void testExtensionFunction() {
        var repo = new JavaServerLogRepository();
        assertEquals("=== CLUSTER: EU-WEST-COMSYS ===", RepositoryExtensionsKt.clusterBadge(repo));
    }

    @Test
    void testAnalyzeLogsAsyncWithDefaults() throws Exception {
        var repo = new JavaServerLogRepository();
        var processor = new ServerTelemetryProcessor(repo);

        LogAnalysisReport report = processor.analyzeLogsAsync("SRV-01").join();

        assertEquals("SRV-01", report.serverId());
        assertEquals(4, report.totalErrors());
        assertEquals(4, report.totalWarnings());
    }

    @Test
    void testInvalidLogChunkRequest() {
        assertThrows(IllegalArgumentException.class, () -> new LogChunkRequest("SRV-01", 5, 2));
        assertThrows(NullPointerException.class, () -> new LogChunkRequest(null, 0, 2));
    }
}