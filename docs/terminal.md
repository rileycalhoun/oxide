---
title: Terminal slice 1
layout: default
---

# Terminal slice 1

## Android mobile controls

- Top bar: single-line clipped session labels with centered 48dp pill buttons; narrow layouts use
  a compact session selector ('<', 'N/M title', '>', '+', 'Cmd', 'More') while wide layouts show
  numbered session pills with titles and stronger inactive contrast. The toolbar and content sit
  below safe top/side insets for status bars, cutouts and navigation bars.
- Command palette: bottom-anchored responsive sheet that repositions above the IME and drops to
  the bottom when the keyboard dismisses; visually distinct search field, live composition
  preview, centered Close/Clear buttons, left-aligned 48dp rows, result counter, and a sliding
  visible window that keeps the selected command inside the card. Unknown hints are hidden off
  macOS. Settings and More sheets share bottom anchoring and safe-area padding.
- Accessory key bar: horizontally scrollable Esc/Tab/Ctrl/Alt/arrows/Home/End/PgUp/PgDn/Ins/Del,
  Ctrl+C/Ctrl+D and symbols, hosted in a non-focusable attached panel window above the IME with
  latch/lock modifiers, repeat on navigation keys, preserved IME focus, and collapse to a Keys
  chip.
- Back first dismisses the visible soft keyboard; once dismissed, Back closes an open overlay
  before becoming terminal Escape.
- Terminal metrics refresh from Android font metrics/density using the renderer's device-pixel
  measurement geometry; new panes inherit current metrics. Default font size is 15pt and can be
  changed in Settings. Overlay padding and bottom anchoring respect system bars/cutout/IME insets.

apps/terminal is the first end-to-end Oxide app. It runs on Blood's terminal stack
(pkg/vt, pkg/ui/terminal, pkg/pty) and uses oxide.app for state, messages, view, effects, and
lifecycle. It does not fork or duplicate terminal emulation/rendering.

## Implemented behavior

- **Core terminal:** truecolor RGB and 256/16-color SGR, wide CJK, combining/emoji grapheme cells,
  scrollback, resize reflow, alternate screen, synchronized output hold, DEC line sizes, cursor
  shapes/blink, bracketed paste, mouse tracking/key encoding, password-prompt suppression.
- **Input:** hardware/desktop keys via raw ui input routed to PaneState key encoding; text/IME
  commit and preedit composition; soft keyboard/IME cursor updates through host effects;
  pointer down/up/move with multi-click selection, drag selection, wheel scroll, touch/pointer
  routing through the root input handler.
- **Selection/clipboard/search:** selection copy (Cmd+C on macOS / Ctrl+Shift+C elsewhere via
  PaneState shortcuts or palette), paste through host clipboard effect and PaneState safe-paste
  policy, find bar with query, case toggle, next/previous and match highlights via PaneState overlay.
- **Tabs and splits:** tabs, recursive binary horizontal/vertical split tree with fixed 50/50
  splits (divider dragging not yet implemented), active pane focus, directional focus actions,
  close pane/tab, PTY resize propagation, window title sync from pane title/cwd.
- **Shell integration:** stages zsh/bash/fish integration scripts and env wrappers; handles
  OSC 133 prompt/command marks and prompt-jump actions, OSC 7 and OSC 9;9 cwd updates, and
  iTerm2 OSC 1337 Copy clipboard writes. Root command bar surfaces cwd/title through host title.
- **Command palette and settings:** Cmd+K / Ctrl+K palette with fuzzy-ish substring filter and
  execute actions; Cmd+, settings overlay toggles theme, font size, scrollback cycle, shell
  integration, copy-on-select, cursor blink; appearance/font/cursor changes apply live, while
  scrollback and shell integration changes apply to new panes/new sessions only; config file
  parser supports appearance, font_size, scrollback, toggles, and bind.<action>=<chord>
  keybinding overrides. Defaults cover new tab,
  close pane, split right/down, focus direction, next/prev/select tab, palette, settings, find,
  font size, prompt jumps, clear scrollback, quit.
- **Theming/visuals:** Blood dark/light terminal palettes, native Android status bar, themed top
  bar with active accent, scrollable session selector and control pills, divider backgrounds,
  rounded bottom-anchored palette/settings/overflow sheets with overlay scrim, scrollbar thumb,
  cursor styling from ui.terminal renderer, Flyweight-less simple chrome.
