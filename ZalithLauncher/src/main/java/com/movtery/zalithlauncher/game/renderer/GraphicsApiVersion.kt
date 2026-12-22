/*
 * EmberCraft
 * Copyright (C) 2026 EmberCraft contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.movtery.zalithlauncher.game.renderer

/**
 * Parsed OpenGL / OpenGL ES / GLSL version.
 * Keep desktop OpenGL and OpenGL ES as separate facts: GLES 3.2 does not
 * itself prove that a translation layer exposes desktop OpenGL 4.x.
 */
data class GraphicsApiVersion(val major: Int, val minor: Int) : Comparable<GraphicsApiVersion> {
    init {
        require(major >= 0 && minor >= 0)
    }

    override fun compareTo(other: GraphicsApiVersion): Int =
        compareValuesBy(this, other, GraphicsApiVersion::major, GraphicsApiVersion::minor)

    override fun toString(): String = "$major.$minor"

    companion object {
        private val VERSION_PATTERN = Regex("""(?:OpenGL(?: ES)?(?:-[A-Z]+)?\s*)?(\d+)\.(\d+)""")

        fun parse(value: String?): GraphicsApiVersion? {
            if (value.isNullOrBlank()) return null
            val match = VERSION_PATTERN.find(value.trim()) ?: return null
            val major = match.groupValues[1].toIntOrNull() ?: return null
            val minor = match.groupValues[2].toIntOrNull() ?: return null
            return GraphicsApiVersion(major, minor)
        }
    }
}
