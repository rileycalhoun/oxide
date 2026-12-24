---
title: Architecture
layout: default
---

# Architecture

Oxide is the application layer over Blood's existing `pkg/ui` framework. Blood
owns rendering, text, layout, input, motion primitives, accessibility trees,
and native surfaces; Oxide owns app-level structure and developer experience.

```text
                    your Blood application
                state · messages · view · effects
                              │
          ┌───────────────────┼───────────────────┐
          ▼                   ▼                   ▼
     oxide.kit          oxide.nav           oxide.theme
   components/widgets   routes/pages/       tokens/type/
                        dialogs/back        color/motion
          │                   │                   │
          └───────────────────┼───────────────────┘
                              ▼
                         oxide.app
        runtime · lifecycle · sessions · services · commands
                              │
                              ▼
           Blood pkg/ui  (ui · ui.app · ui.android · ui.ios
                         · ui.web · platform hosts)
                              │
                              ▼
        native OS surface + GPU  /  WebAssembly browser host
```

## Planned layers

Names are provisional until packages land.

| Layer | Responsibility |
| --- | --- |
| `oxide` | Facade re-exporting the supported public API |
| `oxide.app` | App entry, state/runtime, lifecycle, sessions, commands/effects, environment contracts |
| `oxide.nav` | Routes, stacks, tabs, sheets, dialogs, deep links, Back policy |
| `oxide.theme` | Design tokens, light/dark themes, typography, spacing, color, motion |
| `oxide.kit` | Buttons, fields, lists, navigation, overlays, feedback, components |
| `oxide.platform` | Capability contracts and platform-service adapters |
| `oxide.test` | Deterministic headless harness, fake services, snapshot/tree assertions |
| `tools/oxide` | Blood-written CLI for new/dev/test/inspect/package workflows |

## Principles

1. **Blood-first:** framework, examples, and tooling are Blood. No Rust,
   Swift, JavaScript, or C app/framework layers. Limited exceptions: a thin
   Kotlin Android host (platform lifecycle/input/IME/a11y), minimal host
   configuration/JNI glue required by Blood's native hosts, and isolated
   audited Rust FFI bindings for production crypto/TLS when needed.
2. **Build on `pkg/ui`, not a fork:** no duplicate renderer, text shaper, layout
   engine, or event loop. Missing capabilities belong upstream in Blood.
3. **Effects over globals:** platform access uses Blood `needs` / `fails` /
   services / layers / `provide`, so tests replace capabilities cleanly.
4. **Cross-platform by construction:** safe areas, insets, IME, Back, lifecycle,
   adaptive layout, input modes, and state restoration are first-class across
   Android, iOS, macOS, Windows, Linux, and Web/WASM.
5. **Deterministic and agent-friendly:** every app can render headless, expose
   element trees, script input, and snapshot-test turns.
