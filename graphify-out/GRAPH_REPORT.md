# Graph Report - oxide  (2026-12-24)

## Corpus Check
- 15 files · ~30,154 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 19 file(s) not represented in the graph (top: .blood 16, (none) 3)

## Summary
- 132 nodes · 127 edges · 15 communities (12 shown, 3 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `925ccb6c`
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
- deploy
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
Cohesion: 0.13
Nodes (14): concurrency, cancel-in-progress, group, jobs, name, on, push, workflow_dispatch (+6 more)

### Community 2 - "AGENTS.md — Oxide"
Cohesion: 0.13
Nodes (12): AGENTS.md — Oxide, Core invariants, Definition of done, Documentation and GitHub Pages, graphify, Orientation, Security and crypto/TLS, Working rules (+4 more)

### Community 3 - "Oxide"
Cohesion: 0.14
Nodes (14): Architecture, Developer workflow, Documentation, Non-goals, Oxide, Planned layers, Platform services, Principles (+6 more)

### Community 4 - "steps"
Cohesion: 0.20
Nodes (11): if, runs-on, steps, steps, build, id, name, uses (+3 more)

### Community 5 - "Blood"
Cohesion: 0.18
Nodes (11): A project, Already Exists, Blood, Everyday `std` signatures, Install, Naming, Ownership, Pitfalls (+3 more)

### Community 6 - "Diagnostic examples, CLI refusals and runtime traps"
Cohesion: 0.20
Nodes (6): Checker diagnostics, Diagnostic examples, CLI refusals and runtime traps, Other omissions, Runtime traps, Silent-clone defaults & ownership traps, Visibility, sweeps & scanner traps

### Community 7 - "_config.yml"
Cohesion: 0.25
Nodes (7): baseurl, description, header_pages, markdown, theme, title, url

### Community 9 - "deploy"
Cohesion: 0.29
Nodes (7): environment, if, needs, runs-on, name, url, deploy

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
  _High betweenness centrality (0.049) - this node is a cross-community bridge._
- **Should `Writing Blood` be split into smaller, more focused modules?**
  _Cohesion score 0.125 - nodes in this community are weakly interconnected._
- **Why does `Blood` connect `Blood` to `Diagnostic examples, CLI refusals and runtime traps`?**
  _High betweenness centrality (0.036) - this node is a cross-community bridge._
- **Should `pages.yml` be split into smaller, more focused modules?**
  _Cohesion score 0.13333333333333333 - nodes in this community are weakly interconnected._
- **Why does `jobs` connect `pages.yml` to `steps`, `deploy`?**
  _High betweenness centrality (0.033) - this node is a cross-community bridge._
- **Should `AGENTS.md — Oxide` be split into smaller, more focused modules?**
  _Cohesion score 0.13333333333333333 - nodes in this community are weakly interconnected._
- **Should `Oxide` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._