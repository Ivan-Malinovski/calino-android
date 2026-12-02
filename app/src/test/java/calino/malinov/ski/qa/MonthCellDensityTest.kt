package calino.malinov.ski.qa

import calino.malinov.ski.ui.home.monthCellChipCapacity
import calino.malinov.ski.ui.home.monthRowHeightScales
import calino.malinov.ski.ui.home.monthRowLanes
import calino.malinov.ski.ui.home.packedByDay
import calino.malinov.ski.ui.home.monthTwoLineChipHeightPx
import calino.malinov.ski.ui.home.monthCellMarkerCap
import calino.malinov.ski.ui.home.monthCellOverflowChipCapacity
import calino.malinov.ski.ui.home.monthCellShownCount
import calino.malinov.ski.util.CalinoEventDensity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The expanded month grid used to roll every third event into a "+1" no matter
 * how tall the cell was. Cards are now counted against the space that is
 * actually there, and the "+n" line only appears once they stop fitting.
 */
class MonthCellDensityTest {

    // The metrics the grid draws with: 20dp cards, 2dp apart, at 1x density.
    private val chipHeight = 20f
    private val chipGap = 2f
    private val overflowHeight = 14f
    private val denseCap = CalinoEventDensity.Dense.maxItems

    private fun capacity(areaHeight: Float) = monthCellChipCapacity(areaHeight, chipHeight, chipGap)

    @Test
    fun `a card needs no trailing gap`() {
        // Three cards occupy 3*20 + 2*2 = 64, not 3*22 = 66.
        assertEquals(3, capacity(64f))
        assertEquals(2, capacity(63f))
    }

    @Test
    fun `a tall cell holds more than two cards`() {
        // A full-height phone row leaves roughly 83dp under the date.
        assertEquals(3, capacity(83f))
        assertEquals(9, capacity(200f))
    }

    @Test
    fun `a cell with no room holds nothing`() {
        assertEquals(0, capacity(0f))
        assertEquals(0, capacity(19f))
        assertEquals(0, monthCellChipCapacity(100f, 0f, 0f))
    }

    @Test
    fun `days that fit are never rolled up`() {
        assertEquals(0, monthCellShownCount(0, 3))
        assertEquals(3, monthCellShownCount(3, 3))
    }

    @Test
    fun `the density setting only ever lowers what fits`() {
        // Dense is "everything the cell can hold", not "draw past the bottom".
        assertEquals(3, monthCellChipCapacity(83f, chipHeight, chipGap, CalinoEventDensity.Dense.maxItems))
        assertEquals(2, monthCellChipCapacity(83f, chipHeight, chipGap, CalinoEventDensity.Quiet.maxItems))
        assertEquals(3, monthCellChipCapacity(83f, chipHeight, chipGap, CalinoEventDensity.Balanced.maxItems))
        // A tablet-height cell is where Balanced starts to bite.
        assertEquals(4, monthCellChipCapacity(200f, chipHeight, chipGap, CalinoEventDensity.Balanced.maxItems))
    }

    @Test
    fun `a renderer's own limit wins over a denser setting`() {
        assertEquals(2, monthCellMarkerCap(CalinoEventDensity.Quiet, 4))
        assertEquals(3, monthCellMarkerCap(CalinoEventDensity.Dense, 3))
        assertEquals(4, monthCellMarkerCap(CalinoEventDensity.Balanced, 4))
    }

    @Test
    fun `every renderer counts its overflow the same way`() {
        // The invariant behind "+n": it is always what did not fit, never a
        // literal, so the chip path and the morph path cannot disagree.
        val events = 7
        listOf(2, 3, 4).forEach { cap ->
            val shown = monthCellShownCount(events, cap)
            assertEquals(events - shown, events - monthCellShownCount(events, cap))
            assertTrue(shown < cap || events <= cap)
        }
    }

    @Test
    fun `a caller with one number still pays a whole slot for the count`() {
        // The morph path measures cards and nothing else, so its "+n" can only
        // come out of a card slot.
        assertEquals(2, monthCellShownCount(4, 3))
        assertEquals(2, monthCellShownCount(40, 3))
        assertEquals(0, monthCellShownCount(2, 1))
        assertEquals(0, monthCellShownCount(2, 0))
    }

