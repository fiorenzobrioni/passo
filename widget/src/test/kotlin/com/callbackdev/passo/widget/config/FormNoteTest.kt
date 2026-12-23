package com.callbackdev.passo.widget.config

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.callbackdev.passo.widget.R
import com.callbackdev.passo.widget.WidgetKind
import com.callbackdev.passo.widget.WidgetPanel
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** The line under a card's preview says what that card carries: its panel, at the reader's text size. */
class FormNoteTest {
    private val fourByTwo = DpSize(320.dp, 180.dp)

    @Test
    fun `the panel's note names the hours or the last seven days`() {
        assertThat(formNote(WidgetKind.GLANCE, fourByTwo, showHours = true)).isEqualTo(R.string.glance_form_panel)
        assertThat(formNote(WidgetKind.GLANCE, fourByTwo, showHours = true, panel = WidgetPanel.WEEK))
            .isEqualTo(R.string.glance_form_panel_week)
    }

    @Test
    fun `at a text size that leaves no room for the bars, the note does not promise them`() {
        assertThat(formNote(WidgetKind.GLANCE, fourByTwo, showHours = true, fontScale = 2f))
            .isNotEqualTo(R.string.glance_form_panel)
    }
}
