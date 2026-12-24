package com.focusguard

import com.focusguard.data.validateBackup
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ImportValidationTest {
    @Test fun acceptsMinimalVersionOne() { validateBackup("""{"version":1}""") }
    @Test fun rejectsBadFiles() {
        listOf("not json", """{"version":9}""", """{"version":1,"unlocks":[-1]}""",
            """{"version":1,"attempts":[{"pkg":"","time":1}]}""").forEach {
            assertThrows(Exception::class.java) { validateBackup(it) }
        }
    }
}
