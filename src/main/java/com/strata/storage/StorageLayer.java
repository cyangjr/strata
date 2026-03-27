package com.strata.storage;

import com.strata.model.Report;
import java.io.IOException;
import java.util.Optional;

/**
 * Abstracts persistence of Reports.
 *
 * Current implementations:
 *   JsonStorageLayer  — local disk
 *
 * Good stretch goals:
 *   SqliteStorageLayer — structured queries over history
 *   InMemoryStorageLayer — fast, for tests
 */
public interface StorageLayer {
    void save(Report report) throws IOException;
    Optional<Report> loadLatest(String targetPath) throws IOException;
}
