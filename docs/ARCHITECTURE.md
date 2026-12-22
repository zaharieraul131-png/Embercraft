# EmberCraft architecture plan

## Guiding principle

Keep the existing launcher/runtime pipeline intact. Add compatibility
and renderer features at explicit seams instead of replacing the
launcher engine.

## Planned layers

### Android application

Owns the launcher UI, settings, profiles, permissions, lifecycle, and
user-facing diagnostics. Continue using the upstream Compose-based
application structure.

### Launcher/runtime integration

Owns game-version installation, Java runtime selection, launch
configuration, process lifecycle, and the PojavLauncher-derived engine.
Changes here must be validated against existing launch flows.

### Device capability probe

Collects runtime facts rather than guessing from a device model:
Android API level, ABI, GLES version/extensions, EGL vendor/renderer,
Vulkan availability and device properties where accessible, and
relevant driver strings. Probe failures must be represented explicitly.

### Renderer registry and selector

Treat GL4ES, LTW, Zink, and any later backend as candidates, not
guaranteed choices. Each backend declares supported contexts and
requirements. Selection must use verified capabilities and provide a
safe fallback; it must not claim universal mod compatibility.

### Modpack compatibility preflight

Named modpack targets declare their exact Minecraft version, loader, Java runtime, and required mod IDs. A preflight result separates hard blockers from advisory performance warnings. Unknown runtime data is never treated as a pass. The first target is Create Aeronautics 1.21.1 on NeoForge with Java 21; see [CREATE_AERONAUTICS.md](CREATE_AERONAUTICS.md).

This policy must eventually consume the installer's actual version/runtime state and parsed mod metadata. Until then, its pure assessment API is a testable foundation, not a launch gate.

### Diagnostics

Record selected renderer, detected capabilities, launch arguments,
and actionable failure context. Avoid collecting personal data or
secrets in logs.

## Proposed data flow

1. Probe the device and active graphics context.
2. Normalize capabilities into a stable model.
3. Evaluate renderer requirements.
4. Select a compatible backend or report why none qualifies.
5. Launch through the existing runtime path.
6. Capture diagnostics without exposing credentials.

## Testing strategy

- Unit-test capability normalization and renderer selection.
- Test missing/partial probe data.
- Test deterministic fallback behavior.
- Validate on physical devices and multiple Android versions.
- Keep renderer-specific integration tests separate from pure policy
  tests.

No renderer implementation is considered integrated until it compiles
inside the actual launcher module and passes device validation.
