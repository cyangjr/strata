package com.strata.analyzer;

import com.strata.model.AnalysisResult;
import com.strata.model.ParsedFile;
import java.util.List;
import java.util.Map;

/**
 * Flags files with a high proportion of long lines.
 *
 * Refactoring exercise: extract the scoring formula into a Strategy
 * so callers can swap thresholds without changing this class.
 */
public class LineLengthAnalyzer implements Analyzer {

    private static final int LONG_LINE_THRESHOLD = 100;

    @Override
    public String name() { return "line-length"; }

    @Override
    public List<AnalysisResult> analyze(ParsedFile file) {
        long longLines = file.lines().stream()
                .filter(line -> line.length() > LONG_LINE_THRESHOLD)
                .count();

        double score = file.lineCount() == 0
                ? 0.0
                : (double) longLines / file.lineCount() * 100;

        return List.of(AnalysisResult.of(name(), file.path(), score, Map.of(
                "totalLines", file.lineCount(),
                "longLines", longLines,
                "threshold", LONG_LINE_THRESHOLD
        )));
    }
}
