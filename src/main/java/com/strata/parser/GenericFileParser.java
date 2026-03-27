package com.strata.parser;

import com.strata.model.ParsedFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Language-agnostic parser that handles most C-family and scripting languages.
 *
 * Refactoring exercise: replace the single regex with a Map<String, Pattern>
 * so each language gets its own import syntax rule.
 */
public class GenericFileParser implements FileParser {

    private static final Set<String> EXTENSIONS =
            Set.of("java", "py", "js", "ts", "go", "kt", "rs", "cpp", "c");

    private static final Pattern IMPORT_PATTERN = Pattern.compile(
            "^\\s*(?:import|from|require|#include)\\s+['\"]?([\\w./\\-@]+)['\"]?",
            Pattern.MULTILINE
    );

    @Override
    public Set<String> supportedExtensions() { return EXTENSIONS; }

    @Override
    public ParsedFile parse(Path filePath) throws IOException {
        String content = Files.readString(filePath);
        List<String> lines = content.lines().toList();
        List<String> imports = IMPORT_PATTERN.matcher(content)
                .results()
                .map(m -> m.group(1))
                .toList();

        return new ParsedFile(filePath.toString(), getExtension(filePath.toString()), lines, imports);
    }

    private String getExtension(String path) {
        int dot = path.lastIndexOf('.');
        return dot >= 0 ? path.substring(dot + 1) : "unknown";
    }
}
