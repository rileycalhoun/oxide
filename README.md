# Oxide

**A cross-platform app framework for [Blood](https://github.com/anomalyco/blood) — built on Blood's native UI.**

> **Status:** private pre-alpha. Nothing is published or API-stable yet.
> Oxide is licensed under the Apache License 2.0 (see [LICENSE](LICENSE) and [NOTICE](NOTICE)); public release and contribution terms are TBD.
> Public documentation is being built now under [`docs/`](docs/) for GitHub Pages.

Oxide is the application layer above Blood's existing `pkg/ui` framework. Blood's `ui` packages provide the native retained UI engine — layout, text, GPU rendering, focus, motion, accessibility, and platform surfaces. Oxide adds the pieces a real product needs on top of that:

- an app runtime with state, commands, lifecycle, and sessions;
- navigation, routing, windows/pages, dialogs, and Back/deep-link policy;
- a cross-platform design system and component kit;
- capability-based platform services that are replaceable in tests;
- a deterministic headless test harness and developer tooling;
- packaging and project workflows for every supported platform.

Oxide is a **fresh Blood-native codebase**. It is not a port of, or compatible with, the archived Rune-based Oxide.

## Principles

1. **Blood-first.** Framework, examples, tooling, and all shared logic are written in Blood. Kotlin is used only for the thin Android platform host (Activity/View lifecycle, surfaces, input/IME, accessibility, clipboard, intents, pickers) because Kotlin/Java are Android's official languages and Kotlin is Google's recommended language for Android apps. Two other narrow exceptions: minimal platform config/host glue required by Blood's native hosts, and isolated reviewed Rust FFI bindings for audited cryptography/TLS when production crypto is required (Blood's own crypto/TLS is unaudited). No Kotlin/Rust app or framework logic.
2. **Built on `pkg/ui`, not a fork.** Oxide does not replace Blood's renderer, text shaper, layout engine, or event loop. It builds on public `ui` packages and proposes missing hooks upstream in Blood rather than forking private internals.
3. **Cross-platform from day one.** Android, iOS, macOS, Windows, Linux, and Web (WebAssembly) are all first-class targets. Shared app code stays platform-agnostic; hosts provide safe areas, insets, IME, Back, lifecycle, and other native behavior. Hosts land incrementally, with Android as the active proving ground.
4. **Effects over globals.** Platform access uses Blood's `needs` / `fails` / services / layers / `provide` model. Files, network, clock, clipboard, sharing, notifications, credentials, and pickers are declared capabilities that tests can replace with deterministic implementations.
5. **Testable and agent-friendly by default.** Every app can run headless with deterministic time, input, rendering, element-tree dumps, and snapshot assertions.
6. **No garbage collector, no hidden framework runtime.** Oxide follows Blood's ownership, value semantics, and structured concurrency rather than introducing its own hidden runtime or reference-counting layer.
7. **Pre-1.0 is allowed to change.** Oxide and Blood are both early; breaking changes are expected until both have stable public contracts.

## Architecture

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

Oxide owns app-level concerns. Blood owns rendering, layout, text, input routing, animation primitives, and native surfaces.

Where a public Blood API is missing — for example a first-class editor-budget helper on `ui.android` or a platform-specific FFI link section — the fix belongs in Blood and should be proposed upstream rather than patched privately in Oxide.

## Planned layers

Package names are provisional until the workspace is created.

| Layer | Responsibility |
| --- | --- |
| `oxide` | Small facade re-exporting the supported public API |
| `oxide.app` | App entry, state/runtime, lifecycle, sessions, commands/effects, window and environment contracts |
| `oxide.nav` | Routes, stacks, tabs, sheets, dialogs, deep links, and Back handling policy |
| `oxide.theme` | Design tokens, light/dark themes, typography, spacing, color, elevation, and motion tokens |
| `oxide.kit` | Buttons, fields, lists, navigation, overlays, feedback, and other reusable components |
| `oxide.platform` | Capability contracts and adapters for platform services |
| `oxide.test` | Deterministic headless app harness, fake services, frame stepping, snapshot and tree assertions |
| `tools/oxide` | Blood-written CLI for project creation, dev loop, testing, inspection, and packaging |

## Target matrix

All targets are designed in from the start; support lands behind the same app-facing API.

| Target | Host foundation | Status |
| --- | --- | --- |
| Android (arm64 first) | Blood UI runtime + Kotlin Activity/View host + JNI bridge | Active proving ground |
| iOS | Blood `ui.ios` + UIKit surface | Planned |
| macOS | Blood `ui` AppKit/Metal host | Planned |
| Windows | Blood `ui` Win32/D3D12 host | Planned |
| Linux | Blood `ui` Wayland/X11 host | Planned |
| Web (WebAssembly) | Blood `ui.web` WebGPU host | Planned |

Cross-platform requirements are treated as API constraints from day one:

- safe areas, cutouts, system bars, and IME/keyboard insets;
- touch, mouse, keyboard, focus, and virtual navigation (D-pad/TV remote);
- Back/escape policy, deep links, and state restoration/snapshots;
- adaptive layout for phones, tablets, foldables, and desktop windows;
- platform services with deterministic test replacements.

