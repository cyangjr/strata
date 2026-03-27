package com.strata.analyzer;

import com.strata.model.AnalysisResult;
import com.strata.model.ParsedFile;
import java.util.List;
import java.util.Map;

/**
 * Approximates cyclomatic complexity by counting branching keywords.
 *
 * TODO: count nesting depth, not just keyword frequency — a deeply
 * nested if is worse than a flat one with the same keyword count.
 */
public class ComplexityAnalyzer implements Analyzer {

    private static final List<String> BRANCH_KEYWORDS =
            List.of("if ", "else ", "for ", "while ", "case ", "catch ", "&&", "||");

    @Override
    public String name() { return "complexity"; }

    @Override
    public List<AnalysisResult> analyze(ParsedFile file) {
        long branchCount = file.lines().stream()
                .flatMap(line -> BRANCH_KEYWORDS.stream().filter(line::contains))
                .count();

        double score = file.lineCount() == 0
                ? 0.0
                : (double) branchCount / file.lineCount() * 100;

        return List.of(AnalysisResult.of(name(), file.path(), score, Map.of(
                "branchCount", branchCount,
                "totalLines", file.lineCount()
        )));
    }
}
