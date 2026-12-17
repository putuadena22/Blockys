package com.example

import com.example.core.REST_DURATION_MS
import com.example.core.getRemainingRestFormatted
import com.example.ui.theme.blokysCopyFor
import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun restDurationIsTwoHoursAndLocalizedMessagesMatch() {
    assertEquals(2L * 60L * 60L * 1000L, REST_DURATION_MS)
    assertEquals("02:00:00", getRemainingRestFormatted(REST_DURATION_MS, 0L))
    assertTrue(blokysCopyFor("English").restMessage.contains("2 hours"))
    assertTrue(blokysCopyFor("Bahasa Indonesia").restMessage.contains("2 jam"))
  }
}
