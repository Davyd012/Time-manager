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
        for (bottom in 300..1000 step 50) for (top in 40..bottom-60 step 40) {
            val anchorBottom = top + 45
            for (cardHeight in listOf(130, 230, 440, 720)) {
                val p = spotlightPlacement(30, bottom, top, anchorBottom, 12, cardHeight, 210)
                assertTrue(p.y in 30..bottom)
                assertTrue(p.maxHeight in 0..bottom-30)
                val actualHeight = minOf(cardHeight, p.maxHeight)
                val y = when (p.side) {
                    SpotlightSide.Above -> top - 12 - actualHeight
                    SpotlightSide.Below -> p.y
                    SpotlightSide.SafeCenter -> 30 + (bottom - 30 - actualHeight) / 2
                }
                assertTrue(y >= 30 && y + actualHeight <= bottom)
                if (p.side == SpotlightSide.Above) assertTrue(y + actualHeight <= top - 12)
                if (p.side == SpotlightSide.Below) assertTrue(y >= anchorBottom + 12)
            }
        }
    }
}
