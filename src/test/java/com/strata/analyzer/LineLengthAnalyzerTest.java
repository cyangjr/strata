package com.strata.analyzer;

import com.strata.model.AnalysisResult;
import com.strata.model.ParsedFile;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class LineLengthAnalyzerTest {

    private final LineLengthAnalyzer analyzer = new LineLengthAnalyzer();

    @Test
    void returnsZeroScoreForShortLines() {
        ParsedFile file = new ParsedFile("Test.java", "java",
                List.of("short line", "another short line"), List.of());
        List<AnalysisResult> results = analyzer.analyze(file);
        assertEquals(0.0, results.get(0).score(), 0.01);
    }

    @Test
    void returnsHighScoreWhenMostLinesAreLong() {
        String longLine = "x".repeat(150);
        ParsedFile file = new ParsedFile("Test.java", "java",
                List.of(longLine, longLine, "short"), List.of());
        assertTrue(analyzer.analyze(file).get(0).score() > 50.0);
    }

    @Test
    void handlesEmptyFile() {
        ParsedFile file = new ParsedFile("Empty.java", "java", List.of(), List.of());
        assertEquals(0.0, analyzer.analyze(file).get(0).score(), 0.01);
    }
}
