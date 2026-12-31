# Oxide

**A cross-platform app framework for [Blood](https://github.com/anomalyco/blood) — built on Blood's native UI.**

> **Status:** public pre-alpha. The repository is public; nothing is published or API-stable yet.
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
   Clipboard, host title, IME cursor, screen-reader announcements, and lifecycle effects are
   explicit in oxide.app and replaceable in tests.
5. **Testable and deterministic by default.** oxide.test steps frames through ui.Scene and any
   ui.engine.Backend with scripted input, element/rect lookup, and snapshot assertions.

## What exists now (terminal slice 1)

| Package | Path | Role |
| --- | --- | --- |
| oxide | pkg/oxide | Small facade re-exporting the supported single-window runtime entry |
| oxide.app | pkg/oxide.app | Runtime: App trait (draw/update/on_event), Cmds/effects, Host contract, Launch, native run loop over ui.Window/ui.Scene |
| oxide.test | pkg/oxide.test | Deterministic harness: frame stepping, scripted key/text/IME/pointer/wheel/resize/tick, element rect lookup, layout snapshots, recording backend |
| oxide.theme | pkg/oxide.theme | Kit foundation (Phase 3, in progress): one resolved token set (type scale, spacing, colour roles) every kit component reads; products set accent and font only |
| oxide.button | pkg/oxide.button | Kit Button component: one labelled button (primary, secondary, destructive), optional leading icon glyph, hover/pressed feedback, muted disabled state that sends nothing, all geometry and colour from oxide.theme tokens |
| oxide.field | pkg/oxide.field | Kit Form field component: labelled single-line text entry with an inline error line, password variant with masked display, caller-owned `ui.TextField` state and change messages, all geometry and colour from oxide.theme tokens |
| oxide.overlay | pkg/oxide.overlay | Kit Overlay layer: the two-layer frame (screen and at most one active overlay as sibling layers of one root stack, so an overlay can never reflow the page beneath it), the shared scrim container with the kit's one dismissal pattern (scrim press, Escape/Back, or the overlay's own action), an anchored popover, and a modal bottom sheet that lifts over the keyboard on the caller's bottom inset and scrolls tall content; oxide.dialog and the oxide.appbar menu are built on it |
| oxide.dialog | pkg/oxide.dialog | Kit Dialog component: modal confirm and destructive confirm with Cancel always present, plus safeguard forms whose action stays disabled until a typed entry matches exactly (agent name; password re-entry plus account name), presented on oxide.overlay's shared scrim, all geometry and colour from oxide.theme tokens |
| oxide.appbar | pkg/oxide.appbar | Kit App bar component: title in the title step, one primary action slot as an oxide.button (never a pill), and one overflow menu (an oxide.overlay popover anchored beneath the bar) whose items are caller-supplied label/message pairs, with caller-supplied host insets respected, all geometry and colour from oxide.theme tokens |
| oxide.badge | pkg/oxide.badge | Kit Badge and count component: a small count chip carrying the number as real text (the agent row's unsent count) and a filled unread dot, non-interactive and never the only carrier of meaning, all paint from oxide.theme tokens |
| oxide.list | pkg/oxide.list | Kit List component: a scrollable vertical list of caller-drawn rows in static order, separated by token spacing rather than lines, plus an empty state slot (one line, one button), all geometry and colour from oxide.theme tokens |
| oxide.agentrow | pkg/oxide.agentrow | Kit Agent row component: the home list's row for one agent — name (weight 500 while unread), status word or the needs-you words in its place, one-line preview, short relative time, and the unsent count and unread dot as trailing signals in a fixed order; the whole row is one press target, with a caller-supplied large-text arrangement |
| oxide.msglist | pkg/oxide.msglist | Kit Message list component: the chat history — caller-owned scroll state over ui's virtual list, starting at the newest message, pinning to the bottom only while the user is there, paging older messages in at the top without moving the screen, and the "New activity" button as the only jump to the latest; rows are caller-drawn in five kinds (user, agent, activity, error, stopped) with per-kind paint from oxide.theme tokens |
| oxide.streamtext | pkg/oxide.streamtext | Kit Streaming text component: one agent reply that grows in place as deltas arrive — a single text element at the message list's agent-message paint whose identity never changes between streaming and finished, a static "Working" word under it while the run is live (no blinking cursor, no animation), and the declared-height arithmetic the message list needs, all from oxide.theme tokens |
| oxide.activity | pkg/oxide.activity | Kit Activity summary component: one muted "N calls done" line in the reply's space that expands in place to the caller's done lines, with failed lines listed individually (outcome words in the line, the error colour behind them) expanding to the full command and captured output in a capped, scrollable region, all from oxide.theme tokens |
| oxide.statusline | pkg/oxide.statusline | Kit Quiet status line component: one small line inside the chat for transient states — "Reconnecting…", "Connection lost — still trying" with a "Retry now" action, and caller-worded error lines with a "Send again" action where it makes sense; never a pop-up, never a toast, never blocking, all from oxide.theme tokens |
| oxide.voicebutton | pkg/oxide.voicebutton | Kit Voice button component: the composer's microphone control — "Voice input" while idle, a labelled "Listening…" stop control while the recognizer is live, and nothing at all on a device with no recognizer; built on oxide.button, caller owns the recognizer and the transcript |
| oxide.composer | pkg/oxide.composer | Kit Composer component: the chat input row — a text entry (oxide.field single-line, or the growing platform-edited multiline form capped at MAX_GROW_LINES display lines, then scrolling inside itself), the voice button, and one morphing action button that is Send, Stop ("Stop [agent name]'s run") while the field is empty during a run, and "Stopping…" while a stop is in flight; hardware Enter sends; caller owns the field state, the run flags, and the send pipeline |
| oxide.conncard | pkg/oxide.conncard | Kit Connection request card component: section 29's card in two forms — a pending request showing only the requesting agent's name, handle, and note, the user's agent it asks to connect to, and Accept, Decline, and Block buttons; and an existing connection with the standing line "Messages you already have stay in this agent's history." and Remove; every action delivers the caller's own message, caller owns the connection state |
| oxide.nav | pkg/oxide.nav | Kit Navigation component: a caller-owned screen stack over the single-window runtime — push, pop (a no-op at the root), reset, and deep entry that lands on a named screen over the root (a push tap opens one agent's session, section 28); host Back is bound only while the stack can pop, so Back at the root stays the host's; nav owns no content, screens are the app's own values |
| terminal | apps/terminal | Modern terminal app built on ui.terminal.PaneState, tabs, recursive split panes, palette, settings, configurable keybindings, shell integration, selection/copy/paste, search, IME |
| terrarium | apps/terrarium | Terrarium app (M1): the named-agent client for the Terrarium harness — an oxide.app application over an oxide.nav stack with sign-in (login and invite-only account creation, the total minimum-version block), the agent list home screen (oxide.appbar with its account popover and sign-out, oxide.list of oxide.agentrow rows, the hire bottom sheet), the chat screen (oxide.msglist history with cursor paging, oxide.streamtext live replies, oxide.activity rows, the multiline oxide.composer with its Stop morph, oxide.statusline for connection and send states), and an app-level harness client layer (client.blood) modelling the API contract's requests, cursor pagination, flags, and closed error-code behaviour over Blood's http package, testable headlessly through a scripted-response seam; run events stream over a dedicated SSE layer (stream_io.blood, on http's HttpStream/SseParser) pumped outside update and applied through a state method, with per-run durable cursors, Last-Event-ID reconnects, sequence dedupe and gap refetch, and the section 11 backoff ladder; the Android build (hosts/android/terrarium) embeds it in a BloodView host so the composer uses Blood's native platform editor |
| terrarium.android | hosts/android/terrarium | Terrarium app's Android entry: BloodView (View mode) embedding of the vendored host with the native-editor bridge for the multiline composer; builds build/android/oxide-terrarium-debug.apk via build-android-terrarium |
| terminal.android | hosts/android | Android NativeActivity entry, vendored Blood Android C host, Kotlin Activity/View host, narrow JNI bridge |
| oxide.tool | tools/oxide | Blood-written CLI: test, build-android, build-android-terrarium, build-mac, run-linux |

Workspace manifests pin Blood through package.lock and workspace.blood (Blood v0.0.28 release
packages; compiler checked with blood 0.0.28). All new source files carry Apache-2.0 SPDX headers.

## Terminal app

The app in apps/terminal uses Blood's terminal stack directly (no duplicated terminal core):

- truecolor, 256/16-color, wide CJK, combining and emoji grapheme handling, scrollback, resize,
  synchronized output, DEC line sizes, Kitty graphics media sync, custom glyphs;
- local PTY shell via ui.terminal.LocalSession, password-prompt input suppression, mouse-aware
  keyboard encoding, soft keyboard/IME preedit/commit, bracketed paste;
- tabs and recursive horizontal/vertical split panes with fixed 50/50 splits (divider dragging not
  yet implemented), directional focus, active pane highlight, focus/PTY bytes, close pane/tab,
  resize propagation;
- drag selection, copy/paste through host clipboard effects, find bar with search and navigation;
- shell integration staging for zsh/bash/fish (OSC 133 marks, OSC 7 and OSC 9;9 cwd, 1337 Copy),
  prompt-jump keybindings/actions;
- command palette, settings overlay, configurable keybindings and basic settings loaded from
  OXIDE_CONFIG or ~/.config/oxide/terminal.conf (appearance/font/cursor changes apply live;
  scrollback and shell integration apply to new panes/new sessions);
- polished dark/light theme, cursor, responsive mobile top bar/session selector (single-line
  clipped labels, 48dp targets), overflow menu, bottom-anchored palette/settings sheets and
  inset-safe layouts;
- default 15pt typography with cell widths measured through the same device-pixel geometry as
  Android's text atlas; new panes are seeded with current metrics;
- native Android status bar restored (no fullscreen theme) with toolbar/content kept below the
  safe drawing area for system bars, display cutouts and IME insets;
- Android accessory-key bar overlaid above the IME (Esc/Tab/Ctrl/Alt/arrows/navigation/symbols,
  modifier latch/lock, repeat keys, collapsing to a Keys chip), with 48dp touch targets and a 48dp
  bottom reserve only while expanded.

Known gaps and upstream Blood blockers are recorded in [docs/terminal.md](docs/terminal.md).
Most notable: OSC 52 system-clipboard copy is handled by Blood v0.0.23 (clipboard read queries
are not answered yet), while DEC Sixel decoding into the Kitty store is included and tested. On
Android, settings load from the Activity saved-state snapshot rather than the config file, and
config-file keybinding overrides are not available yet.

## Testing

~~~sh
blood check
blood test apps/terminal
~~~

The oxide.test suite covers headless frame snapshots, truecolor/wide/emoji rendering, keyboard and
IME input, PTY byte effects, resize, selection/copy/paste, find/search, tabs/splits/focus/close,
shell integration marks/cwd/clipboard, palette/settings/keybindings, Kitty graphics protocol, and a
ui.FakeShell runtime run without ui.WindowHost, plus narrow/keyboard-inset responsive layout,
cutout/status-bar safe-area toolbar placement, bottom-anchored palette/settings/overflow sheets,
mobile session selector, per-pane metric initialization, palette composition ownership,
selection visibility and overflow-menu coverage. Deterministic tests run on the host (Linux here)
and the same pure runtime is exported by the Android cdylib.

## Building and packaging

Blood CLI tool (built in Blood; workspace.blood pins toolchain 0.0.28):

~~~sh
blood toolchain install 0.0.28     # once per machine (auto-installs from the pin)
BLOOD_CC="${BLOOD_CC:-clang}" blood build --dev oxide.tool.main -o build/oxide
./build/oxide test
./build/oxide build-android
./build/oxide build-mac          # requires macOS
~~~

See [docs/building.md](docs/building.md) for exact Android SDK/NDK/JDK/Kotlin environment
variables and artifact paths. The Android APK was built locally at
build/android/oxide-terminal-debug.apk (arm64-v8a, API 28+, Kotlin host + Blood cdylib,
debug-signed with build/android/debug.keystore and a debuggable manifest; --release currently
only toggles Blood optimized vs --dev build mode). macOS packaging emits build/mac/Oxide
Terminal.app when run on macOS.

## Repository layout

~~~text
oxide/
├── workspace.blood              # members + workspace grants
├── package.lock                 # pinned Blood dependency revision
├── pkg/oxide/                   # facade
├── pkg/oxide.app/               # app runtime, commands/effects, host contract
├── pkg/oxide.test/              # deterministic headless harness
├── apps/terminal/               # terminal app + tests
├── apps/terrarium/              # Terrarium app (M1) + tests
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
| 1 — Terminal slice | oxide.app runtime, oxide.test harness, terminal app on Blood terminal stack, Kotlin Android host, Blood packaging CLI | Implemented; Android runtime smoke-tested on x86_64 emulator; physical-device/arm64 and macOS verification remain |
| 2 — Broader hosts | iOS, Windows, Linux, Web/WASM hosts; Android device/emulator CI; macOS signed release | Planned |
| 3 — Services & kit | oxide.kit/theme/nav/platform contracts, component breadth | In progress: oxide.theme, oxide.button, oxide.field, oxide.dialog, oxide.appbar, oxide.badge, oxide.list, oxide.agentrow, oxide.msglist, oxide.streamtext, oxide.activity, oxide.statusline, oxide.voicebutton, oxide.composer, oxide.conncard, oxide.overlay, and oxide.nav landed, plus the oxide.app announce host effect; the Terrarium component set is complete |
| 4 — Dev tools | oxide new/dev/snap CLI, editor integration, packaging automation | Planned |
| 5 — Public release | Stable contracts, release process, license/NOTICE review | Planned |

## Upstream Blood changes and gaps

No changes were made inside the Blood checkout for this slice. package.lock pins Blood v0.0.23
release packages (commit f3fc22cb0beab5bef698feaf274a7d472deb61af) and workspace.blood pins
compiler toolchain 0.0.23. DEC Sixel decoding into the Kitty store is included and covered by the
terminal tests. The vendored Android host files under hosts/android/ are still the v0.0.22 copies
recorded in hosts/android/VENDORED.md; re-vendoring from v0.0.23 and an Android rebuild/device
check remain. Remaining upstream notes from this slice:

1. OSC 52: Blood v0.0.23 decodes standard OSC 52 system-clipboard writes into PaneAction.CopyText
   (covered by the terminal tests); OSC 52 clipboard read/paste queries still surface as
   PaneAction.OscExt and the app does not answer them yet.
2. Build: link dependency C sources for --target android-arm64 (pty.c is vendored into
   hosts/android/android/host as documented local glue) and simplify the local
   ANativeActivity_onCreate shim when the vendored host layout allows it.
3. Android host: the vendored host is from v0.0.22, which adds an optional Java
   BloodView/BloodEditor/BloodAccessibility path and new host ABI for fonts/images; this slice
   vendors that NativeActivity C host and retains Kotlin NativeActivity/JNI glue for IME, insets
   and clipboard. Full accessibility node projection and the new gesture/font/image host paths
   are not yet wired in this slice, and device execution is unverified here.
4. Terminal pane serialization for cross-process snapshot restore is not exposed by PaneState;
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
