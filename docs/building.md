---
title: Building and packaging
layout: default
---

# Building and packaging

All project tooling is driven by the Blood-written CLI in tools/oxide/main.blood.

## Prerequisites

- Blood 0.0.28 compiler (pinned by workspace.blood; `blood toolchain install 0.0.28`
  downloads it). Set BLOOD_CC to a host C compiler/wrapper able to link Blood native test
  binaries (for example a clang wrapper).
- Android builds: ANDROID_HOME/ANDROID_SDK_ROOT with build-tools (37.0.0 or set
  ANDROID_BUILD_TOOLS), platforms/android-36 (or ANDROID_JAR), NDK 28.x (ANDROID_NDK_HOME),
  JDK 25 (JAVA_HOME), and Kotlin compiler 2.2.x + kotlin-stdlib jar.
  - Set KOTLIN_STDLIB_JAR=/path/to/kotlin-stdlib-2.2.21.jar.
  - Either put kotlinc on PATH / set KOTLINC=/path/to/kotlinc, or set KOTLIN_COMPILER_CP to the
    Kotlin compiler embeddable classpath (on this workspace, Gradle's bundled lib jars work).
- macOS builds must run on macOS with Xcode/AppKit/Metal SDK and codesign.

## Build the CLI

~~~sh
export BLOOD_CC=clang
blood pkg lock
blood build --dev oxide.tool.main -o build/oxide
~~~

## Test

~~~sh
export BLOOD_CC=clang
blood check
blood test apps/terminal
# or via CLI:
./build/oxide test
~~~

Expected: all terminal tests pass (headless, native engine), commands/checks pass.

## Android APK

~~~sh
export ANDROID_HOME=/path/to/android-sdk
export ANDROID_NDK_HOME=$ANDROID_HOME/ndk/<ndk-version>
export ANDROID_BUILD_TOOLS=$ANDROID_HOME/build-tools/<version>
export ANDROID_JAR=$ANDROID_HOME/platforms/android-36/android.jar
export JAVA_HOME=/path/to/jdk
export BLOOD=/path/to/blood
export KOTLIN_STDLIB_JAR=/path/to/kotlin-stdlib-2.2.21.jar
export KOTLIN_COMPILER_CP=/path/to/kotlin/compiler/classpath
unset BLOOD_CC

./build/oxide build-android
~~~

Artifacts:

- build/android/liboxide_terminal.so — AArch64 Blood cdylib (hosts/android/main.blood + vendored
  Blood Android C host + pty.c)
- build/android/oxide-terminal-debug.apk — signed debug APK (arm64-v8a, min SDK 28, target 36),
  classes.dex stored (Kotlin host + kotlin-stdlib), native lib stored and 16 KiB aligned via
  zipalign -P 16.

The Terrarium app builds through the same pipeline (same environment) with its own subcommand:

~~~sh
./build/oxide build-android-terrarium
~~~

Artifacts:

- build/android/liboxide_terrarium.so — AArch64 Blood cdylib (hosts/android/terrarium/main.blood
  + the package's own vendored copy of the Blood Android C host, compiled in View mode)
- build/android/oxide-terrarium-debug.apk — signed debug APK (package com.rileycalhoun.terrarium,
  arm64-v8a, min SDK 28, target 36); classes.dex carries the vendored Java BloodView classes
  (compiled with javac) plus the thin Kotlin MainActivity and kotlin-stdlib. Per-app
  intermediates live under build/android/<slug>/ so the two apps' classes never mix.

The CLI steps mirror the pipeline: blood build cdylib -> Kotlin compile -> jar -> d8 -> aapt2 link
-> jar u0f stage dex/lib -> zipalign -> apksigner sign/verify.

The APK is debug-signed with build/android/debug.keystore and the manifest remains
android:debuggable="true". The build-android --release flag currently only switches the Blood
cdylib between optimized and --dev build modes; release signing and a non-debuggable manifest
are not implemented yet.

## macOS app

Run on macOS:

~~~sh
./build/oxide build-mac
~~~

Output: build/mac/Oxide Terminal.app with Contents/MacOS/oxide-terminal (Blood release build of
terminal.main, AppKit/Metal host) and Contents/Info.plist, ad-hoc codesigned if codesign exists.
The macOS host is Blood's existing pkg/ui mac AppKit/Metal shell; no extra platform code is needed
beyond the bundle config.

## Linux desktop developer run

~~~sh
./build/oxide run-linux
# or: blood run terminal.main
~~~

The terminal app uses Blood ui's Linux desktop host (Wayland/X11 + wgpu) when built natively.
