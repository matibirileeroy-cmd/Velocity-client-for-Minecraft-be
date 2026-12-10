package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CrosshairBehavior
import com.example.data.HudPreset
import com.example.data.VelocityConfig
import com.example.viewmodel.ModConverterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Velocity Client", appName)
  }

  @Test
  fun `config json round trip preserves crosshair and preset`() {
    val original = VelocityConfig.forPreset(HudPreset.FULL_INFO)
    val json = original.toJsonString()
    val decoded = VelocityConfig.fromJsonString(json).getOrThrow()
    assertEquals(HudPreset.FULL_INFO, decoded.preset)
    assertEquals(CrosshairBehavior.DYNAMIC_LOCK, decoded.crosshair.behavior)
    assertTrue(decoded.pvpVisuals.blockOutlineChroma)
  }

  @Test
  fun `mod converter upgrades legacy java zip cleanly`() {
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
  }
}
