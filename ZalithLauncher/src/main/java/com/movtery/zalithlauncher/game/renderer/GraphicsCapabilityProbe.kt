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
import android.opengl.GLES20
import android.os.Build

/**
 * Reads Android capabilities and, if the caller already owns a current EGL
 * context on this thread, reads its GL strings too. It never creates,
 * initializes, changes, or terminates an EGL context.
 *
 * For desktop OpenGL/GLSL results, call collect() on the renderer thread
 * after the translation renderer has made its context current.
 */
class GraphicsCapabilityProbe(private val context: Context) {
    fun collect(): GraphicsCapabilities {
        val warnings = mutableListOf<String>()
        val deviceGles = runCatching {
            val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            manager?.deviceConfigurationInfo?.glEsVersion
        }.onFailure { warnings += "GLES device-version query failed: ${it.javaClass.simpleName}" }
            .getOrNull()

        val vulkanLevel = featureVersion(PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL, warnings)
        val vulkanVersion = featureVersion(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION, warnings)
        val active = queryCurrentContext(warnings)

        return GraphicsCapabilities(
            androidApiLevel = Build.VERSION.SDK_INT,
            supportedAbis = Build.SUPPORTED_ABIS.toList(),
            openGlesVersion = active.openGlesVersion ?: deviceGles?.takeIf { it.isNotBlank() },
            vulkanHardwareLevel = vulkanLevel,
            vulkanApiVersion = vulkanVersion,
            eglVendor = active.eglVendor,
            eglVersion = active.eglVersion,
            eglExtensions = active.eglExtensions,
            probeWarnings = warnings.toList(),
            desktopGlVersion = active.desktopGlVersion,
            glslVersion = active.desktopGlslVersion,
            glVendor = active.glVendor,
            glRenderer = active.glRenderer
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

    private data class ActiveContextInfo(
        val eglVendor: String? = null,
        val eglVersion: String? = null,
        val eglExtensions: Set<String> = emptySet(),
        val openGlesVersion: String? = null,
        val desktopGlVersion: String? = null,
        val desktopGlslVersion: String? = null,
        val glVendor: String? = null,
        val glRenderer: String? = null
    )

    /**
     * EGL and GL query functions are only called when this thread already has
     * a current context. An ES version string is never mislabeled as desktop GL.
     */
    private fun queryCurrentContext(warnings: MutableList<String>): ActiveContextInfo {
        val display = runCatching { EGL14.eglGetCurrentDisplay() }.getOrNull()
        val current = runCatching { EGL14.eglGetCurrentContext() }.getOrNull()
        if (display == null || display == EGL14.EGL_NO_DISPLAY ||
            current == null || current == EGL14.EGL_NO_CONTEXT
        ) {
            warnings += "No current EGL context on this thread; desktop OpenGL/GLSL details remain unknown"
            return ActiveContextInfo()
        }

        fun eglString(name: Int): String? =
            runCatching { EGL14.eglQueryString(display, name)?.takeIf { it.isNotBlank() } }
                .getOrNull()

        val glVersion = runCatching { GLES20.glGetString(GLES20.GL_VERSION) }.getOrNull()
        val isOpenGles = glVersion?.contains("OpenGL ES", ignoreCase = true) == true
        val glsl = runCatching {
            GLES20.glGetString(GLES20.GL_SHADING_LANGUAGE_VERSION)
        }.getOrNull()
        val desktopGlsl = glsl?.takeUnless {
            it.contains("GLSL ES", ignoreCase = true) ||
                it.contains("OpenGL ES", ignoreCase = true)
        }
        val extensions = eglString(EGL14.EGL_EXTENSIONS)
            ?.split(Regex("\\s+"))
            ?.filter { it.isNotBlank() }
            ?.toSet()
            ?: emptySet()

        return ActiveContextInfo(
            eglVendor = eglString(EGL14.EGL_VENDOR),
            eglVersion = eglString(EGL14.EGL_VERSION),
            eglExtensions = extensions,
            openGlesVersion = glVersion?.takeIf { isOpenGles },
            desktopGlVersion = glVersion?.takeUnless { isOpenGles },
            desktopGlslVersion = desktopGlsl,
            glVendor = runCatching { GLES20.glGetString(GLES20.GL_VENDOR) }.getOrNull(),
            glRenderer = runCatching { GLES20.glGetString(GLES20.GL_RENDERER) }.getOrNull()
        )
    }
}