## Platform services

Oxide will model platform capabilities as explicit Blood service contracts, including:

- file system and document pickers;
- network and URL opening;
- clipboard (plain text, rich content, and images where the host supports it);
- sharing, notifications, badges, and haptics;
- secure credentials and preferences;
- lifecycle, background/foreground, and state snapshots;
- display metrics, insets, theme, locale, and accessibility settings;
- production cryptography/TLS via isolated, audited bindings or platform TLS (never Blood's unaudited crypto/TLS).

Apps declare what they need; tests inject in-memory or deterministic providers.

## Developer workflow

The intended loop is Blood-native and headless-friendly:

```sh
oxide new myapp          # scaffold a Blood app
oxide dev                # run with a fast edit/check loop
oxide test               # deterministic headless tests
oxide snap out.png       # render a frame without a device/display
oxide build --target android-arm64
```

These commands are a design target, not an existing CLI yet. The CLI itself will be written in Blood and will sit on top of Blood's existing toolchain.

## Proposed repository layout

```text
oxide/
├── README.md
├── AGENTS.md                    # contributor/agent working rules
├── LICENSE
├── NOTICE
├── .opencode/                   # repo-local Blood + graphify skills/plugins
├── graphify-out/                # maintained knowledge graph (tracked graph + report)
├── docs/                        # GitHub Pages source
│   ├── _config.yml
│   ├── index.md
│   ├── architecture.md
│   ├── roadmap.md
│   └── security.md
├── pkg/
│   ├── oxide/                   # facade
│   ├── oxide.app/
│   ├── oxide.nav/
│   ├── oxide.theme/
│   ├── oxide.kit/
│   ├── oxide.platform/
│   └── oxide.test/
├── hosts/
│   └── android/                 # Kotlin Android host (platform layer only)
├── examples/
│   └── hello/
├── apps/
│   └── gallery/                 # component + platform showcase
└── tools/
    └── oxide/                   # CLI written in Blood
```

This layout is a starting map, not a frozen contract.

## Roadmap

| Phase | Scope | State |
| --- | --- | --- |
| 0 — Foundations | Workspace/package layout, Blood revision pinning strategy, docs, facade, headless test skeleton | In progress |
| 1 — App core | `oxide.app` runtime/lifecycle, commands/effects, navigation, theme tokens, first components | Planned |
| 2 — Platform hosts | Harden Android (insets/IME/Back/lifecycle/snapshot/APK), validate desktop/web/iOS paths | Planned |
| 3 — Services & kit | Platform service contracts/adapters, component breadth, accessibility, adaptive layouts | Planned |
| 4 — Dev tools | `oxide` CLI, headless snapshots/tree dumps, packaging, examples/gallery | Planned |
| 5 — Public release | Stabilize public contracts, docs, license, CI, release process | Planned |

## Non-goals

- Replacing Blood's renderer, text engine, layout engine, or native host implementation.
- Adding a second language or a JavaScript/WebView app runtime.
- Shipping general Rust/Kotlin/Swift/JS application or framework code in this repository. Only the Kotlin Android host layer and isolated audited crypto/TLS Rust binding exceptions above are permitted.
- Compatibility with the archived Rune-based Oxide.
- Supporting arbitrary OS/compiler versions outside Blood's own supported targets.

## Relationship with Blood

Oxide tracks Blood's public `std` and `pkg/ui` APIs and pins the Blood revision it builds against. Because Blood is pre-alpha, an Oxide release may require a specific Blood revision; there is no compatibility promise before 1.0.

Oxide's job is to make Blood pleasant for full applications without hiding Blood. App state is ordinary Blood data, effects are explicit, and platform behavior remains inspectable.

## Security note

Blood's own cryptography and TLS are pre-alpha and **unaudited** (`std.crypto`, BLAKE3 in `std.hash`, `pkg/tls`, `pkg/http/tls`, JWT/BLS/KZG/secp256k1/Merkle packages). Oxide must not use them for production secrets or network security, and must not describe them as audited. Where production crypto/TLS is needed, Oxide will expose narrow, isolated bindings to established audited libraries (or use platform TLS) and document their audit status and limitations. See [Security](docs/security.md).

## Documentation

- Planned public site: [https://rileycalhoun.github.io/oxide/](https://rileycalhoun.github.io/oxide/)
- Source: [`docs/`](docs/) — maintained with the code and published by `.github/workflows/pages.yml` once the repository is public (GitHub Pages is unavailable on the current private-repo plan).
- Contributing/agent rules: [`AGENTS.md`](AGENTS.md).

## Status and license

Oxide is licensed under the [Apache License, Version 2.0](LICENSE); third-party and attribution notices live in [NOTICE](NOTICE). It remains private during pre-alpha development; a public release and contribution guide are planned, and there is no external support or compatibility commitment yet.

Blood itself is MIT-licensed; see the [Blood repository](https://github.com/anomalyco/blood).
