package com.strata.analyzer;

import com.strata.model.AnalysisResult;
import com.strata.model.ParsedFile;
import java.util.List;

/**
 * Core plugin interface. Every analyzer implements this and nothing else.
 *
 * IMPORTANT: analyzers must be stateless — the runner executes them
 * concurrently across files. Shared mutable state will cause races.
 */
public interface Analyzer {
    String name();

    List<AnalysisResult> analyze(ParsedFile file) throws Exception;

    default boolean supports(ParsedFile file) {
        return true;
    }
}
