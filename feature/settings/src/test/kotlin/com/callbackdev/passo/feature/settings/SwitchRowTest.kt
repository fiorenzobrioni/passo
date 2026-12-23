package com.callbackdev.passo.feature.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.passo.core.designsystem.components.SwitchRow
import com.callbackdev.passo.core.designsystem.theme.PassoTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** A switch's row tells a screen reader whether it is on, before a touch and after it. */
@RunWith(AndroidJUnit4::class)
class SwitchRowTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun `the row says whether it is on`() {
        compose.setContent {
            var on by remember { mutableStateOf(false) }
            PassoTheme { SwitchRow(label = "Weekly summary", checked = on, onChange = { on = it }) }
        }

        compose.onNodeWithText("Weekly summary").assertIsOff().performClick().assertIsOn()
    }
}
