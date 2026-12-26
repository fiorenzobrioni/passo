package com.callbackdev.passo.core.domain.backup

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset

/** Which automatic copies stay, and when a failure is told (docs/adr/0017-automatic-copy.md). */
class AutoBackupTest {
    private fun copy(day: String, hour: Int = 3) =
        AutoCopy("$day-$hour", LocalDate.parse(day).atTime(hour, 0).toInstant(ZoneOffset.UTC))

    private fun kept(copies: List<AutoCopy>) = (copies - CopyRotation.expired(copies, ZoneOffset.UTC).toSet()).map {
        it.uri
    }

    @Test
    fun `a year of daily copies thins out to three days and the two months before`() {
        // Written one a day and thinned out each time, as Passo does.
        var copies = emptyList<AutoCopy>()
        var day = LocalDate.of(2026, 1, 1)
        while (day <= LocalDate.of(2026, 12, 25)) {
            copies = copies + copy(day.toString())
            copies = copies - CopyRotation.expired(copies, ZoneOffset.UTC).toSet()
            day = day.plusDays(1)
        }
        assertThat(copies.map { it.uri })
            .containsExactly("2026-10-31-3", "2026-11-30-3", "2026-12-23-3", "2026-12-24-3", "2026-12-25-3")
    }

    @Test
    fun `of one day only the last copy stays`() {
        assertThat(kept(listOf(copy("2026-12-25", 3), copy("2026-12-25", 18)))).containsExactly("2026-12-25-18")
    }

    @Test
    fun `days without a copy do not count`() {
        assertThat(kept(listOf(copy("2026-01-10"), copy("2026-04-02"), copy("2026-08-20")))).hasSize(3)
    }

    @Test
    fun `a lost folder is told at once, a copy that failed after three days, either again after thirty`() {
        val day = LocalDate.of(2026, 12, 1)
        val since = day.atStartOfDay().toInstant(ZoneOffset.UTC)
        fun due(reason: CopyFailureReason, toldOn: LocalDate?, today: LocalDate) =
            CopyAlerts.isDue(CopyFailure(reason, since), toldOn, today, ZoneOffset.UTC)

        assertThat(due(CopyFailureReason.FOLDER_LOST, null, day)).isTrue()
        assertThat(due(CopyFailureReason.FOLDER_LOST, day, day.plusDays(29))).isFalse()
        assertThat(due(CopyFailureReason.FOLDER_LOST, day, day.plusDays(30))).isTrue()
        assertThat(due(CopyFailureReason.NOT_WRITTEN, null, day.plusDays(2))).isFalse()
        assertThat(due(CopyFailureReason.NOT_WRITTEN, null, day.plusDays(3))).isTrue()
    }

    @Test
    fun `a copy is named by its minute`() {
        assertThat(
            BackupCodec.copyName(LocalDateTime.of(2026, 12, 26, 3, 5)),
        ).isEqualTo("passo-auto-2026-12-26-0305.json")
    }
}