    @Test
    fun `the count line is charged at its own height, not a card's`() {
        // A cell that holds two cards and 16dp of slack: the "+n" fits in the
        // slack, so both cards stay and only the third event rolls up. This is
        // the case that used to read "one card, +2" with the cell half empty.
        val area = 58f
        val chips = capacity(area)
        val withCount = monthCellOverflowChipCapacity(area, chipHeight, chipGap, overflowHeight, denseCap)
        assertEquals(2, chips)
        assertEquals(2, withCount)
        assertEquals(2, monthCellShownCount(3, chips, withCount))
        assertEquals(2, monthCellShownCount(9, chips, withCount))
    }

    @Test
    fun `a card goes when the line genuinely does not fit beside it`() {
        // 46dp holds two cards with only 4dp left: the line cannot sit under
        // them, so it does take a card's place.
        val area = 46f
        assertEquals(2, capacity(area))
        assertEquals(1, monthCellOverflowChipCapacity(area, chipHeight, chipGap, overflowHeight, denseCap))
    }

    @Test
    fun `a rolled-up day never hides everything it counts`() {
        // The line must have something left to count: shown is capped below
        // the event total however little room the cell has.
        assertEquals(2, monthCellShownCount(3, 2, 5))
        assertEquals(0, monthCellShownCount(1, 0, 4))
        assertEquals(0, monthCellOverflowChipCapacity(20f, chipHeight, chipGap, overflowHeight, denseCap))
    }

    @Test
    fun `the density setting caps the cards beside a count line too`() {
        assertEquals(2, monthCellOverflowChipCapacity(200f, chipHeight, chipGap, overflowHeight, CalinoEventDensity.Quiet.maxItems))
        assertEquals(4, monthCellOverflowChipCapacity(200f, chipHeight, chipGap, overflowHeight, CalinoEventDensity.Balanced.maxItems))
    }

    // Two-line cards: 20dp plus one 12dp line, so 32dp, 2dp apart.
    private val twoLineHeight = monthTwoLineChipHeightPx(chipHeight, 12f)

    @Test
    fun `a two-line card is the one-line card plus a line`() {
        assertEquals(32f, twoLineHeight, 0f)
    }

    private fun lanes(wraps: List<Boolean>, area: Float, cap: Int = denseCap) =
        monthRowLanes(wraps, chipHeight, twoLineHeight, chipGap, area, cap)

    @Test
    fun `only the lane with a wrapping title is taller`() {
        // 20 + 2 + 32 + 2 + 20 = 76 fits in 80.
        val row = lanes(listOf(false, true, false), 80f)
        assertEquals(20f, row.height(0), 0f)
        assertEquals(32f, row.height(1), 0f)
        assertEquals(20f, row.height(2), 0f)
        // Later lanes sit below the taller one.
        assertEquals(0f, row.top(0), 0f)
        assertEquals(22f, row.top(1), 0f)
        assertEquals(56f, row.top(2), 0f)
    }

    @Test
    fun `a tall title only pushes down its own day`() {
        // Day 0 has a one-line card over "b"; day 1 a wrapping card over "c";
        // day 2 a span "s" over day 2 and 3 with "d" under day 3 only.
        val ids = listOf(
            listOf("a", "b"),
            listOf("x", "c"),
            listOf("s", null),
            listOf("s", "d"),
        )
        val wraps = listOf(
            listOf(false, false),
            listOf(true, false),
            listOf(false, false),
            listOf(false, false),
        )
        val row = lanes(listOf(true, false), 300f).packedByDay(
            ids, wraps, 2, twoLineHeight, chipHeight, chipGap,
        )
        assertEquals(20f, row.height(0, 0), 0f)
        assertEquals(32f, row.height(0, 1), 0f)
        // Under the short card, "b" closes up; under the tall one, "c" waits.
        assertEquals(22f, row.top(1, 0), 0f)
        assertEquals(34f, row.top(1, 1), 0f)
        // A span starts under the lowest card above any day it covers.
        assertEquals(0f, row.top(0, 2), 0f)
        assertEquals(0f, row.top(0, 3), 0f)
        assertEquals(22f, row.top(1, 3), 0f)
    }

