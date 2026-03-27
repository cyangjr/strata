package com.strata.analyzer;

import java.util.*;

/**
 * Holds all registered analyzers.
 *
 * Adding a new analyzer = call register() here. Nothing else changes.
 *
 * Stretch goal: auto-discover analyzers via ServiceLoader for a
 * true zero-touch plugin system.
 */
public class AnalyzerRegistry {

    private final Map<String, Analyzer> analyzers = new LinkedHashMap<>();

    public AnalyzerRegistry register(Analyzer analyzer) {
        if (analyzers.containsKey(analyzer.name())) {
            throw new IllegalArgumentException(
                    "Analyzer already registered: " + analyzer.name());
        }
        analyzers.put(analyzer.name(), analyzer);
        return this;
    }

    public Collection<Analyzer> all() {
        return Collections.unmodifiableCollection(analyzers.values());
    }

    public Optional<Analyzer> get(String name) {
        return Optional.ofNullable(analyzers.get(name));
    }

    public int size() { return analyzers.size(); }
}
