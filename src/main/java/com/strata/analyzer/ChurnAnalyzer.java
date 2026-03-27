package com.strata.analyzer;

import com.strata.model.AnalysisResult;
import com.strata.model.ParsedFile;
import java.util.List;
import java.util.Map;
import java.nio.file.Path;

public class ChurnAnalyzer implements Analyzer {

    private final Path repoRoot;

    public ChurnAnalyzer(Path repoRoot) {
        this.repoRoot = repoRoot;
    }

    @Override
    public String name() {
        return "churn";
    }

    @Override
    public List<AnalysisResult> analyze(ParsedFile file) throws Exception {
        ProcessBuilder pb = new ProcessBuilder("git", "log", "--oneline", "--", file.path());
        pb.directory(repoRoot.toFile());
        Process process = pb.start();
        String output = new String(process.getInputStream().readAllBytes());
        long commitCount = output.isBlank() ? 0 : output.lines().count();
        return List.of(AnalysisResult.of(name(), file.path(), (double) commitCount, Map.of(
                "commitCount", commitCount)));
    }
}