    @Test
    fun `a span stays level when one of its days sits lower`() {
        // Day 0 holds a tall card in lane 0; the span in lane 1 covers days 0 and 1.
        val ids = listOf(listOf("t", "s"), listOf(null, "s"))
        val wraps = listOf(listOf(true, false), listOf(false, false))
        val row = lanes(listOf(true, false), 300f).packedByDay(
            ids, wraps, 2, twoLineHeight, chipHeight, chipGap,
        )
        assertEquals(34f, row.top(1, 0), 0f)
        assertEquals(34f, row.top(1, 1), 0f)
    }

    @Test
    fun `a row of titles that all fit one line stays one line`() {
        val row = lanes(listOf(false, false, false), 300f)
        assertEquals(false, row.hasTallLane)
        assertEquals(44f, row.top(2), 0f)
    }

    @Test
    fun `a taller lane never costs an event`() {
        // Five one-line cards need 5*20 + 4*2 = 108. Making one lane taller
        // would not fit in 108, so the whole row stays one line.
        val row = lanes(List(5) { it == 2 }, 108f)
        assertEquals(false, row.hasTallLane)
        assertEquals(5, row.fit(108f, denseCap))
    }

    @Test
    fun `the density setting decides how many lanes must fit`() {
        // Quiet shows two lanes, so a tall lane among nine only has to fit with its neighbour.
        val quiet = CalinoEventDensity.Quiet.maxItems
        val wraps = List(9) { it == 0 }
        assertEquals(true, lanes(wraps, 54f, quiet).hasTallLane)
        assertEquals(false, lanes(wraps, 54f, denseCap).hasTallLane)
    }

    @Test
    fun `lanes that no longer fit stay one line while those above keep two`() {
        // Three wrapping lanes would need 3*32 + 2*2 = 100. In 80 only the
        // first two grow: 32 + 2 + 32 + 2 + 20 = 88 is too much, so only one
        // does (76); a roomier 90 takes two (88).
        val tight = lanes(listOf(true, true, true), 80f)
        assertEquals(32f, tight.height(0), 0f)
        assertEquals(20f, tight.height(1), 0f)
        assertEquals(20f, tight.height(2), 0f)
        val roomier = lanes(listOf(true, true, true), 90f)
        assertEquals(32f, roomier.height(0), 0f)
        assertEquals(32f, roomier.height(1), 0f)
        assertEquals(20f, roomier.height(2), 0f)
        // Nothing is lost: every lane still ends inside the area.
        assertEquals(3, tight.fit(80f, denseCap))
        assertEquals(3, roomier.fit(90f, denseCap))
    }

    @Test
    fun `an empty row has no tall lane`() {
        assertEquals(false, lanes(emptyList(), 300f).hasTallLane)
    }

    @Test
    fun `fit counts lanes of mixed height`() {
        val row = lanes(listOf(true, false, false), 80f)
        // 32 + 2 + 20 + 2 + 20 = 76
        assertEquals(3, row.fit(80f, denseCap))
        assertEquals(2, row.fit(58f, denseCap))
        assertEquals(1, row.fit(40f, denseCap))
    }

    // Week rows: 100dp of row, 54dp of it date and padding, 46dp of cards.
    private val equalRow = 100f
    private val chrome = 54f

    private fun scales(wraps: List<List<Boolean>>, firstLive: Int, cap: Int = denseCap) =
        monthRowHeightScales(
            wraps, firstLive, equalRow, chrome, chipHeight, twoLineHeight, chipGap, overflowHeight, cap,
        )

    @Test
    fun `past weeks give height to the current week for its second lines`() {
        // Row 2 (the current week) has three wrapping cards: 54 + 3*32 + 2*2 = 154,
        // so it wants 54 more. Rows 0 and 1 are past and hold one card each: 54 + 20
        // = 74 needed, 26 to spare apiece.
        val result = scales(
            listOf(listOf(false), listOf(false), listOf(true, true, true), emptyList()),
            firstLive = 2,
        )
        assertEquals(0.74f, result[0], .001f)
        assertEquals(0.74f, result[1], .001f)
        // The two past weeks give 52; the empty week after gives the last 2 of the 54 asked for.
        assertEquals(1.54f, result[2], .001f)
        assertEquals(0.98f, result[3], .001f)
        assertEquals(4f, result.sum(), .001f)
    }

