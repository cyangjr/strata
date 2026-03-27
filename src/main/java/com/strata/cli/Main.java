package com.strata.cli;

import com.strata.analyzer.*;
import com.strata.model.Report;
import com.strata.model.ParsedFile;
import com.strata.parser.*;
import com.strata.runner.AnalysisRunner;
import com.strata.storage.*;

import java.nio.file.Path;
import java.util.List;

/**
 * Entry point and composition root.
 *
 * This is the only place where concrete implementations are instantiated
 * and wired together. Everything else depends on interfaces.
 *
 * Usage:
 * java -jar strata.jar <path>
 * java -jar strata.jar <path> --diff
 */
public class Main {

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.err.println("Usage: strata <path> [--diff]");
            System.exit(1);
        }

        Path target = Path.of(args[0]);
        boolean showDiff = args.length > 1 && args[1].equals("--diff");

        // Wire up the layers — dependency injection by hand
        AnalyzerRegistry registry = new AnalyzerRegistry()
                .register(new LineLengthAnalyzer())
                .register(new ComplexityAnalyzer())
                .register(new DependencyAnalyzer())
                .register(new ChurnAnalyzer(target));

        FileParser parser = new GenericFileParser();
        FileWalker walker = new FileWalker(parser);
        AnalysisRunner runner = new AnalysisRunner(registry);
        StorageLayer storage = new JsonStorageLayer();
        Reporter reporter = new Reporter();

        System.out.println("Scanning: " + target.toAbsolutePath());

        List<ParsedFile> files = walker.walk(target);
        System.out.println("Found " + files.size() + " source files");

        Report previous = showDiff ? storage.loadLatest(target.toString()).orElse(null) : null;

        Report report = runner.run(target.toString(), files);
        storage.save(report);
        reporter.print(report);

        if (showDiff && previous != null) {
            reporter.printDiff(previous, report);
        } else if (showDiff) {
            System.out.println("No previous run to diff against.");
        }
    }
}
