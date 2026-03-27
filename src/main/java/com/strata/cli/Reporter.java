package com.strata.cli;

import com.strata.model.AnalysisResult;
import com.strata.model.Report;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Formats and prints reports to stdout.
 *
 * Kept separate from Main so you can add alternative output formats
 * (--format=json, --format=html) without touching analysis logic.
 */
public class Reporter {

    public void print(Report report) {
        System.out.println("\n=== CodeHealth Report ===");
        System.out.println("Target:   " + report.targetPath());
        System.out.println("Run at:   " + report.generatedAt());
        System.out.println("Findings: " + report.results().size());
        System.out.println();

        report.byAnalyzer().forEach((name, results) -> {
            System.out.println("── " + name + " ──");
            results.stream()
                    .sorted(Comparator.comparingDouble(AnalysisResult::score).reversed())
                    .limit(10)
                    .forEach(r -> System.out.printf("  [%.1f] %s%n", r.score(), shortPath(r.filePath())));
            System.out.println();
        });
    }

    /**
     * TODO: highlight regressions in red, improvements in green using ANSI codes.
     */
    public void printDiff(Report previous, Report current) {
        System.out.println("=== Diff vs previous run ===");

        Map<String, List<AnalysisResult>> prev = previous.byAnalyzer();
        current.byAnalyzer().forEach((analyzer, results) -> {
            List<AnalysisResult> prevResults = prev.getOrDefault(analyzer, List.of());
            results.forEach(r -> prevResults.stream()
                    .filter(p -> p.filePath().equals(r.filePath()))
                    .findFirst()
                    .ifPresent(p -> {
                        double delta = r.score() - p.score();
                        if (Math.abs(delta) > 0.5) {
                            String dir = delta > 0 ? "▲" : "▼";
                            System.out.printf("  %s %s %.1f → %.1f (%s%.1f)%n",
                                    analyzer, shortPath(r.filePath()),
                                    p.score(), r.score(), dir, Math.abs(delta));
                        }
                    }));
        });
    }

    private String shortPath(String full) {
        int idx = full.lastIndexOf('/');
        return idx >= 0 ? "..." + full.substring(idx) : full;
    }
}
