package com.strata.runner;

import com.strata.analyzer.Analyzer;
import com.strata.analyzer.AnalyzerRegistry;
import com.strata.model.AnalysisResult;
import com.strata.model.ParsedFile;
import com.strata.model.Report;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.logging.Logger;

/**
 * Executes all registered analyzers concurrently across all parsed files.
 *
 * Key design decisions to discuss in interviews:
 *
 *  1. Analyzers must be stateless — called from multiple threads simultaneously.
 *
 *  2. Fixed thread pool, not cached — bounded concurrency prevents OOM on
 *     large codebases.
 *
 *  3. All futures submitted FIRST, then awaited — this is the fork/join pattern.
 *     Calling .get() immediately after each submit() would serialize execution.
 *
 *  4. One analyzer failure doesn't abort the run — deliberate resilience choice.
 */
public class AnalysisRunner {

    private static final Logger log = Logger.getLogger(AnalysisRunner.class.getName());
    private static final int THREAD_POOL_SIZE = Runtime.getRuntime().availableProcessors();

    private final AnalyzerRegistry registry;

    public AnalysisRunner(AnalyzerRegistry registry) {
        this.registry = registry;
    }

    public Report run(String targetPath, List<ParsedFile> files) {
        List<AnalysisResult> allResults = new CopyOnWriteArrayList<>();
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_POOL_SIZE);

        try {
            List<Future<?>> futures = new ArrayList<>();

            for (ParsedFile file : files) {
                for (Analyzer analyzer : registry.all()) {
                    if (analyzer.supports(file)) {
                        futures.add(executor.submit(() -> {
                            try {
                                allResults.addAll(analyzer.analyze(file));
                            } catch (Exception e) {
                                log.warning("Analyzer %s failed on %s: %s"
                                        .formatted(analyzer.name(), file.path(), e.getMessage()));
                            }
                        }));
                    }
                }
            }

            for (Future<?> f : futures) {
                try {
                    f.get(30, TimeUnit.SECONDS);
                } catch (TimeoutException e) {
                    log.warning("Task timed out");
                    f.cancel(true);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (ExecutionException e) {
                    log.warning("Task failed: " + e.getCause().getMessage());
                }
            }

        } finally {
            executor.shutdown();
        }

        return new Report(targetPath, Instant.now(), List.copyOf(allResults));
    }
}
