# Graphics capability and renderer assessment

## Implemented foundation

The renderer package now contains:

- `GraphicsCapabilities`: immutable facts and explicit unknown values.
- `GraphicsCapabilityProbe`: passive Android API probe for API level, supported ABIs, GLES version, and Vulkan feature metadata; when called on a thread with an already-current EGL context, it also reads EGL, desktop OpenGL, GLSL, vendor, and renderer strings.
- `GraphicsApiVersion`: version parser/comparator that keeps GLES, desktop OpenGL, and GLSL values separate.
- `RendererCompatibility`: deterministic assessment against requirements declared by a renderer integration.
- `RendererCompatibilityTest`: JVM unit tests for requirement checks and unknown data.

## Safety and correctness choices

The probe never initializes or terminates EGL. It only queries the current EGL context on the calling thread. At launcher startup there is normally no game context, so desktop OpenGL and GLSL are logged as unknown; the probe must also be called from the renderer thread after the translated game context is current to obtain those values. An OpenGL ES version is never treated as proof of a desktop OpenGL version.

The selector is advisory. It does not modify the user's renderer setting or launch arguments. A candidate is only eligible when its payload is confirmed present and all declared requirements pass. Missing data yields `UNKNOWN`, not a guessed success.

Passing this assessment is not proof of game/mod compatibility. Driver bugs, renderer-specific behavior, Minecraft version constraints, and native-library loading still require runtime testing.

## Integration work still required

The existing launcher already has a renderer registry and implementations (including GL4ES, MobileGlues, and Kopper Zink). The required unofficial-modification notice is integrated into the main screen. Startup diagnostics now log device GLES/Vulkan/ABI information and report desktop OpenGL as unknown until an active renderer context is available. The new assessment layer is not yet wired into those objects. Before wiring it:

1. Audit each renderer's real native requirements and supported ABI payloads.
2. Confirm which native libraries are packaged in the EmberCraft build.
3. Populate `RendererCandidate` declarations from that verified metadata.
4. Expose assessments as diagnostics without overriding manual renderer choice.
5. Call the active-context probe from the renderer thread after EGL context creation, then attach the result to launch diagnostics.
6. Run unit tests and an Android build against the complete upstream project tree.

## Current repository limitation

The complete upstream project is fetched at a pinned commit in the automated CI build workspace. The complete tree is not mirrored into this repository because it contains large native/runtime assets and some excluded secrets/legal materials. APK availability depends on the CI build succeeding.
