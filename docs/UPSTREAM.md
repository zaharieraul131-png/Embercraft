# Upstream foundation

## Decision

EmberCraft will retain the Android launcher architecture of Zalith
Launcher 2 rather than attempt a ground-up launcher rewrite.

The inspected source mirror is
[zaharieraul131-png/Zalith-Memory-Plus](https://github.com/zaharieraul131-png/Zalith-Memory-Plus).
The project identifies itself as Zalith Launcher 2 and documents
PojavLauncher as its core launching-engine foundation.

## Observed project layout

The repository contains an Android application module
(`ZalithLauncher`), LWJGL modules and patches, native/JNI code, and
supporting Android libraries including LayerController, ColorPicker,
CardGrid, Terracotta, InputMap, Guide, and PetLib.

The application uses Kotlin, Jetpack Compose, Android Gradle Plugin,
and a multi-module Gradle build. The existing module/package layout
must be inspected before adding code; package names must not be guessed.

## Integration rules

1. Keep EmberCraft's source and commits in this repository only.
2. Never push changes to Zalith-Memory-Plus or the official upstream.
3. Preserve upstream notices and the GPLv3 requirements recorded in
   [NOTICE.md](../NOTICE.md).
4. Do not copy proprietary legal documents.
5. Do not copy upstream signing credentials or private configuration.
6. Establish a clean, reproducible baseline before changing launcher
   behavior or native modules.
7. Record the upstream revision used for each imported snapshot.

## First engineering milestones

- Establish a clean source snapshot with secrets and proprietary files
  excluded.
- Rename application metadata and package identity safely, without
  breaking internal namespaces prematurely.
- Add an in-app unofficial-modification notice.
- Build the unmodified baseline before renderer changes.
- Add capability probing and renderer policy behind isolated interfaces.
