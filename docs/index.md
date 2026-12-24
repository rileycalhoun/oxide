---
title: Oxide
layout: default
---

# Oxide

**A cross-platform app framework for [Blood](https://github.com/anomalyco/blood) — built on Blood's native UI.**

> **Status:** private pre-alpha. Nothing is published or API-stable yet.
> Oxide is licensed under the [Apache License 2.0](https://github.com/rileycalhoun/oxide/blob/main/LICENSE);
> public release and contribution terms are TBD.

Oxide is the application layer above Blood's existing `pkg/ui` framework. It adds
the pieces a real product needs on top of Blood's native UI engine:

- app runtime, state, lifecycle, sessions, commands, and effects
- navigation, routes, pages, dialogs, deep links, and Back policy
- cross-platform design tokens and a component kit
- capability-based platform services with deterministic test replacements
- headless testing, inspection, snapshots, and a Blood-written CLI
- packaging and project workflows for every supported platform

Oxide is a **fresh Blood-native codebase**, not a port of the archived Rune-based
Oxide.

## Explore

- [Architecture](architecture.html) — how Oxide sits on Blood's `pkg/ui`
- [Android host](android-host.html) — why the Android host layer is Kotlin
- [Roadmap](roadmap.html) — phased plan from foundations to public release
- [Security](security.html) — crypto/TLS posture and the audited-binding exception
- [Repository README](https://github.com/rileycalhoun/oxide#readme)
- [Blood](https://github.com/anomalyco/blood)

## Platforms

Android, iOS, macOS, Windows, Linux, and Web (WebAssembly) are designed in from
day one. Host support lands incrementally, with Android as the active proving
ground.

## Source

Development is private during pre-alpha. When the repository opens, this site is
built from [`docs/`](https://github.com/rileycalhoun/oxide/tree/main/docs).
