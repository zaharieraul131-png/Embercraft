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
 * This is advisory only: passing declared checks does not prove that a
 * renderer works with a particular game, mod, driver, or device.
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
        if (requiredAbis.isNotEmpty()) {
            if (device.supportedAbis.none { it in requiredAbis }) {
                incompatible = true
                reasons += "No matching packaged ABI was detected"
            }
        }

        candidate.requirements.minimumGles?.let { minimum ->
            val detected = parseGles(device.openGlesVersion)
            if (detected == null) {
                unknown = true
                reasons += "OpenGL ES version could not be determined"
            } else if (detected < minimum) {
                incompatible = true
                reasons += "OpenGL ES ${minimum.first}.${minimum.second} or newer is required"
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

        val missingExtensions = candidate.requirements.requiredEglExtensions -
            device.eglExtensions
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

    private fun parseGles(value: String?): Pair<Int, Int>? {
        if (value == null) return null
        val match = Regex("""^(\d+)\.(\d+)""").find(value.trim()) ?: return null
        return match.groupValues[1].toIntOrNull()?.let { major ->
            match.groupValues[2].toIntOrNull()?.let { minor -> major to minor }
        }
    }
}
