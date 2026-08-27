# Strata (WIP)

A CLI tool that analyzes a codebase and produces a structured health report.

## Architecture

```
CLI (Main.java)
  ├── FileWalker        walks directory tree, skips noise dirs
  ├── GenericFileParser converts source files → ParsedFile
  ├── AnalyzerRegistry  plugin registry for all analyzers
  ├── AnalysisRunner    executes analyzers concurrently (thread pool)
  └── JsonStorageLayer  persists reports, enables diffs
```

## Running

```bash
mvn package -q
java -jar target/strata-1.0-SNAPSHOT.jar /path/to/project
java -jar target/strata-1.0-SNAPSHOT.jar /path/to/project --diff
```

## Adding a new analyzer

1. Implement `Analyzer`
2. Register it in `Main.java`
That's it — nothing else in the codebase changes.

## Your implementation tasks (in order)

- [ ] **Churn** — spawn `git log --format="%H" -- <file>` per file, score by commit count
- [ ] **Cycle detection** — build a full dependency graph, DFS to find cycles
- [ ] **Dead code** — find symbols exported but never imported elsewhere
- [ ] **Function length** — integrate JavaParser for real AST-based analysis
- [ ] **Diff output** — ANSI colours for regressions vs improvements
- [ ] **JSON/HTML output** — add --format flag and a second Reporter impl

## Key patterns to know for interviews

| Pattern | Where used |
|---------|-----------|
| Strategy | Each Analyzer is a swappable strategy |
| Registry | AnalyzerRegistry as a plugin registry |
| Fork/Join | AnalysisRunner: submit all futures, then join |
| Interface segregation | StorageLayer interface with swappable impls |
| Null Object / Optional | StorageLayer returns Optional, never null |
