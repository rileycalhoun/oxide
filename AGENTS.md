# AGENTS.md — Oxide

Oxide is a cross-platform application framework for Blood, built on Blood's
existing `pkg/ui` engine. This repository is private pre-alpha and is planned to
become open source under Apache-2.0. Agents working here should leave the repo
in a state another engineer can pick up without archaeology.

## Orientation

- Read `README.md` first, then the relevant page under `docs/`.
- Blood compiler/repository checkout in this workspace: `../blood` (run from the
  workspace root). Read `.opencode/skills/blood/SKILL.md` (copied from Blood) before
  writing Blood code; load the `blood` agent skill when available.
- Blood commands: `blood guide`, `blood map`, `blood show`,
  `blood check`, `blood test`, `blood lint`, `blood build`.
- Current repo state: terminal slice 1 is implemented under `pkg/oxide`,
  `pkg/oxide.app`, `pkg/oxide.test`, `apps/terminal`, `hosts/android`, and
  `tools/oxide`. Run `BLOOD_CC=clang blood check` and
  `blood test apps/terminal`; build the Blood CLI with
  `blood build --dev oxide.tool.main -o build/oxide` and use
  `./build/oxide build-android` / `build-mac`. Keep README/docs/roadmap current
  when behavior, APIs, commands, or gaps change.
- For Android work, `../blood-android-app` is the reference proving-ground app;
  slice 1 vendors Blood v0.0.22 Android host files under `hosts/android/` per
  `pkg/ui/android/README.md` and records local glue in `hosts/android/VENDORED.md`.
  Workspace packages and toolchain are pinned to Blood v0.0.28 while those vendored host
  files remain the v0.0.22 copies; re-vendor and verify on Android when updating them.
  Push missing Blood capabilities upstream instead of forking terminal core.

## Core invariants

- **Blood-first.** Framework, examples, and tooling are written in Blood. Do
  not add Rust, Kotlin, Swift, JavaScript, or C application/framework code.
- **Three narrow exceptions only:**
  1. **Kotlin for the Android host layer.** Android's Activity/View lifecycle,
     surfaces, input/IME, accessibility, clipboard, intents, pickers, haptics,
     and permissions live in a thin Kotlin host under `hosts/android/`. Kotlin
     must not contain app state, layout, rendering, navigation, theming, or
     business logic. See **Android host (Kotlin)** below and
     `docs/android-host.md`.
  2. Minimal platform configuration or host glue required by Blood's existing
     native hosts on other platforms (for example an Android manifest, a small
     JNI/C bridge for `ANativeWindow`/callbacks, or a host entry shim). Keep it
     thin, documented, and isolated.
  3. Isolated, reviewed Rust FFI bindings for **audited** cryptography/TLS or
     other security-critical native libraries when Blood's own implementation
     is not production-ready. See **Security and crypto/TLS** below.
- **Build on `pkg/ui`, not a fork.** Oxide owns app-level APIs: runtime,
  lifecycle, navigation, themes, components, services, testing, and tooling.
  It does not reimplement Blood's renderer, text shaping, layout engine, or
  native event loop.
- **No private Blood internals.** Use public Blood APIs. If an app needs a
  missing hook (for example an editor-budget helper or explicit FFI target
  section), propose and implement it upstream in Blood rather than patching a
  vendored copy here.
- **Effects over globals.** Platform access goes through Blood `needs` /
  `fails` / services / layers / `provide`. Services must be replaceable in
  tests.
- **Cross-platform by construction.** Every public API must work for Android,
  iOS, macOS, Windows, Linux, and Web/WASM. Do not bake desktop-only or
  Android-only assumptions into shared APIs. Hosts provide safe areas, insets,
  IME, Back, lifecycle, and input details.
- **Deterministic headless testing.** Prefer Blood's headless UI/test hooks so
  apps can render frames, inspect element trees, script input, and run
  without a display or device.
- **Apache-2.0.** Keep `LICENSE` intact. Add source-file SPDX headers when code
  is written:
  `// SPDX-License-Identifier: Apache-2.0` plus a copyright line
  (`// Copyright 2026 Riley Calhoun`), using the comment syntax of the file
  type. Do not paste the full license into every file.
- **NOTICE discipline.** Update `NOTICE` when adding third-party code, assets,
  or Rust/FFI bindings that carry attribution or NOTICE requirements. Never use
  `NOTICE` to add restrictions to the Apache-2.0 license.

## Android host (Kotlin)

Oxide deliberately uses Kotlin for the Android platform host because Kotlin and
Java are Android's official languages and Kotlin is Google's recommended
language for Android apps. Keep the boundary strict:

- Put Kotlin host sources under `hosts/android/` and keep them focused on
  Android framework integration only.
- Communicate with Blood through a narrow JNI/C ABI bridge. Validate handles,
  thread affinity, and lifecycle transitions at that boundary.
- Do not put Blood app/framework logic, layout, styles, navigation, or domain
  code in Kotlin.
- Any minimal C/JNI helper needed for Android-native entry points
  (`ANativeWindow`, callbacks, `JNI_OnLoad`) must stay tiny and documented.
