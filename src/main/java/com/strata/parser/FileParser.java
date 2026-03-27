package com.strata.parser;

import com.strata.model.ParsedFile;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Set;

/**
 * Converts a raw source file into a ParsedFile the analyzers consume.
 * One implementation per language family — swap them in the registry.
 */
public interface FileParser {
    Set<String> supportedExtensions();
    ParsedFile parse(Path filePath) throws IOException;
}
