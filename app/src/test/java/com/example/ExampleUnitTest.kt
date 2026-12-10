package com.example

import com.example.data.PlaceholderAiRepository
import com.example.data.VelocityConfig
import com.example.data.local.InstalledPackEntity
import com.example.viewmodel.ModConverterEngine
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun modConverter_upgradesLegacyJavaZipCleanly() {
        val (report, pack) = ModConverterEngine.convert(
            sourceName = "SweatPack",
            sourceVersion = "1.18.30",
            sourceFormat = "Java .zip",
            targetVersion = "1.21.50",
            targetFormat = "Bedrock .mcpack"
        )
        assertEquals("1.21.50", pack.targetMcVersion)
        assertEquals("HEALTHY", pack.healthStatus)
        assertTrue(report.compatibilityScore >= 85)
        assertTrue(report.stepsCompleted.isNotEmpty())
    }

    @Test
    fun packHealthCheck_flagsBrokenAndOutdatedPacks() {
        val packs = listOf(
            InstalledPackEntity(
                id = 1,
                name = "GoodPack",
                packType = "RESOURCE",
                format = ".mcpack",
                version = "1.0",
                targetMcVersion = "1.21.50",
                uuid = "uuid-1",
                sizeMb = 2.0,
                isEnabled = true,
                priorityOrder = 0,
                healthStatus = "HEALTHY",
                healthNote = "OK"
            ),
            InstalledPackEntity(
                id = 2,
                name = "BrokenArchive",
                packType = "ARCHIVE",
                format = ".zip",
                version = "1.0",
                targetMcVersion = "1.18.30",
                uuid = "uuid-2",
                sizeMb = 8.0,
                isEnabled = false,
                priorityOrder = 1,
                healthStatus = "BROKEN",
                healthNote = "Needs conversion"
            )
        )
        val summary = ModConverterEngine.analyzeHealth(packs, "1.21.50")
        assertEquals(1, summary.healthyCount)
        assertEquals(1, summary.brokenCount)
        assertTrue(summary.issues.isNotEmpty())
    }

    @Test
    fun placeholderAi_returnsSampleModeResult() = runTest {
        val repo = PlaceholderAiRepository()
        val result = repo.generateSetupAndIdea("bedwars speedbridge HUD", VelocityConfig())
        assertTrue(result.isSampleMode)
        assertTrue(result.recommendedConfig.pvpVisuals.bridgerHelperEnabled)
    }
}
