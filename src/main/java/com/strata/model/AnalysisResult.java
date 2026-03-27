package com.strata.model;

import java.time.Instant;
import java.util.Map;

/**
 * Immutable result produced by a single Analyzer run.
 * Using a record keeps this a pure data carrier with no behaviour.
 */
public record AnalysisResult(
        String analyzerName,
        String filePath,
        double score,
        Map<String, Object> metadata,
        Instant timestamp
) {
    public static AnalysisResult of(String analyzerName,
                                    String filePath,
                                    double score,
                                    Map<String, Object> metadata) {
        return new AnalysisResult(analyzerName, filePath, score, metadata, Instant.now());
    }
}
