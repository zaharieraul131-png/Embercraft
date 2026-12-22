# EmberCraft

EmberCraft is an unofficial modified Android launcher project for Minecraft: Java Edition. It is intended to preserve the established Zalith Launcher 2 / PojavLauncher architecture while adding carefully validated device capability detection, renderer selection, and diagnostics.

> **Development status:** Repository foundation and upstream review are in progress. There is no installable APK yet.

## Goals

- Retain the upstream Android launcher and runtime pipeline.
- Improve compatibility through real device and graphics capability detection.
- Add renderer selection based on verified requirements, with safe fallback behavior.
- Keep per-profile settings and diagnostics clear.
- Avoid claims of universal mod or renderer compatibility.

## Planned components

| Component | Responsibility |
| --- | --- |
| Android launcher | Compose UI, profiles, settings, and permissions |
| Runtime integration | Java runtime discovery and game process lifecycle |
| Capability probe | Android, ABI, EGL/GLES, and Vulkan capability discovery |
| Renderer manager | Backend registry, requirement checks, and selection |
| Diagnostics | Launch context and actionable compatibility reports |

Potential renderer candidates include GL4ES, LTW, and Zink. Their availability depends on the device, driver, runtime, and upstream integration. No backend is assumed to work universally.

## Upstream and licensing

EmberCraft is an unofficial modified project based on Zalith Launcher 2, which documents PojavLauncher as its launch-engine foundation.

- See [upstream review](docs/UPSTREAM.md).
- See [architecture plan](docs/ARCHITECTURE.md).
- See [NOTICE.md](NOTICE.md) for attribution and additional upstream conditions.
- The upstream-derived launcher components are GPL-3.0; see [LICENSE](LICENSE).
- Proprietary upstream User Agreement and Privacy Policy documents must not be copied or bundled.

Modified builds must clearly identify themselves as an **Unofficial Modified Version** on the startup screen or main interface and retain required copyright notices.

## Security

Never commit signing keys, passwords, API keys, OAuth secrets, or private configuration. The source mirror reviewed during bootstrap contained exposed default signing credentials; those values must not be reused. See the security guidance in [NOTICE.md](NOTICE.md).

## Named compatibility target: Create Aeronautics

The first dedicated heavy-mod target is the official Create Aeronautics bundle for Minecraft 1.21.1, NeoForge, and Java 21. The profile checks the bundle mod ID, Create/Sable dependencies, recommended mod versions, NeoForge build, Java 21 and desktop OpenGL 3.2 baseline. It keeps shader support optional and checks active renderer capabilities rather than guessing from GLES. See [the compatibility target](docs/CREATE_AERONAUTICS.md).

The preflight policy and pure Kotlin checks are implemented, but they are not yet connected to the launcher UI or live mod scanner. This repository still does not contain the complete upstream Android project and native/runtime assets, so there is no installable EmberCraft APK or verified on-device Aeronautics launch yet.

## Initial roadmap

- [x] Create the standalone EmberCraft repository.
- [x] Review the upstream license and documented modification conditions.
- [x] Record the upstream architecture and integration plan.
- [x] Add a CI build workspace that imports a pinned, audited upstream source snapshot and excludes signing keys and private legal documents.
- [ ] Mirror the complete source and native/runtime assets into EmberCraft's own Git history.
- [ ] Establish a reproducible Android build baseline with safe local/CI signing configuration.
- [x] Add passive Android graphics capability probing foundation.
- [x] Add conservative renderer requirement assessment and unit tests.
- [x] Add Create Aeronautics 1.21.1 / NeoForge / Java 21 compatibility preflight and performance guidance.
- [x] Add and integrate the required unofficial-modification notice on the main screen.
- [ ] Wire assessments to verified renderer payload metadata and diagnostics.
- [ ] Run unit tests and Android build against the complete project.
- [ ] Build and test the first debug APK.

## Target test device

Initial validation target: Motorola Moto G54 5G. Hardware and driver capabilities must be queried on-device rather than inferred from the model name.

## Contributing

This project is in early development. Open an issue before proposing large architectural changes.
