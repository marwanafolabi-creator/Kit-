package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

import com.example.payments.WavePaymentService
import com.example.ui.ScreenOrientationMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assert(appName == "Apex Monsters" || appName == "Apex Monstres")
  }

  @Test
  fun `orientation mode cycles cleanly`() {
    assertEquals(ScreenOrientationMode.LANDSCAPE, ScreenOrientationMode.AUTO.next())
    assertEquals(ScreenOrientationMode.PORTRAIT, ScreenOrientationMode.LANDSCAPE.next())
    assertEquals(ScreenOrientationMode.AUTO, ScreenOrientationMode.PORTRAIT.next())
  }

  @Test
  fun `orange money and wave recipient numbers are allowed`() {
    assert(WavePaymentService.ALLOWED_RECIPIENT_NUMBERS.contains("0150604314"))
    assert(WavePaymentService.ALLOWED_RECIPIENT_NUMBERS.contains("0712607092"))
  }
}
