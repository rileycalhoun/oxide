# Graph Report - oxide  (2026-12-24)

## Corpus Check
- 16 files · ~30,807 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 19 file(s) not represented in the graph (top: .blood 16, (none) 3)

## Summary
- 139 nodes · 133 edges · 15 communities (12 shown, 3 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b565155f`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Writing Blood
- pages.yml
- AGENTS.md — Oxide
- Oxide
- steps
- Blood
- Diagnostic examples, CLI refusals and runtime traps
- _config.yml
- Android host (Kotlin)
- Oxide
- Architecture
- Roadmap

## God Nodes (most connected - your core abstractions)
1. `deploy` - 6 edges
2. `permissions` - 4 edges
3. `steps` - 4 edges
4. `steps` - 4 edges
5. `build` - 4 edges
6. `concurrency` - 3 edges
7. `jobs` - 3 edges
8. `on` - 3 edges
9. `push` - 3 edges
10. `with` - 3 edges

## Surprising Connections (you probably didn't know these)
- None detected - all connections are within the same source files.

## Import Cycles
- None detected.

## Communities (15 total, 3 thin omitted)

### Community 0 - "Writing Blood"
Cohesion: 0.12
Nodes (16): A file, a namespace, a definition, Closures, Control flow, Derives, traits, patterns, Etiquette, Failures, Live today, Numbers, operators, lengths (+8 more)

### Community 1 - "pages.yml"
Cohesion: 0.14
Nodes (13): concurrency, cancel-in-progress, group, name, on, push, workflow_dispatch, permissions (+5 more)

### Community 2 - "AGENTS.md — Oxide"
Cohesion: 0.22
Nodes (9): AGENTS.md — Oxide, Android host (Kotlin), Core invariants, Definition of done, Documentation and GitHub Pages, graphify, Orientation, Security and crypto/TLS (+1 more)

### Community 3 - "Oxide"
Cohesion: 0.10
Nodes (18): Audited-binding path, Blood cryptography and TLS, Reporting, Security and crypto/TLS, Architecture, Developer workflow, Documentation, Non-goals (+10 more)

### Community 4 - "steps"
Cohesion: 0.12
Nodes (19): if, runs-on, steps, environment, if, needs, runs-on, steps (+11 more)

### Community 5 - "Blood"
Cohesion: 0.18
Nodes (11): A project, Already Exists, Blood, Everyday `std` signatures, Install, Naming, Ownership, Pitfalls (+3 more)

### Community 6 - "Diagnostic examples, CLI refusals and runtime traps"
Cohesion: 0.20
Nodes (6): Checker diagnostics, Diagnostic examples, CLI refusals and runtime traps, Other omissions, Runtime traps, Silent-clone defaults & ownership traps, Visibility, sweeps & scanner traps

### Community 7 - "_config.yml"
Cohesion: 0.25
Nodes (7): baseurl, description, header_pages, markdown, theme, title, url

### Community 9 - "Android host (Kotlin)"
Cohesion: 0.33
Nodes (5): Android host (Kotlin), Boundary, Build and packaging, Security notes, Why Kotlin

### Community 10 - "Oxide"
Cohesion: 0.40
Nodes (4): Explore, Oxide, Platforms, Source

### Community 11 - "Architecture"
Cohesion: 0.50
Nodes (3): Architecture, Planned layers, Principles

### Community 12 - "Roadmap"
Cohesion: 0.50
Nodes (3): Current focus, Not planned, Roadmap

## Knowledge Gaps
- **3 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Writing Blood` connect `Writing Blood` to `Diagnostic examples, CLI refusals and runtime traps`?**
  _High betweenness centrality (0.044) - this node is a cross-community bridge._
- **Should `Writing Blood` be split into smaller, more focused modules?**
  _Cohesion score 0.125 - nodes in this community are weakly interconnected._
- **Why does `Blood` connect `Blood` to `Diagnostic examples, CLI refusals and runtime traps`?**
  _High betweenness centrality (0.032) - this node is a cross-community bridge._
- **Should `pages.yml` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._
- **Should `Oxide` be split into smaller, more focused modules?**
  _Cohesion score 0.09523809523809523 - nodes in this community are weakly interconnected._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.11695906432748537 - nodes in this community are weakly interconnected._