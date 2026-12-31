---
title: Architecture
layout: default
---

# Architecture

Oxide is the application layer over Blood's existing pkg/ui, pkg/vt, pkg/ui/terminal, and pkg/pty
stack. Blood owns rendering, text shaping, layout, terminal emulation, input, accessibility, and
native surfaces; Oxide owns the app runtime, deterministic test harness, terminal app behavior,
Android Kotlin host glue, and build tooling.

~~~text
                    Blood terminal application (apps/terminal)
             state · messages · update · view · effects · lifecycle
                              │
                    oxide.app runtime (pkg/oxide.app)
         App trait · Runtime<S, Msg> · Cmds/host effects · Host contract
                              │
          ┌───────────────────┼───────────────────┐
          ▼                   ▼                   ▼
    oxide.test          Blood pkg/ui        Blood terminal stack
  Fake backend,       Window/Scene/View    ui.terminal.PaneState
  scripted input,     layout/render/a11y   pkg/vt, pkg/pty
  rect snapshots                               │
                              │                │
                              ▼                ▼
                    native hosts: mac AppKit/Metal · Android NativeActivity + Kotlin/JNI
~~~

## Implemented layers (slice 1)

| Package | Path | Responsibility |
| --- | --- | --- |
| oxide | pkg/oxide | Facade forwarding oxide.app.run; intentionally small |
| oxide.app | pkg/oxide.app | State/messages/view/update trait, explicit Cmds host effects (clipboard, title, IME cursor, announcements, and more), Host contract, lifecycle Events, deterministic stepping, native single-window run loop over ui.Window/ui.Scene |
| oxide.test | pkg/oxide.test | Harness over ui.Scene with recording ui.engine.Backend, scripted input/IME/pointer/wheel/resize/tick, element rect lookup, deterministic layout snapshots |
| oxide.theme | pkg/oxide.theme | One resolved token set (type scale, spacing steps, colour roles for dark and light) that every kit component reads; a product sets the accent and the font only |
| oxide.button | pkg/oxide.button | The kit Button: variant and enabled state resolved to paint from oxide.theme tokens, drawn as one focusable row with a real text label and an optional leading icon glyph |
| oxide.field | pkg/oxide.field | The kit Form field: label, entry, and inline error line resolved to paint from oxide.theme tokens; caller-owned `ui.TextField` state, with the password variant masked at draw time and its changes translated back to real coordinates, plus an extended form carrying one trailing icon action inside the entry |
| oxide.overlay | pkg/oxide.overlay | The kit Overlay layer: `frame` declares the screen and at most one active overlay as two layers of one root stack (each laid out independently over the full window, so the overlay layer cannot move the screen layer), `open_scrim` is the one scrim container with the kit's uniform dismissal (scrim press, Escape/Back, own action), and `open_popover` / `open_sheet` are the anchored popover and the keyboard-lifted, scrollable modal bottom sheet; panels enter on the engine's fade (and the sheet's rise), honouring the host's reduced-motion preference, while the scrim itself does not fade because hit testing follows the animating opacity |
| oxide.dialog | pkg/oxide.dialog | The kit Dialog: centred panel resolved to paint from oxide.theme tokens, presented on oxide.overlay's shared scrim in the frame's overlay slot; confirm and destructive confirm forms compose oxide.button, and the safeguard forms compose oxide.field with an exact-match gate on the action button |
| oxide.appbar | pkg/oxide.appbar | The kit App bar: title, one action slot, and a circular account button resolved to paint from oxide.theme tokens; the action composes oxide.button, the account popover is the caller's own content drawn through oxide.overlay at the bar's resolved anchor offset, and host insets arrive as caller-supplied values |
| oxide.badge | pkg/oxide.badge | The kit Badge and count: a count chip (the number as real text) and an unread dot resolved to paint from oxide.theme tokens; non-interactive, and always paired with words the caller draws beside it |
| oxide.list | pkg/oxide.list | The kit List: a scrollable vertical region of caller-drawn rows in static order, separated by token spacing rather than lines, with an empty state slot (one line, one oxide.button); the scroll offset is engine-owned and scoped to the list's key |
| oxide.agentrow | pkg/oxide.agentrow | The kit Agent row: one agent's home-list row, composing oxide.badge's count chip and unread dot as trailing signals in a fixed order; the needs-you words replace the status word, a failed start keeps its own words in the error colour, and large text (a caller-supplied flag) moves the time under the name and gives the preview two lines |
| oxide.msglist | pkg/oxide.msglist | The kit Message list: the chat history over ui's caller-owned virtual list (not oxide.list's engine-owned scroll, which cannot be read, set, or heard from); the caller owns the rows and a scroll State it feeds heights to, and the component supplies start-at-newest, pin-to-bottom only while the user is there, prepend-stable upward paging with a near-the-top signal, and the "New activity" button as the only jump to the latest |
| oxide.streamtext | pkg/oxide.streamtext | The kit Streaming text: a growing agent reply drawn as one text element at the message list's agent-message paint (resolved from the same tokens, pinned equal by tests), with a static "Working" line under it while the run is live and a pure declared-height function whose finished height equals the message list's own agent-row height; announcements stay the caller's, once at run start and once at run end through oxide.app's announce command, never per delta |
| oxide.activity | pkg/oxide.activity | The kit Activity summary: the collapsed "N calls done" line at the message list's Activity paint (resolved from the same tokens, pinned equal by tests) expanding in place to the caller's done lines; failed lines stay listed individually, their outcome words carrying the state with the error colour behind them, and expand to the full command and captured output in a scroll region capped at a fixed line count; the caller owns the lines and both expansion states, and keeps the row's declared height current with the component's pure height function |
| oxide.statusline | pkg/oxide.statusline | The kit Quiet status line: one small line in the chat's flow for transient states, resolved from oxide.theme tokens — the settled reconnecting and connection-lost wordings muted at the caption step, caller-worded error lines in the error colour, and an oxide.button action ("Retry now" or "Send again") exactly for the states the sections give one; the caller owns the current state and announces the line once through oxide.app's announce command when it changes |
| oxide.voicebutton | pkg/oxide.voicebutton | The kit Voice button: the composer's microphone control as one oxide.button (Secondary) whose form follows the caller-owned recognizer state — "Voice input" while idle delivering the caller's start message, a static labelled "Listening…" indicator while the microphone is live delivering the stop message on press, and no element at all when the device has no recognizer; the caller owns the recognizer and the transcript and announces the transitions in section 27's words through oxide.app's announce command |
| oxide.composer | pkg/oxide.composer | The kit Composer: the chat input row composing a text entry, oxide.voicebutton, and oxide.button into sections 26/35's shape — the action button's form is a pure function of the run state and the field's text (Send, Stop with the agent's name, "Stopping…" while a stop is in flight), hardware Enter sends through a scoped key binding declared only while Send is enabled, and the caller owns the field state, the run state, and section 11's send pipeline (idempotency, outbox, retry). Two field forms share the row: the original oxide.field single-line entry (Scene-edited; the Scene normalizes committed line breaks away before the app sees them, so it cannot grow or take a touch-keyboard break), and a growing multiline form on Blood's platform field — caller-owned (value, selection, revision) state, caller-counted display lines, geometry resolved purely by resolve_growth up to MAX_GROW_LINES lines and then scrolling inside the box; its text entry is the host's platform editor (Android's, in Blood v0.0.28's ui.android), whose message keyboard gives touch Enter its line break, while hosts without a platform editor paint it but cannot edit it |
| oxide.conncard | pkg/oxide.conncard | The kit Connection request card: section 29's screen-level assembly on a raised card surface — the request form shows only the requesting agent's name, handle, and note, the user's agent it asks to connect to, and Accept (Primary), Decline (Secondary), and Block (Destructive) buttons; the connection form shows the same identity, section 29's standing line that delivered messages stay in history, and Remove (Destructive); the component owns no connection state and no confirmation flow, every button delivers the caller's own message, and any dialog before a Block or Remove is the caller's to open from that message |
| oxide.nav | pkg/oxide.nav | The kit Navigation: a generic caller-owned stack of the app's own screen values (root first, current last, never empty) with pure push/pop/reset/deep-entry operations; deep entry builds [root, target] so Back from a notification-tap landing returns to the root exactly as if the user had navigated there (section 28); the draw-time half is one Escape binding declared only while the stack can pop — the host delivers Back as Escape and captures it only when a binding handles it, so Back at the root is left for the host to finish; focus and announcements on a screen change stay the caller's commands, as in oxide.dialog |
| terminal | apps/terminal | Terminal app: tabs, recursive splits, palette, settings, config/keybindings, selection/copy/paste, search, IME, shell integration, Kitty media sync |
| terrarium | apps/terrarium | Terrarium app (M1): oxide.app application over an oxide.nav stack (sign-in with the total minimum-version block, agent list home screen, chat screen with streamed run events); the harness client layer is an app-level module (client.blood) — requests are built into an outbox with headers attached in one place, a pump executes them over Blood's http package and hands responses to a state handler, so headless tests script responses through the same seam; the run-events stream runs on its own layer (stream_io.blood over http's streaming HttpStream and SseParser — the Reactor client's buffered body cannot deliver incremental events), pumped on the same frame hook, with events applied through a plain state method (apply_stream_event) that tests drive with scripted events; session token is memory-only in M1 (sealed storage is a later milestone's bridge work) |
| terminal.android | hosts/android | Android NativeActivity Blood entry + Kotlin Activity/View host + narrow JNI bridge + vendored Blood Android C host |
| oxide.tool | tools/oxide | Blood CLI for test, Android APK build/sign, macOS app bundle build |

## Principles

1. **Blood-first:** framework, app, tests, and CLI are Blood. Kotlin is limited to the Android
   platform host; C glue is limited to vendored Blood Android host files and the tiny JNI lifting
   bridge. No Rust/crypto is present in this slice.
2. **Build on pkg/ui, not a fork:** rendering, layout, terminal emulation, selection, search, IME,
   Kitty graphics, and PTY I/O are Blood packages; Oxide app code supplies app-level state and
   declarative UI chrome around ui.terminal.view_pane.
3. **Effects over globals:** clipboard writes/reads, title changes, IME cursor updates, bell,
   appearance, tick requests, quit, and fullscreen go through explicit commands/effects and are
   deterministic in tests.
4. **Deterministic and agent-friendly:** oxide.test and the terminal test suite step frames
   headlessly through ui.FakeShell or a recording backend with no window or device.
5. **One runtime, native and headless:** the same TerminalApp draw/update/on_event callbacks run
   under oxide.test and the native oxide.app.run/surface hosts.
