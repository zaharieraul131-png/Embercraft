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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RendererCompatibilityTest {
    private fun device(
        gles: String? = "3.2",
        vulkanVersion: Int? = 1,
        extensions: Set<String> = setOf("EGL_KHR_surfaceless_context"),
        abis: List<String> = listOf("arm64-v8a")
    ) = GraphicsCapabilities(
        androidApiLevel = 35,
        supportedAbis = abis,
        openGlesVersion = gles,
        vulkanHardwareLevel = if (vulkanVersion == null) null else 1,
        vulkanApiVersion = vulkanVersion,
        eglVendor = "Test EGL",
        eglVersion = "1.5",
        eglExtensions = extensions
    )

    private fun candidate(
        id: String = "test",
        requirements: RendererRequirements = RendererRequirements(minimumGles = 3 to 0),
        available: Boolean = true,
        preference: Int = 0
    ) = RendererCandidate(id, id, requirements, available, preference)

    @Test fun selectsHighestPreferenceAmongEligibleCandidates() {
        val result = RendererCompatibility.assess(
            device(),
            listOf(candidate("lower"), candidate("higher", preference = 10))
        )
        assertEquals("higher", result.selected?.candidate?.id)
    }

    @Test fun unknownGlesDoesNotBecomeEligible() {
        val result = RendererCompatibility.assess(device(gles = null), listOf(candidate()))
        assertNull(result.selected)
        assertEquals(CompatibilityStatus.UNKNOWN, result.assessments.single().status)
    }

    @Test fun missingVulkanEvidenceIsUnknown() {
        val result = RendererCompatibility.assess(
            device(vulkanVersion = null),
            listOf(candidate(requirements = RendererRequirements(requiresVulkan = true)))
        )
        assertEquals(CompatibilityStatus.UNKNOWN, result.assessments.single().status)
    }

    @Test fun missingRequiredExtensionIsIneligible() {
        val result = RendererCompatibility.assess(
            device(extensions = setOf("EGL_KHR_surfaceless_context")),
            listOf(candidate(requirements = RendererRequirements(
                requiredEglExtensions = setOf("EGL_EXT_fake_requirement")
            )))
        )
        assertEquals(CompatibilityStatus.INELIGIBLE, result.assessments.single().status)
    }

    @Test fun missingRendererPayloadIsIneligible() {
        val result = RendererCompatibility.assess(device(), listOf(candidate(available = false)))
        assertEquals(CompatibilityStatus.INELIGIBLE, result.assessments.single().status)
    }

    @Test fun glesMinimumIsEnforced() {
        val result = RendererCompatibility.assess(
            device(gles = "2.0"),
            listOf(candidate(requirements = RendererRequirements(minimumGles = 3 to 0)))
        )
        assertEquals(CompatibilityStatus.INELIGIBLE, result.assessments.single().status)
    }

    @Test fun abiMismatchIsIneligible() {
        val result = RendererCompatibility.assess(
            device(abis = listOf("x86_64")),
            listOf(candidate(requirements = RendererRequirements(supportedAbis = setOf("arm64-v8a"))))
        )
        assertEquals(CompatibilityStatus.INELIGIBLE, result.assessments.single().status)
    }
}
