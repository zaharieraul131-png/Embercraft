# Create Aeronautics compatibility target

EmberCraft's first named heavy-mod target is the official Create Aeronautics release line.

## Required game stack

| Setting | Required value |
| --- | --- |
| Minecraft | 1.21.1 |
| Mod loader | NeoForge |
| Java runtime | Java 21 |
| Required mods | Create, Sable, Create Aeronautics bundle (mod ID: aeronautics_bundled) |

The official bundle metadata identifies its mod ID as aeronautics_bundled; its published metadata requires create and sable. The upstream launcher runtime manager already defines an internal Java 21 runtime entry, which is the intended runtime for this profile.

## Runtime and graphics policy

- Do not silently downgrade Minecraft, switch loaders, or select an incompatible Java runtime to force a launch.
- A missing Java version or unknown graphics capability is a warning/blocker, never an assumed pass.
- Do not force a renderer. Renderer selection remains tied to native payload availability and verified device requirements.
- Start testing without shaders. The mod documents visual issues with Iris.
- Begin with modest render/simulation distances and scale up only after observing frame pacing and thermal behavior.
- Keep Java heap allocation configurable. Never assign all physical RAM to Minecraft; Android and the launcher need memory too.
- Large physics contraptions, moving assemblies, and entity-heavy scenes can be CPU-, memory-, and GPU-intensive. Launcher-side tuning cannot remove the mod's simulation cost.

## Implementation

The CreateAeronauticsTarget source provides a preflight assessment for game version, loader, Java major version 21, and installed mod IDs. It returns explicit blockers and non-blocking performance warnings. Its unit tests cover valid and invalid stacks, including unknown and unsupported Java versions.

This is not yet wired into the launch UI or mod installation workflow. The full upstream Android project, native libraries, and runtime assets have not yet been imported into this repository, so the checklist has not been compiled or run inside the Android app. Device-level gameplay validation is still required.
