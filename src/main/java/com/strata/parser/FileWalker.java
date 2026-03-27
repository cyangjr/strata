package com.strata.parser;

import com.strata.model.ParsedFile;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;

/**
 * Walks a directory tree and produces ParsedFiles for all supported source files.
 * Skips common noise directories automatically.
 */
public class FileWalker {

    private static final Logger log = Logger.getLogger(FileWalker.class.getName());

    private static final Set<String> SKIP_DIRS =
            Set.of("node_modules", ".git", "build", "target", "dist", ".gradle", "vendor");

    private final FileParser parser;

    public FileWalker(FileParser parser) {
        this.parser = parser;
    }

    public List<ParsedFile> walk(Path root) throws IOException {
        List<ParsedFile> results = new ArrayList<>();

        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                return SKIP_DIRS.contains(dir.getFileName().toString())
                        ? FileVisitResult.SKIP_SUBTREE
                        : FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                String ext = getExtension(file.toString());
                if (parser.supportedExtensions().contains(ext)) {
                    try {
                        results.add(parser.parse(file));
                    } catch (IOException e) {
                        log.warning("Skipping unreadable file: " + file);
                    }
                }
                return FileVisitResult.CONTINUE;
            }
        });

        return results;
    }

    private String getExtension(String path) {
        int dot = path.lastIndexOf('.');
        return dot >= 0 ? path.substring(dot + 1) : "";
    }
}
