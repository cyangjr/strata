package com.strata.model;

import java.util.List;

/**
 * Represents a source file after the parser layer has processed it.
 * Analyzers consume ParsedFiles — they never touch the filesystem directly.
 */
public record ParsedFile(
        String path,
        String language,
        List<String> lines,
        List<String> imports
) {
    public int lineCount() { return lines.size(); }
}
