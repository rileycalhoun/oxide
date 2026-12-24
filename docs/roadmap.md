---
title: Roadmap
layout: default
---

# Roadmap

Oxide is private pre-alpha and intentionally early. Everything below is subject
to change; priorities are updated here as work lands.

| Phase | Scope | State |
| --- | --- | --- |
| 0 — Foundations | Workspace/package layout, Blood revision pinning, docs, facade, test skeleton | In progress |
| 1 — App core | `oxide.app` runtime/lifecycle, commands/effects, navigation, theme tokens, core components | Planned |
| 2 — Platform hosts | Kotlin Android host (insets/IME/Back/lifecycle/snapshot/APK); validate desktop/web/iOS paths | Planned |
| 3 — Services & kit | Platform service contracts/adapters, component breadth, accessibility, adaptive layouts | Planned |
| 4 — Dev tools | `oxide` CLI, headless snapshots/tree dumps, packaging, examples/gallery | Planned |
| 5 — Public release | Stabilize contracts, docs, license/NOTICE review, CI, release process | Planned |

## Current focus

- Establish the repository/package conventions and a pinned Blood dependency.
- Build the first end-to-end app path with deterministic headless tests.
- Keep Android as the active proving ground while preserving cross-platform API
  constraints from day one.

## Not planned

- Rebuilding Blood's renderer, text, layout, or native hosts.
- A second implementation language for framework/app logic.
- Compatibility with the archived Rune-based Oxide.
