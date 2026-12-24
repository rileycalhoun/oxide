---
title: Security
layout: default
---

# Security and crypto/TLS

Oxide takes Blood's security warnings seriously.

## Blood cryptography and TLS

Blood's own cryptography and TLS are early pre-alpha and **unaudited**:

- `std.crypto` and BLAKE3 in `std.hash`
- `pkg/tls`, `pkg/tls.io`, `pkg/http/tls`
- `pkg/jwt`, `pkg/bls`, `pkg/kzg`, `pkg/merkle`, `pkg/secp256k1`

Do not use them for production secrets or production network security. Oxide
documentation and APIs must not describe them as audited or production-ready.

## Audited-binding path

When Oxide needs production-grade cryptography or TLS, the planned approach is:

- a narrow, isolated Blood service boundary backed by an established, audited
  Rust crate/library;
- pinned dependency versions and lockfiles, with advisory tracking;
- licensing and audit-status documentation in `NOTICE` and these docs;
- no hand-rolled cryptography in Blood or native glue;
- clear warnings wherever a binding relies on a library that has not been
  independently audited for Oxide's usage.

Platform TLS termination or an audited native library may be simpler where it
fits the host.

## Reporting

This repository is private pre-alpha. Once public, security reporting
instructions and supported versions will be published here before release.
