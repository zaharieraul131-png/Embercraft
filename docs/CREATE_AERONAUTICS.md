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

## OpenGL compatibility

Minecraft 1.21.1's desktop OpenGL baseline is 3.2. EmberCraft keeps this separate from the phone's OpenGL ES version: GLES 3.2 does not automatically prove that a translation renderer exposes desktop OpenGL 3.2 or higher. The actual desktop OpenGL version must be read from the active game renderer context. If it is not yet available, EmberCraft reports it as unknown rather than guessing.

The Aeronautics mod page does not publish a separate numeric OpenGL minimum. Therefore, 3.2 is the Minecraft baseline, not a claimed Aeronautics-specific requirement. Higher translated OpenGL/GLSL support may be needed by particular rendering features or companion mods and must be tested with the actual renderer.

## Runtime and graphics policy

- Do not silently downgrade Minecraft, switch loaders, or select an incompatible Java runtime to force a launch.
- A missing Java version or unknown graphics capability is a warning/blocker, never an assumed pass.
- Do not force a renderer. Renderer selection remains tied to native payload availability and verified device requirements.
- Start with shaders disabled for the baseline test. Aeronautics 1.3.3 release notes describe fixes for specific Iris rendering issues, so shader support must be tested with matching Iris, Sable and compatibility-mod versions rather than categorically disabled.
- Begin with modest render/simulation distances and scale up only after observing frame pacing and thermal behavior.
- Keep Java heap allocation configurable. Never assign all physical RAM to Minecraft; Android and the launcher need memory too.
- Large physics contraptions, moving assemblies, and entity-heavy scenes can be CPU-, memory-, and GPU-intensive. Launcher-side tuning cannot remove the mod's simulation cost.

## Implementation

The CreateAeronauticsTarget source provides a preflight assessment for game version, loader, Java major version 21, and installed mod IDs. It returns explicit blockers and non-blocking performance warnings. Its unit tests cover valid and invalid stacks, including unknown and unsupported Java versions.

This is not yet wired into the launch UI or mod installation workflow. The full upstream Android project, native libraries, and runtime assets have not yet been imported into this repository, so the checklist has not been compiled or run inside the Android app. Device-level gameplay validation is still required.