- **Kitty graphics:** direct Kitty image commands decode into PaneState media; on_frame_io uploads
  pending media via PaneState.sync_gpu_media(mut sh) and pane renderer draws placements. Kitty
  Unicode placeholders/custom glyphs are handled by the Blood stack.

## Keyboard defaults

| Action | Chord |
| --- | --- |
| New tab | cmd+t |
| Close pane | cmd+w |
| Split right | cmd+d |
| Split down | cmd+shift+d |
| Focus pane left/right/up/down | cmd+alt+arrows or cmd+alt+h/j/k/l |
| Next/previous tab | cmd+shift+] / cmd+shift+[ |
| Select tab | cmd+1..9 |
| Command palette | cmd+k |
| Settings | cmd+, |
| Find | cmd+f |
| Previous/next prompt mark | cmd+shift+up / cmd+shift+down |
| Font increase/decrease/reset | cmd+= / cmd+- / cmd+0 |
| Quit | cmd+q |

On Linux/Windows hosts Blood maps the primary Ctrl key to the cmd bit, so cmd+... chords work
there too; PaneState receives platform-correct Ctrl/Super mapping (Ctrl+C stays SIGINT on
non-macOS while Cmd+C copies on macOS).

## Configuration

Config path: $OXIDE_CONFIG if set, else $HOME/.config/oxide/terminal.conf.

~~~text
appearance = dark            # dark | light
font_size = 13
scrollback = 10000
shell_integration = true
copy_on_select = false
cursor_blink = true
bind.open_palette = cmd+;
bind.split_right = cmd+d
~~~

Interactive settings/keybinding changes mark the config dirty and are persisted to the same path
on the next native frame (direct write, no atomic replace). Appearance, font, and cursor changes
apply live; scrollback and shell integration apply to new panes and new sessions only. Unknown
keys/malformed values are ignored. On Android, settings are loaded from the Activity saved-state
snapshot rather than reading OXIDE_CONFIG or ~/.config/oxide/terminal.conf, and bind.<action>
keybinding overrides from the config file are not available on Android yet. Supported bind
actions include the action names from the palette and settings (new_tab, close_pane,
split_right, split_down, focus_left/right/up/down,
next_tab, prev_tab, prev_prompt, next_prompt, open_palette, open_settings, find, toggle_theme,
font_increase/decrease/reset, clear_scrollback, toggle_shell_integration, toggle_copy_on_select,
toggle_cursor_blink, cycle_scrollback, quit).

## Upstream Blood gaps recorded for this slice

Pinned Blood release packages (v0.0.23, package.lock commit f3fc22cb0beab5bef698feaf274a7d472deb61af):

1. **OSC 52 clipboard read queries are not answered.** Blood v0.0.23 decodes standard OSC 52
   system-clipboard writes into `PaneAction.CopyText` (covered by the terminal tests), while
   clipboard read/paste queries surface as `PaneAction.OscExt` and the app does not answer them
   yet. The app also supports iTerm2 OSC 1337 Copy and Kitty 5522 extended clipboard events when
   forwarded.
   The vendored Android host files remain the Blood v0.0.22 copies recorded in
   `hosts/android/VENDORED.md`; re-vendor from v0.0.23 before the next Android build verification.
2. **Terminal pane serialization/persistence.** PaneState does not expose a scrollback/screen
   serializer; Android snapshot persistence saves terminal config only (theme/font/scrollback/
   toggles), not live pane contents.
3. **Android host gaps:** clipboard writes/reads are wired through the runtime Host effects ->
   C bridge (oxide_android_clipboard_write/read) -> Kotlin host ClipboardManager helpers, and
   accessibility announcements go through the JNI bridge to the Kotlin decor view. The vendored
   Blood v0.0.22 Android C host includes additions such as font/image host hooks and an
   optional BloodView Java path, but this slice keeps its Kotlin NativeActivity host; full Android
   accessibility node projection from ui.android remains a stub in that NativeActivity path, and
   device execution of clipboard/IME/a11y/soft-keyboard paths is still unverified in this
   environment (no arm64 device/KVM; see docs/android-host.md). Android loads terminal settings
   from the Activity saved-state snapshot, not the config file, and config-file keybinding
   overrides are not available there yet.
