---
title: Oxide
layout: default
---

# Oxide

**A cross-platform app framework for [Blood](https://github.com/anomalyco/blood) — built on Blood's native UI.**

> **Status:** private pre-alpha. Nothing is published or API-stable yet.
> Oxide is licensed under the [Apache License 2.0](https://github.com/rileycalhoun/oxide/blob/main/LICENSE);
> public release and contribution terms are TBD.

Oxide is the application layer above Blood's existing pkg/ui framework. The first end-to-end slice
is a complete terminal application for Android and macOS built directly on Blood's virtual
terminal, terminal pane renderer, PTY, and native UI host.

## Explore

- [Architecture](architecture.html) — how Oxide sits on Blood's pkg/ui and terminal stack
- [Terminal slice 1](terminal.html) — features, keybindings, config, shell integration, known gaps
- [Android host](android-host.html) — Kotlin Activity/View host, JNI bridge, surface handoff
- [Building and packaging](building.html) — Blood CLI, macOS app bundle, Android APK
- [Roadmap](roadmap.html) — phased plan and what remains
- [Security](security.html) — crypto/TLS posture and audited-binding policy
- [Repository README](https://github.com/rileycalhoun/oxide#readme)
- [Blood](https://github.com/anomalyco/blood)

## Platforms

Android arm64 and macOS are the slice-1 targets. iOS, Windows, Linux desktop, and Web/WASM are
designed in from day one and land later behind the same oxide.app API.
