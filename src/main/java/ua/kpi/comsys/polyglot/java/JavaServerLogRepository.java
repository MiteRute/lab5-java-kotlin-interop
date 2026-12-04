package ua.kpi.comsys.polyglot.java;

import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class JavaServerLogRepository {

    private final Map<String, Map<Integer, String>> storage = Map.of(
            "SRV-01", Map.of(
                    0, "INFO startup ok WARN high memory ERROR db timeout",
                    1, "INFO request handled WARN slow query WARN retry",
                    2, "ERROR connection reset ERROR disk full INFO recovery",
                    3, "INFO healthcheck ok",
                    4, "WARN latency spike ERROR auth failed"
            ),
            "SRV-02", Map.of(
                    0, "INFO boot WARN cache miss",
                    1, "ERROR service unavailable"
            )
    );

    public @Nullable String fetchLogChunk(String serverId, int chunkIndex) {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextLong(150, 251));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }

        Map<Integer, String> chunks = storage.get(serverId);
        if (chunks == null) {
            return null;
        }
        return chunks.get(chunkIndex);
    }

    public String getClusterRegion() {
        return "EU-WEST-COMSYS";
    }
}