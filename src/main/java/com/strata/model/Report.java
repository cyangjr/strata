package com.strata.model;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Top-level output of a full analysis run.
 * Produced by the AnalysisRunner and consumed by the CLI for display/storage.
 */
public record Report(
        String targetPath,
        Instant generatedAt,
        List<AnalysisResult> results
) {
    public Map<String, List<AnalysisResult>> byAnalyzer() {
        return results.stream()
                .collect(Collectors.groupingBy(AnalysisResult::analyzerName));
    }

    public List<AnalysisResult> forFile(String filePath) {
        return results.stream()
                .filter(r -> r.filePath().equals(filePath))
                .toList();
    }
}
