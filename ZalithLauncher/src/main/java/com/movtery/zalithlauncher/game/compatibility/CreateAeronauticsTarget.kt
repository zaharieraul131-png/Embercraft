/*
 * EmberCraft
 * Copyright (C) 2026 EmberCraft contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
package com.movtery.zalithlauncher.game.compatibility

import com.movtery.zalithlauncher.game.renderer.GraphicsApiVersion

/**
 * Explicit compatibility target for the official Create Aeronautics release line.
 * This is a pre-launch checklist, not proof of execution on a particular device.
 */
object CreateAeronauticsTarget {
    const val MINECRAFT_VERSION = "1.21.1"
    const val REQUIRED_JAVA_MAJOR = 21
    const val REQUIRED_LOADER = "neoforge"
    val MINIMUM_DESKTOP_GL = GraphicsApiVersion(3, 2)

    val requiredMods: Set<String> = setOf("create", "sable", "aeronautics_bundled")

    val performanceGuidance: List<String> = listOf(
        "Start without shader packs; Aeronautics reports visual issues with Iris.",
        "Begin with a 6-8 chunk render distance and 4-6 chunk simulation distance.",
        "Keep large moving contraptions and high entity counts limited while testing.",
        "Close other memory-heavy apps before launching; do not allocate all device RAM to Java.",
        "If rendering fails, test another renderer only when its native payload is present."
    )

    fun assess(environment: GameEnvironment): CreateAeronauticsAssessment {
        val blockers = mutableListOf<String>()
        val warnings = mutableListOf<String>()

        if (environment.minecraftVersion != MINECRAFT_VERSION) {
            blockers += "Requires Minecraft $MINECRAFT_VERSION."
        }
        if (!environment.loader.equals(REQUIRED_LOADER, ignoreCase = true)) {
            blockers += "Requires the NeoForge loader."
        }
        if (environment.javaMajorVersion == null) {
            blockers += "Java runtime version is unknown; Java 21 is required for this target."
        } else if (environment.javaMajorVersion != REQUIRED_JAVA_MAJOR) {
            blockers += "Java ${environment.javaMajorVersion} is not the required Java 21 runtime."
        }

        val desktopGl = GraphicsApiVersion.parse(environment.desktopGlVersion)
        if (desktopGl == null) {
            warnings += "Desktop OpenGL version is not yet known; verify it after the active renderer context starts."
        } else if (desktopGl < MINIMUM_DESKTOP_GL) {
            blockers += "The active renderer exposes OpenGL $desktopGl; Minecraft 1.21.1 requires desktop OpenGL $MINIMUM_DESKTOP_GL or newer."
        }

        val installed = environment.installedModIds.map { it.lowercase() }.toSet()
        val missing = requiredMods - installed
        if (missing.isNotEmpty()) {
            blockers += "Missing required mod(s): ${missing.sorted().joinToString()}."
        }

        if (environment.shaderPackEnabled || "iris" in installed) {
            warnings += "Iris/shader use is not recommended: Aeronautics has known visual issues with Iris."
        }
        warnings += "Passing this checklist does not guarantee Android renderer, driver, or device performance."

        return CreateAeronauticsAssessment(
            compatible = blockers.isEmpty(),
            blockers = blockers,
            warnings = warnings,
            performanceGuidance = performanceGuidance
        )
    }
}

data class GameEnvironment(
    val minecraftVersion: String,
    val loader: String,
    val javaMajorVersion: Int?,
    val installedModIds: Set<String>,
    val shaderPackEnabled: Boolean = false,
    val desktopGlVersion: String? = null
)

data class CreateAeronauticsAssessment(
    val compatible: Boolean,
    val blockers: List<String>,
    val warnings: List<String>,
    val performanceGuidance: List<String>
)
