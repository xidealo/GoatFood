package com.bunbeauty.designsystem.ui.element.textfield

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bunbeauty.designsystem.theme.FoodDeliveryTheme
import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import papakarlo.designsystem.generated.resources.Res
import papakarlo.designsystem.generated.resources.hint_create_address_street

@RunWith(AndroidJUnit4::class)
class FoodDeliveryTextFieldWithMenuTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun streetSuggestionCanBeSelectedWithAppComposeRuntime() {
        var selectedSuggestion: SuggestionUi? = null
        composeRule.setContent {
            FoodDeliveryTheme {
                FoodDeliveryTextFieldWithMenu(
                    expanded = true,
                    onExpandedChange = {},
                    onSuggestionClick = { selectedSuggestion = it },
                    value = "",
                    labelStringId = Res.string.hint_create_address_street,
                    onValueChange = {},
                    suggestionsList = persistentListOf(SuggestionUi(id = "1", value = "Ленина")),
                )
            }
        }

        composeRule.onNodeWithText("Улица*").assertIsDisplayed()
        composeRule.onNodeWithText("Ленина").performClick()

        assertEquals("1", selectedSuggestion?.id)
    }
}
