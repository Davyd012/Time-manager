package no.timnor.app.shared.features.shared_hours.presentation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SpotlightPlacementTest {
    @Test fun prefersAboveWhenItFits() {
        assertEquals(SpotlightPlacement(338, 508, SpotlightSide.Above),
            spotlightPlacement(30, 800, 550, 610, 12, 200, 210))
    }
    @Test fun flipsBelowForNearTopTarget() {
        assertEquals(SpotlightPlacement(172, 628, SpotlightSide.Below),
            spotlightPlacement(30, 800, 100, 160, 12, 200, 210))
    }
    @Test fun constrainedCardUsesLargestSide() {
        assertEquals(SpotlightPlacement(30, 358, SpotlightSide.Above),
            spotlightPlacement(30, 800, 400, 500, 12, 490, 210))
    }
    @Test fun safeCenterWhenNeitherSideFits() {
        assertEquals(SpotlightPlacement(30, 360, SpotlightSide.SafeCenter),
            spotlightPlacement(30, 390, 150, 260, 12, 250, 210))
    }
    @Test fun variesHeightAndTargetAcrossHundredsOfLayouts() {
        for (bottom in 240..1200 step 24) for (top in 30..bottom-50 step 28) {
            val anchorBottom = top + 48
            for (cardHeight in listOf(100, 220, 440, 800)) {
                val p = spotlightPlacement(24, bottom, top, anchorBottom, 16, cardHeight, 208)
                assertTrue(p.y in 24..bottom)
                assertTrue(p.maxHeight in 0..bottom-24)
                val actualHeight = minOf(cardHeight, p.maxHeight)
                val y = when (p.side) {
                    SpotlightSide.Above -> top - 16 - actualHeight
                    SpotlightSide.Below -> p.y
                    SpotlightSide.SafeCenter -> 24 + (bottom - 24 - actualHeight) / 2
                }
                assertTrue(y >= 24 && y + actualHeight <= bottom)
                if (p.side == SpotlightSide.Above) assertTrue(y + actualHeight <= top - 16)
                if (p.side == SpotlightSide.Below) assertTrue(y >= anchorBottom + 16)
            }
        }
    }
}
