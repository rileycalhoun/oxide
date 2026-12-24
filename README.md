# Oxide

**A cross-platform app framework for [Blood](https://github.com/anomalyco/blood) — built on Blood's native UI.**

> **Status:** private pre-alpha. Nothing is published or API-stable yet.
> Oxide is licensed under the Apache License 2.0 (see [LICENSE](LICENSE) and [NOTICE](NOTICE)).
> Public documentation lives under [docs/](docs/) and is wired for GitHub Pages.

Oxide is the application layer above Blood's existing pkg/ui framework. Blood provides the native
retained UI engine — layout, text, GPU rendering, focus, motion, accessibility, virtual terminal
emulation (pkg/vt), terminal pane rendering (pkg/ui/terminal), and PTY services (pkg/pty). Oxide adds
what an application needs above that: an app runtime, deterministic headless testing, a terminal
application proving the path end to end, the Android Kotlin host layer, and Blood-native build and
packaging tooling.

## Principles

1. **Blood-first.** Framework, examples, terminal app, tests, and CLI tooling are Blood. Kotlin is
   used only for the thin Android platform host; minimal C/JNI host glue and vendored Blood Android
   host files live under hosts/android/. Isolated reviewed Rust bindings are allowed only for
   production cryptography/TLS; none are present in this slice.
2. **Built on pkg/ui, not a fork.** Oxide does not replace Blood's renderer, text shaper, layout
   engine, virtual terminal, terminal stack, or event loop. Terminal rendering and behavior come
   from pkg/vt, pkg/ui/terminal, and pkg/pty.
3. **Cross-platform by construction.** Shared app code stays platform-agnostic; hosts supply
   surfaces, insets, IME, Back, lifecycle, and input details.
4. **Effects over globals.** Platform access goes through Blood needs/fails/services/layers/provide.
   Clipboard, host title, IME cursor, and lifecycle effects are explicit in oxide.app and
   replaceable in tests.
5. **Testable and deterministic by default.** oxide.test steps frames through ui.Scene and any
   ui.engine.Backend with scripted input, element/rect lookup, and snapshot assertions.

## What exists now (terminal slice 1)

| Package | Path | Role |
| --- | --- | --- |
| oxide | pkg/oxide | Small facade re-exporting the supported single-window runtime entry |
| oxide.app | pkg/oxide.app | Runtime: App trait (draw/update/on_event), Cmds/effects, Host contract, Launch, native run loop over ui.Window/ui.Scene |
| oxide.test | pkg/oxide.test | Deterministic harness: frame stepping, scripted key/text/IME/pointer/wheel/resize/tick, element rect lookup, layout snapshots, recording backend |
| terminal | apps/terminal | Modern terminal app built on ui.terminal.PaneState, tabs, recursive split panes, palette, settings, configurable keybindings, shell integration, selection/copy/paste, search, IME |
| terminal.android | hosts/android | Android NativeActivity entry, vendored Blood Android C host, Kotlin Activity/View host, narrow JNI bridge |
| oxide.tool | tools/oxide | Blood-written CLI: test, build-android, build-mac, run-linux |

Workspace manifests pin Blood through package.lock (Blood v0.0.20 release packages; compiler
checked with blood 0.0.20). All new source files carry Apache-2.0 SPDX headers.

## Terminal app

The app in apps/terminal uses Blood's terminal stack directly (no duplicated terminal core):

- truecolor, 256/16-color, wide CJK, combining and emoji grapheme handling, scrollback, resize,
  synchronized output, DEC line sizes, Kitty graphics media sync, custom glyphs;
- local PTY shell via ui.terminal.LocalSession, password-prompt input suppression, mouse-aware
  keyboard encoding, soft keyboard/IME preedit/commit, bracketed paste;
- tabs and recursive horizontal/vertical split panes with directional focus, active pane highlight,
  focus/PTY bytes, close pane/tab, resize propagation;
- drag selection, copy/paste through host clipboard effects, find bar with search and navigation;
- shell integration staging for zsh/bash/fish (OSC 133 marks, OSC 7 and OSC 9;9 cwd, 1337 Copy),
  prompt-jump keybindings/actions;
- command palette, settings overlay, configurable keybindings and basic settings loaded from
  OXIDE_CONFIG or ~/.config/oxide/terminal.conf;
- polished dark/light theme, cursor, tab bar, palette and settings visual treatment using Blood's
  cell renderer and theme tokens.

Known gaps and upstream Blood blockers are recorded in [docs/terminal.md](docs/terminal.md).
Most notable: standard OSC 52 is not parsed by pinned Blood v0.0.20 (pass-through; dev Blood HEAD
has not yet wired it), and DEC Sixel decoding into the Kitty store exists on Blood dev HEAD but is
not in the v0.0.20 release packages; Sixel bytes are tolerated safely and the pinned gap is tested.

## Testing

~~~sh
blood check
blood test apps/terminal
~~~

The oxide.test suite covers headless frame snapshots, truecolor/wide/emoji rendering, keyboard and
IME input, PTY byte effects, resize, selection/copy/paste, find/search, tabs/splits/focus/close,
shell integration marks/cwd/clipboard, palette/settings/keybindings, Kitty graphics protocol, and a
ui.FakeShell runtime run without ui.WindowHost. Deterministic tests run on the host (Linux here) and
the same pure runtime is exported by the Android cdylib.

## Building and packaging

Blood CLI tool (built in Blood):

~~~sh
BLOOD_CC=clang blood build --dev oxide.tool.main -o build/oxide
./build/oxide test
./build/oxide build-android
./build/oxide build-mac          # requires macOS
~~~

See [docs/building.md](docs/building.md) for exact Android SDK/NDK/JDK/Kotlin environment
variables and artifact paths. The Android APK was built locally at
build/android/oxide-terminal-debug.apk (arm64-v8a, API 28+, Kotlin host + Blood cdylib, signed
with a debug keystore). macOS packaging emits build/mac/Oxide Terminal.app when run on macOS.

## Repository layout

~~~text
oxide/
├── workspace.blood              # members + workspace grants
├── package.lock                 # pinned Blood dependency revision
├── pkg/oxide/                   # facade
├── pkg/oxide.app/               # app runtime, commands/effects, host contract
├── pkg/oxide.test/              # deterministic headless harness
├── apps/terminal/               # terminal app + tests
├── hosts/android/               # Kotlin host, JNI/C bridge, vendored Blood Android host, manifest
├── tools/oxide/                 # Blood build/test/package CLI
├── docs/                        # GitHub Pages source
├── graphify-out/                # maintained knowledge graph
├── LICENSE
└── NOTICE
~~~

oxide.kit, oxide.theme, oxide.nav, oxide.platform, remote/SSH transport, and Windows/Linux/iOS/Web
hosts are intentionally out of scope for slice 1.

## Roadmap

| Phase | Scope | State |
| --- | --- | --- |
| 0 — Foundations | Workspace/package layout, pinned Blood revision, docs, facade, headless test skeleton | Done for terminal slice 1 |
| 1 — Terminal slice | oxide.app runtime, oxide.test harness, terminal app on Blood terminal stack, Kotlin Android host, Blood packaging CLI | Implemented; Android/macOS device verification remains |
| 2 — Broader hosts | iOS, Windows, Linux, Web/WASM hosts; Android device/emulator CI; macOS signed release | Planned |
| 3 — Services & kit | oxide.kit/theme/nav/platform contracts, component breadth | Planned |
| 4 — Dev tools | oxide new/dev/snap CLI, editor integration, packaging automation | Planned |
| 5 — Public release | Stable contracts, release process, license/NOTICE review | Planned |

## Upstream Blood changes and gaps

No changes were made inside the Blood checkout for this slice. package.lock pins Blood v0.0.20
release packages (commit aca318dd3399d2e5fd63f1c4ac201eb34419c615); the compiler used is Blood
0.0.20. Upstream work recommended from this slice:

1. pkg/vt: parse standard OSC 52 clipboard read/write and emit a clipboard event (currently
   pass-through in v0.0.20; iTerm2 OSC 1337 Copy and Kitty 5528/5522 events work).
2. pkg/vt/ui.terminal: include Sixel DCS decoding in the release packages (present on Blood dev
   HEAD 738ef2e, absent from pinned 0.0.20 package store); Oxide tolerates Sixel safely and tests
   the documented blocker.
3. Build: link dependency C sources for --target android-arm64 (pty.c was copied into
   hosts/android/android/host as documented local glue) and keep ANativeActivity_onCreate/JNI
   exports for cdylib targets (entry_shim.c retained for Blood 0.0.20).
4. Android host: native OS clipboard/IME commit and accessibility node projection in Blood's
   C host were stubbed in 0.0.20; Oxide's Kotlin host + JNI bridge now wire clipboard write/read,
   InputConnection IME preedit/commit, insets, and announcements, while full Android a11y node
   projection remains upstream/later work and device execution is unverified here.
5. Terminal pane serialization for cross-process snapshot restore is not exposed by PaneState;
   Android snapshots persist config only.

Local platform glue is limited to hosts/android/ (Kotlin host, JNI bridge, and vendored Blood
Android host files recorded in hosts/android/VENDORED.md).

## Security note

Blood's own cryptography and TLS are pre-alpha and **unaudited** (std.crypto, BLAKE3 in
std.hash, pkg/tls, pkg/tls.io, pkg/http/tls, pkg/jwt, pkg/bls, pkg/kzg, pkg/merkle,
pkg/secp256k1). Oxide does not use them in this slice (the terminal makes no network connections
and uses local PTY only). Production crypto/TLS will use isolated reviewed bindings or platform TLS
with audit-status documentation in NOTICE and docs/security.md. See [docs/security.md](docs/security.md).

## Documentation

- Public docs source: [docs/](docs/)
- Architecture: [docs/architecture.md](docs/architecture.md)
- Terminal app: [docs/terminal.md](docs/terminal.md)
- Android host: [docs/android-host.md](docs/android-host.md)
- Building and packaging: [docs/building.md](docs/building.md)
- Roadmap: [docs/roadmap.md](docs/roadmap.md)
- Security: [docs/security.md](docs/security.md)
- Contributing/agent rules: [AGENTS.md](AGENTS.md)

## Relationship with Blood

Oxide tracks Blood's public pkg/ui, pkg/vt, pkg/ui/terminal, and pkg/pty APIs and pins the Blood
release it builds against in package.lock. Because Blood is pre-alpha, an Oxide release may require
a specific Blood revision; there is no compatibility promise before 1.0.
