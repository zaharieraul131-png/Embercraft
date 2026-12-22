# Graphics capability and renderer assessment

## Implemented foundation

The renderer package now contains:

- `GraphicsCapabilities`: immutable facts and explicit unknown values.
- `GraphicsCapabilityProbe`: passive Android API probe for API level, supported ABIs, GLES version, and Vulkan feature metadata.
- `RendererCompatibility`: deterministic assessment against requirements declared by a renderer integration.
- `RendererCompatibilityTest`: JVM unit tests for requirement checks and unknown data.

## Safety and correctness choices

The probe deliberately does not initialize or terminate EGL. Doing so from a passive diagnostics path could interfere with EGL contexts owned by the UI or game. EGL vendor/version/extensions remain unknown until a future integration can read them from an already-active renderer context.

The selector is advisory. It does not modify the user's renderer setting or launch arguments. A candidate is only eligible when its payload is confirmed present and all declared requirements pass. Missing data yields `UNKNOWN`, not a guessed success.

Passing this assessment is not proof of game/mod compatibility. Driver bugs, renderer-specific behavior, Minecraft version constraints, and native-library loading still require runtime testing.

## Integration work still required

The existing launcher already has a renderer registry and implementations (including GL4ES, MobileGlues, and Kopper Zink). A Compose notice component has also been added at `ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/components/UnofficialModifiedVersionNotice.kt`. It must be rendered prominently from the startup or main screen before a distributable build. The new assessment layer is not yet wired into those objects. Before wiring it:

1. Audit each renderer's real native requirements and supported ABI payloads.
2. Confirm which native libraries are packaged in the EmberCraft build.
3. Populate `RendererCandidate` declarations from that verified metadata.
4. Expose assessments as diagnostics without overriding manual renderer choice.
5. Collect EGL strings from the active game renderer context, if a safe hook exists.
6. Run unit tests and an Android build against the complete upstream project tree.

## Current repository limitation

The complete upstream Android project has not yet been imported. The repository currently contains the new source files and project documentation, but not the full Gradle multi-module tree, native libraries, runtime archives, or app resources. Therefore no Gradle build or APK build can truthfully be reported yet.
