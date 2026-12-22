# EmberCraft

An Android-focused Minecraft Java launcher project exploring broad mod compatibility and balanced performance on mobile hardware.

> **Status:** Early architecture and repository bootstrap. No installable APK is available yet.

## Project goals

- Preserve a familiar Android launcher workflow.
- Improve compatibility through explicit runtime and graphics capability detection.
- Offer renderer selection based on verified device capabilities.
- Make performance choices transparent and configurable.
- Keep diagnostics useful when a mod, loader, or renderer is incompatible.

## Planned components

| Component | Responsibility |
| --- | --- |
| Launcher UI | Profiles, launch configuration, settings, and diagnostics |
| Runtime layer | Java runtime discovery and game process lifecycle |
| Compatibility engine | Device capability probes and compatibility decisions |
| Renderer manager | Backend discovery, validation, and selection |
| Mod/profile manager | Per-instance configuration and mod organization |
| Diagnostics | Launch logs and actionable compatibility reports |

## Graphics strategy

Potential backends to investigate include GL4ES, LTW, and Zink. Availability will depend on the Android device, driver, runtime, and upstream integration. EmberCraft will not claim universal mod compatibility.

## Target device for initial testing

Motorola Moto G54 5G (12 GB RAM). Hardware and driver capabilities must be queried on-device rather than assumed from the model name.

## Development principles

1. Build on a legally compatible upstream foundation; do not copy code until its license and attribution requirements are reviewed.
2. Keep experimental renderer code isolated behind interfaces.
3. Detect capabilities before selecting a backend.
4. Never bundle signing keys, passwords, tokens, or private credentials.
5. Validate changes with reproducible builds and device testing.

## Roadmap

- [x] Create the standalone repository.
- [ ] Document upstream provenance and license requirements.
- [ ] Inspect and select the compatible launcher foundation.
- [ ] Add Android project skeleton and CI validation.
- [ ] Implement device graphics capability probing.
- [ ] Implement renderer registry and selection policy.
- [ ] Add diagnostics and compatibility test matrix.
- [ ] Produce and test the first debug APK.

## Contributing

This project is in early development. Please open an issue before proposing large changes.

## License

No license has been selected yet. Until one is added, standard copyright applies; do not assume the code is open for reuse.