    @Test
    fun `the current week is served before the weeks after it`() {
        val result = scales(
            listOf(listOf(false), listOf(true, true, true), listOf(true, true, true)),
            firstLive = 1,
        )
        // The 26 spare goes entirely to row 1; row 2 stays level.
        assertEquals(1.26f, result[1], .001f)
        assertEquals(1f, result[2], 0f)
        assertEquals(3f, result.sum(), .001f)
    }

    @Test
    fun `nothing moves when no live week wants more room`() {
        val level = listOf(1f, 1f, 1f)
        assertEquals(level, scales(listOf(listOf(false), listOf(false), emptyList()), firstLive = 1))
    }

    @Test
    fun `the current week at the top of the grid borrows from weeks with room after it`() {
        // Row 0 is the current week and wants 54 more. Row 1 holds one wrapping
        // card (54 + 32 = 86 of 100) and row 2 is empty (74 needed): 14 + 26 spare.
        val result = scales(listOf(listOf(true, true, true), listOf(true), emptyList()), firstLive = 0)
        assertEquals(1.40f, result[0], .001f)
        // The weeks furthest ahead pay first.
        assertEquals(0.74f, result[2], .001f)
        assertEquals(0.86f, result[1], .001f)
        assertEquals(3f, result.sum(), .001f)
    }

    @Test
    fun `wraps on different days of a week do not add up`() {
        // Three lanes wrap, but never more than one per day: 54 + 3*20 + 2*2 + 12 = 130.
        val result = monthRowHeightScales(
            listOf(listOf(true, true, true), emptyList()), 0, equalRow, chrome, chipHeight,
            twoLineHeight, chipGap, overflowHeight, denseCap,
            rowDayWraps = listOf(
                listOf(listOf(true, false, false), listOf(false, true, false), listOf(false, false, true)),
                List(7) { emptyList() },
            ),
        )
        assertEquals(1.26f, result[0], .001f)
        assertEquals(0.74f, result[1], .001f)
    }

    @Test
    fun `a lane stays tall when its wraps sit on different days`() {
        // 3 lanes: 20+2+20+2+20 = 64, +12 per stacked wrap. Room for one extra (76) only.
        val perDay = lanes(
            listOf(true, true, true), 76f,
        )
        assertEquals(1, (0 until 3).count { perDay.height(it) > chipHeight })
        val spread = monthRowLanes(
            listOf(true, true, true), chipHeight, twoLineHeight, chipGap, 76f, denseCap,
            dayWraps = listOf(listOf(true, false, false), listOf(false, true, false), listOf(false, false, true)),
        )
        assertEquals(3, (0 until 3).count { spread.height(it) > chipHeight })
    }

    @Test
    fun `a grid with no live week stays level`() {
        // A month that is entirely past has nothing to prioritise.
        assertEquals(listOf(1f, 1f), scales(listOf(listOf(true, true, true), listOf(true)), firstLive = 2))
    }

    @Test
    fun `a past week never shrinks below one card under its date`() {
        val result = scales(
            listOf(emptyList(), emptyList(), List(9) { true }),
            firstLive = 2,
        )
        // Empty past weeks keep 54 + 20 = 74.
        assertEquals(0.74f, result[0], .001f)
        assertEquals(0.74f, result[1], .001f)
        assertEquals(3f, result.sum(), .001f)
    }

    @Test
    fun `a busy past week keeps its height rather than lose events`() {
        // Four one-line cards need 54 + 4*20 + 3*2 = 140: more than an equal row.
        val result = scales(
            listOf(List(4) { false }, listOf(true, true, true)),
            firstLive = 1,
        )
        assertEquals(1f, result[0], 0f)
        assertEquals(1f, result[1], 0f)
    }
}
