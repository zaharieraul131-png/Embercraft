/*
 * EmberCraft
 * Copyright (C) 2026 EmberCraft contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package com.movtery.zalithlauncher.game.renderer

/**
 * Facts collected from Android's public device/graphics APIs and, when
 * available, the already-active game renderer context.
 *
 * A null value means "not detected", not "unsupported". OpenGL ES support
 * must never be treated as proof of a desktop OpenGL version exposed by a
 * translation layer.
 */
data class GraphicsCapabilities(
    val androidApiLevel: Int,
    val supportedAbis: List<String>,
    val openGlesVersion: String?,
    val vulkanHardwareLevel: Int?,
    val vulkanApiVersion: Int?,
    val eglVendor: String?,
    val eglVersion: String?,
    val eglExtensions: Set<String>,
    val probeWarnings: List<String> = emptyList(),
    val desktopGlVersion: String? = null,
    val glslVersion: String? = null,
    val glVendor: String? = null,
    val glRenderer: String? = null
) {
    val hasVulkanEvidence: Boolean
        get() = vulkanHardwareLevel != null || vulkanApiVersion != null

    val parsedOpenGlesVersion: GraphicsApiVersion?
        get() = GraphicsApiVersion.parse(openGlesVersion)

    val parsedDesktopGlVersion: GraphicsApiVersion?
        get() = GraphicsApiVersion.parse(desktopGlVersion)

    val parsedGlslVersion: GraphicsApiVersion?
        get() = GraphicsApiVersion.parse(glslVersion)
}

/** Requirements declared by a renderer integration, not guessed from its name. */
data class RendererRequirements(
    val minimumGles: Pair<Int, Int>? = null,
    val minimumDesktopGl: GraphicsApiVersion? = null,
    val minimumGlsl: GraphicsApiVersion? = null,
    val requiresVulkan: Boolean = false,
    val requiredEglExtensions: Set<String> = emptySet(),
    val supportedAbis: Set<String> = emptySet()
)

data class RendererCandidate(
    val id: String,
    val displayName: String,
    val requirements: RendererRequirements,
    /** Set true only after the matching renderer payload is confirmed packaged. */
    val payloadAvailable: Boolean,
    /** Stable preference among candidates that pass every declared requirement. */
    val preference: Int = 0
)

enum class CompatibilityStatus { ELIGIBLE, INELIGIBLE, UNKNOWN }

data class RendererAssessment(
    val candidate: RendererCandidate,
    val status: CompatibilityStatus,
    val reasons: List<String>
)

data class RendererRecommendation(
    val selected: RendererAssessment?,
    val assessments: List<RendererAssessment>
)
