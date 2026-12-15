package com.bunbeauty.profile.presentation.profile

import kotlin.test.Test
import kotlin.test.assertEquals

class ProfileViewModelTest {
    @Test
    fun `app version includes version name and build number`() {
        val result = formatAppVersion(appVersion = "3.2.5", buildVersion = 330L)

        assertEquals("3.2.5 (330)", result)
    }
}
