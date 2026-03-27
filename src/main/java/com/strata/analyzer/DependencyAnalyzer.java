package com.strata.analyzer;

import com.strata.model.AnalysisResult;
import com.strata.model.ParsedFile;
import java.util.List;
import java.util.Map;

/**
 * Counts imports as a proxy for coupling.
 *
 * TODO (your main implementation task):
 *   1. Build a full dependency graph across ALL files (not just per-file)
 *   2. Run DFS to detect cycles — files in a cycle score highest
 *   3. Expose the graph so the CLI can render it as an adjacency list
 *
 * This is the most interesting analyzer and the best system design
 * story to tell in interviews.
 */
public class DependencyAnalyzer implements Analyzer {

    @Override
    public String name() { return "dependency"; }

    @Override
    public List<AnalysisResult> analyze(ParsedFile file) {
        int importCount = file.imports().size();

        return List.of(AnalysisResult.of(name(), file.path(), importCount, Map.of(
                "importCount", importCount,
                "imports", file.imports()
        )));
    }
}
