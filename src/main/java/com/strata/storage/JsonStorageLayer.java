package com.strata.storage;

import com.strata.model.Report;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Persists reports as timestamped JSON files under ~/.strata/
 *
 * Layout:
 *   ~/.strata/{target-hash}/
 *       2024-01-15T10-30-00Z.json
 *       2024-01-16T09-00-00Z.json   <- loadLatest() returns this
 *
 * TODO: implement diff(Report prev, Report curr) — surface score changes
 * between runs. Best interview story in the whole project because it forces
 * you to think about serialization stability and backward compatibility.
 */
public class JsonStorageLayer implements StorageLayer {

    private static final Path BASE_DIR =
            Path.of(System.getProperty("user.home"), ".strata");

    private final ObjectMapper mapper;

    public JsonStorageLayer() {
        this.mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public void save(Report report) throws IOException {
        Path dir = resolveDir(report.targetPath());
        Files.createDirectories(dir);
        String filename = report.generatedAt().toString().replace(":", "-") + ".json";
        mapper.writeValue(dir.resolve(filename).toFile(), report);
    }

    @Override
    public Optional<Report> loadLatest(String targetPath) throws IOException {
        Path dir = resolveDir(targetPath);
        if (!Files.exists(dir)) return Optional.empty();

        try (Stream<Path> files = Files.list(dir)) {
            Optional<Path> latest = files
                    .filter(p -> p.toString().endsWith(".json"))
                    .max(Comparator.comparing(Path::getFileName));

            if (latest.isEmpty()) return Optional.empty();
            return Optional.of(mapper.readValue(latest.get().toFile(), Report.class));
        }
    }

    private Path resolveDir(String targetPath) {
        return BASE_DIR.resolve(String.valueOf(Math.abs(targetPath.hashCode())));
    }
}
