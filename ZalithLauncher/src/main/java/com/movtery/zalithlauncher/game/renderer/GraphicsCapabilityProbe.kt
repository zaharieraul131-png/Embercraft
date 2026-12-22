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

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.opengl.EGL14
import android.opengl.EGLDisplay
import android.os.Build

/**
 * Reads capabilities without creating a GLES context or changing the active renderer.
 * EGL strings are queried only after successful EGL initialization.
 */
class GraphicsCapabilityProbe(private val context: Context) {
    fun collect(): GraphicsCapabilities {
        val warnings = mutableListOf<String>()
        val gles = runCatching {
            val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            manager?.deviceConfigurationInfo?.glEsVersion
        }.onFailure { warnings += "GLES version query failed: ${it.javaClass.simpleName}" }
            .getOrNull()

        val vulkanLevel = featureVersion(PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL, warnings)
        val vulkanVersion = featureVersion(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION, warnings)

        val egl = queryEgl(warnings)
        return GraphicsCapabilities(
            androidApiLevel = Build.VERSION.SDK_INT,
            supportedAbis = Build.SUPPORTED_ABIS.toList(),
            openGlesVersion = gles?.takeIf { it.isNotBlank() },
            vulkanHardwareLevel = vulkanLevel,
            vulkanApiVersion = vulkanVersion,
            eglVendor = egl.vendor,
            eglVersion = egl.version,
            eglExtensions = egl.extensions,
            probeWarnings = warnings.toList()
        )
    }

    private fun featureVersion(feature: String, warnings: MutableList<String>): Int? =
        runCatching {
            if (!context.packageManager.hasSystemFeature(feature)) return null
            context.packageManager.getSystemAvailableFeatures()
                ?.firstOrNull { it.name == feature }
                ?.version
        }.onFailure { warnings += "$feature query failed: ${it.javaClass.simpleName}" }
            .getOrNull()

    private data class EglInfo(
        val vendor: String?,
        val version: String?,
        val extensions: Set<String>
    )

    /**
     * EGL initialization/termination can interfere with contexts owned by the
     * UI or game. Do not initialize a display just for diagnostics. EGL details
     * should be collected later from the renderer's already-active context.
     */
    private fun queryEgl(warnings: MutableList<String>): EglInfo {
        warnings += "EGL details deferred until an active renderer context is available"
        return EglInfo(null, null, emptySet())
    }
}