- Keep AndroidX/third-party Kotlin dependencies out unless reviewed and recorded
  in `NOTICE`.
- Update `docs/android-host.md` whenever the host boundary changes.
- One deliberately accepted Android-host-only UI exception: the IME accessory key
  bar (Keys/latch/lock input chrome) is implemented in Kotlin because
  NativeActivity's surface prevents compositing decor views above the terminal.
  It is limited to Android platform host integration; terminal and app business
  logic remain out of Kotlin.

## Security and crypto/TLS

Blood's own cryptography and TLS are **early pre-alpha and unaudited**
(`std.crypto`, BLAKE3 in `std.hash`, `pkg/tls`, `pkg/tls.io`, `pkg/http/tls`,
JWT/BLS/KZG/secp256k1/Merkle packages). Never use them for production secrets
or production network security, and never describe them as audited.

When Oxide needs production-grade cryptography or TLS:

- Expose a narrow, explicitly documented Blood service boundary backed by an
  established, audited Rust crate/library. Keep the binding code isolated from
  application/framework logic.
- Pin exact dependency versions and lockfiles. Track advisories and update
  reviewed dependencies promptly.
- Record the dependency, license, audit status, and known limitations in
  `NOTICE`, `docs/security.md`, and the relevant API docs.
- Do not claim the underlying library or binding is audited unless an
  independent audit says so. Keep the warning visible in docs and API notes.
- Prefer platform TLS termination or an audited native library where that is
  simpler than adding a new binding.
- Never hand-roll cryptography in Blood or native glue.

## Documentation and GitHub Pages

**Docs are part of the change, not follow-up work.**

- `docs/` is the source for the public GitHub Pages site. Maintain it actively
  alongside the code so it is publishable the day the repository opens.
- Update `README.md`, `docs/`, `AGENTS.md`, and examples in the **same change**
  whenever behavior, public APIs, CLI commands, architecture, security posture,
  or the roadmap changes. If a command or code snippet appears in docs, it must
  match the code or be clearly labeled as planned.
- Keep the Pages landing page (`docs/index.md`) current, and maintain the
  architecture, roadmap, and security pages linked from it. Add pages for new
  user-facing subsystems as they land.
- GitHub Pages is configured to deploy from `docs/` through
  `.github/workflows/pages.yml` on `main` once the repository is public.
  (Private repositories on the current plan cannot enable Pages; when opening
  the repo, set **Settings → Pages → Source: GitHub Actions**.) The workflow
  intentionally skips while the repository is private.
- Do not let documentation drift: remove stale claims, update diagrams/tables,
  and fix broken links in the same change. Review `docs/` before every release
  or public-status change.
- Keep `README.md` as the concise repository overview; put deeper or
  user-facing pages in `docs/`. Avoid duplicating content unnecessarily; if
  sections overlap, update both together.

## graphify

This repository has a knowledge graph at `graphify-out/graph.json` and uses the
repo-local graphify skill/plugin under `.opencode/`. The OpenCode `graphify-oxide`
MCP server reads `graphify-out/graph.json`.

- Before a codebase/architecture question, use graphify first:
  `graphify query "<question>"`, or terse lookups (`graphify def NAME`,
  `graphify outline FILE`, `graphify path A B`, `graphify explain X`).
- After adding or changing repository content, run `graphify update .` to keep
  the graph current (AST-only, no API cost), then commit
  `graphify-out/graph.json` and `graphify-out/GRAPH_REPORT.md`.
- `graphify-out/graph.json` is expected to be a large whole-file diff on each
  rebuild; do not flag it as churn or skip the rebuild.
- The `.opencode/plugins/graphify.js` gate blocks raw read/search tool calls in
  this repo until a graphify lookup is run; that is expected.

## Working rules

- Follow Blood's own style and validation rules: `blood check` and
  `blood test` (and `blood lint` when configured) after edits. Use
  `blood guide` / `blood show` rather than guessing Blood syntax.
- Prefer small, focused changes. Keep `main` clean and buildable; use
  branches/worktrees for larger work per workspace rules.
- Do not commit secrets, credentials, local `.blood/` caches, build outputs,
  keystores, or machine-specific absolute paths.
- Do not rewrite published history or force-push `main`.
- When a platform quirk needs a workaround, put the reason in a short comment
  and, when it is a real Blood gap, file/note an upstream fix instead of
  silently carrying a private patch.
- When adding package layout or public APIs, update the README roadmap/status
  and `docs/architecture.md` in the same change.

## Definition of done

- [ ] Implementation is in Blood (unless covered by the narrow exceptions).
- [ ] `blood check` / `blood test` (and lint if present) pass.
- [ ] Tests cover new branching/behavior and failure paths where practical.
- [ ] Public APIs/CLI/behavior are documented in `README.md` and/or `docs/`.
- [ ] `docs/index.md` and relevant Pages pages are updated; links are valid.
- [ ] SPDX headers are present on new source files.
- [ ] `LICENSE`/`NOTICE` obligations are satisfied (updates recorded if needed).
- [ ] No secrets or machine-local paths are committed.
