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
 * Conservative, deterministic compatibility assessment.
 *
 * Desktop OpenGL, OpenGL ES and GLSL are checked independently. GLES support
 * alone never satisfies a desktop OpenGL requirement; the translated desktop
 * version must be observed from the active renderer context.
 */
object RendererCompatibility {
    fun assess(
        capabilities: GraphicsCapabilities,
        candidates: List<RendererCandidate>
    ): RendererRecommendation {
        val assessments = candidates.map { candidate -> assessOne(capabilities, candidate) }
        val selected = assessments
            .filter { it.status == CompatibilityStatus.ELIGIBLE }
            .sortedWith(
                compareByDescending<RendererAssessment> { it.candidate.preference }
                    .thenBy { it.candidate.displayName }
            )
            .firstOrNull()
        return RendererRecommendation(selected, assessments)
    }

    private fun assessOne(
        device: GraphicsCapabilities,
        candidate: RendererCandidate
    ): RendererAssessment {
        val reasons = mutableListOf<String>()
        var unknown = false
        var incompatible = false

        if (!candidate.payloadAvailable) {
            incompatible = true
            reasons += "Renderer payload is not confirmed in this build"
        }

        val requiredAbis = candidate.requirements.supportedAbis
        if (requiredAbis.isNotEmpty() && device.supportedAbis.none { it in requiredAbis }) {
            incompatible = true
            reasons += "No matching packaged ABI was detected"
        }

        candidate.requirements.minimumGles?.let { minimum ->
            val detected = device.parsedOpenGlesVersion
            val required = GraphicsApiVersion(minimum.first, minimum.second)
            when {
                detected == null -> {
                    unknown = true
                    reasons += "OpenGL ES version could not be determined"
                }
                detected < required -> {
                    incompatible = true
                    reasons += "OpenGL ES $required or newer is required"
                }
            }
        }

        candidate.requirements.minimumDesktopGl?.let { required ->
            val detected = device.parsedDesktopGlVersion
            when {
                detected == null -> {
                    unknown = true
                    reasons += "Desktop OpenGL version from the active renderer context could not be determined"
                }
                detected < required -> {
                    incompatible = true
                    reasons += "Desktop OpenGL $required or newer is required"
                }
            }
        }

        candidate.requirements.minimumGlsl?.let { required ->
            val detected = device.parsedGlslVersion
            when {
                detected == null -> {
                    unknown = true
                    reasons += "GLSL version from the active renderer context could not be determined"
                }
                detected < required -> {
                    incompatible = true
                    reasons += "GLSL $required or newer is required"
                }
            }
        }

        if (candidate.requirements.requiresVulkan) {
            if (!device.hasVulkanEvidence) {
                unknown = true
                reasons += "Vulkan support could not be confirmed"
            } else if (device.vulkanApiVersion == null) {
                unknown = true
                reasons += "Vulkan API version could not be determined"
            } else if (device.vulkanApiVersion <= 0) {
                incompatible = true
                reasons += "A usable Vulkan API version was not reported"
            }
        }

        val missingExtensions = candidate.requirements.requiredEglExtensions - device.eglExtensions
        if (missingExtensions.isNotEmpty()) {
            if (device.eglExtensions.isEmpty()) {
                unknown = true
                reasons += "EGL extensions could not be determined"
            } else {
                incompatible = true
                reasons += "Missing EGL extensions: ${missingExtensions.sorted().joinToString()}"
            }
        }

        val status = when {
            incompatible -> CompatibilityStatus.INELIGIBLE
            unknown -> CompatibilityStatus.UNKNOWN
            else -> CompatibilityStatus.ELIGIBLE
        }
        if (reasons.isEmpty()) reasons += "All declared requirements passed; runtime testing is still required"
        return RendererAssessment(candidate, status, reasons)
    }
}
