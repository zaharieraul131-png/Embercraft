package com.movtery.zalithlauncher.game.compatibility

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CreateAeronauticsTargetTest {
    private val completeMods = setOf("create", "sable", "aeronautics_bundled")

    @Test
    fun acceptsTheOfficialTargetStack() {
        val result = CreateAeronauticsTarget.assess(
            GameEnvironment("1.21.1", "NeoForge", 21, completeMods)
        )
        assertTrue(result.compatible)
        assertTrue(result.blockers.isEmpty())
    }

    @Test
    fun rejectsDesktopOpenGlBelowMinecraftBaseline() {
        val result = CreateAeronauticsTarget.assess(
            GameEnvironment("1.21.1", "NeoForge", 21, completeMods, desktopGlVersion = "3.1")
        )
        assertFalse(result.compatible)
        assertTrue(result.blockers.any { it.contains("OpenGL 3.1") })
    }

    @Test
    fun acceptsDesktopOpenGlBaseline() {
        val result = CreateAeronauticsTarget.assess(
            GameEnvironment("1.21.1", "NeoForge", 21, completeMods, desktopGlVersion = "3.2")
        )
        assertTrue(result.compatible)
    }

    @Test
    fun rejectsWrongMinecraftVersion() {
        val result = CreateAeronauticsTarget.assess(
            GameEnvironment("1.20.1", "NeoForge", 21, completeMods)
        )
        assertFalse(result.compatible)
        assertTrue(result.blockers.any { it.contains("1.21.1") })
    }

    @Test
    fun rejectsOldJavaRuntime() {
        val result = CreateAeronauticsTarget.assess(
            GameEnvironment("1.21.1", "NeoForge", 17, completeMods)
        )
        assertFalse(result.compatible)
        assertTrue(result.blockers.any { it.contains("Java 17") })
    }

    @Test
    fun rejectsForgeInsteadOfNeoForge() {
        val result = CreateAeronauticsTarget.assess(
            GameEnvironment("1.21.1", "Forge", 21, completeMods)
        )
        assertFalse(result.compatible)
        assertTrue(result.blockers.any { it.contains("NeoForge") })
    }

    @Test
    fun identifiesMissingDependencies() {
        val result = CreateAeronauticsTarget.assess(
            GameEnvironment("1.21.1", "NeoForge", 21, setOf("aeronautics"))
        )
        assertFalse(result.compatible)
        assertTrue(result.blockers.any { it.contains("create") && it.contains("sable") })
    }

    @Test
    fun rejectsOutdatedSableVersion() {
        val result = CreateAeronauticsTarget.assess(
            GameEnvironment(
                "1.21.1", "NeoForge", 21, completeMods,
                neoForgeVersion = "21.1.228",
                installedModVersions = mapOf(
                    "create" to "6.0.10",
                    "sable" to "2.0.6",
                    "aeronautics_bundled" to "1.3.3"
                )
            )
        )
        assertFalse(result.compatible)
        assertTrue(result.blockers.any { it.contains("sable 2.0.7") })
    }

    @Test
    fun acceptsTheRecommendedDependencySet() {
        val result = CreateAeronauticsTarget.assess(
            GameEnvironment(
                "1.21.1", "NeoForge", 21, completeMods,
                neoForgeVersion = "21.1.228",
                installedModVersions = mapOf(
                    "create" to "6.0.10",
                    "sable" to "2.0.7",
                    "aeronautics_bundled" to "1.3.3+mc1.21.1"
                )
            )
        )
        assertTrue(result.compatible)
    }

    @Test
    fun rejectsOlderNeoForgeBuild() {
        val result = CreateAeronauticsTarget.assess(
            GameEnvironment("1.21.1", "NeoForge", 21, completeMods, neoForgeVersion = "21.1.219")
        )
        assertFalse(result.compatible)
        assertTrue(result.blockers.any { it.contains("21.1.228") })
    }

    @Test
    fun warnsWhenInstalledVersionsAreUnknown() {
        val result = CreateAeronauticsTarget.assess(
            GameEnvironment("1.21.1", "NeoForge", 21, completeMods)
        )
        assertTrue(result.compatible)
        assertTrue(result.warnings.any { it.contains("version of sable") })
    }
    @Test
    fun warnsWhenIrisIsInstalledOrShadersAreEnabled() {
        val result = CreateAeronauticsTarget.assess(
            GameEnvironment("1.21.1", "NeoForge", 21, completeMods + "iris")
        )
        assertTrue(result.compatible)
        assertTrue(result.warnings.any { it.contains("Iris") })
    }

    @Test
    fun unsupportedNewerJavaIsNotAssumedCompatible() {
        val result = CreateAeronauticsTarget.assess(
            GameEnvironment("1.21.1", "NeoForge", 25, completeMods)
        )
        assertFalse(result.compatible)
        assertTrue(result.blockers.any { it.contains("Java 25") })
    }

    @Test
    fun unknownJavaIsNotTreatedAsCompatible() {
        val result = CreateAeronauticsTarget.assess(
            GameEnvironment("1.21.1", "NeoForge", null, completeMods)
        )
        assertFalse(result.compatible)
        assertTrue(result.blockers.any { it.contains("unknown") })
    }
}
