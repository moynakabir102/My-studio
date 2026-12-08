package com.example

import android.content.Context
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.example.util.QrCodeHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("ASIF RANA", appName)
  }

  @Test
  fun `generateQrBitmap produces valid bitmap for shared app url`() {
    val bitmap = QrCodeHelper.generateQrBitmap(QrCodeHelper.SHARED_APP_URL, 256)
    assertNotNull(bitmap)
    assertEquals(256, bitmap!!.width)
    assertEquals(256, bitmap.height)

    var hasBlack = false
    var hasWhite = false
    for (x in 0 until bitmap.width step 4) {
      for (y in 0 until bitmap.height step 4) {
        val pixel = bitmap.getPixel(x, y)
        if (pixel == Color.BLACK) hasBlack = true
        if (pixel == Color.WHITE) hasWhite = true
      }
    }
    assertTrue(hasBlack && hasWhite)
  }

  @Test
  fun `spot road map localized strings are available in all languages`() {
    com.example.model.AppLanguage.entries.forEach { lang ->
      val title = com.example.model.AppStrings.spotRoadMapTitle(lang)
      val subtitle = com.example.model.AppStrings.spotRoadMapSubtitle(lang)
      val mapsBtn = com.example.model.AppStrings.openInGoogleMaps(lang)
      assertTrue(title.isNotBlank())
      assertTrue(subtitle.isNotBlank())
      assertTrue(mapsBtn.isNotBlank())
    }
  }
}
