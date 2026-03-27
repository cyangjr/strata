package com.strata.runner;

import com.strata.analyzer.AnalyzerRegistry;
import com.strata.analyzer.LineLengthAnalyzer;
import com.strata.model.ParsedFile;
import com.strata.model.Report;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AnalysisRunnerTest {

    @Test
    void producesResultsForAllFilesAndAnalyzers() {
        AnalyzerRegistry registry = new AnalyzerRegistry().register(new LineLengthAnalyzer());
        AnalysisRunner runner = new AnalysisRunner(registry);

        List<ParsedFile> files = List.of(
                new ParsedFile("A.java", "java", List.of("line one"), List.of()),
                new ParsedFile("B.java", "java", List.of("line two"), List.of())
        );

        Report report = runner.run("/test", files);
        assertEquals(2, report.results().size());
    }

    @Test
    void handlesEmptyFileListGracefully() {
        AnalyzerRegistry registry = new AnalyzerRegistry().register(new LineLengthAnalyzer());
        Report report = new AnalysisRunner(registry).run("/empty", List.of());
        assertTrue(report.results().isEmpty());
    }
}
