package com.movtery.zalithlauncher.game.renderer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GraphicsApiVersionTest {
    @Test fun parsesDesktopOpenGl() {
        assertEquals(GraphicsApiVersion(4, 6), GraphicsApiVersion.parse("4.6.0 NVIDIA"))
    }

    @Test fun parsesOpenGlesDriverString() {
        assertEquals(GraphicsApiVersion(3, 2), GraphicsApiVersion.parse("OpenGL ES 3.2 V@145.0"))
    }

    @Test fun parsesGlslVersion() {
        assertEquals(GraphicsApiVersion(4, 50), GraphicsApiVersion.parse("4.50"))
    }

    @Test fun rejectsUnknownVersion() {
        assertNull(GraphicsApiVersion.parse("unknown"))
    }

    @Test fun comparesVersionsNumerically() {
        assertEquals(true, GraphicsApiVersion(4, 6) > GraphicsApiVersion(4, 5))
        assertEquals(true, GraphicsApiVersion(3, 2) > GraphicsApiVersion(3, 1))
    }
}
