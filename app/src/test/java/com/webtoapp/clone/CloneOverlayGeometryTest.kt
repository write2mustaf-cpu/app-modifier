package com.webtoapp.clone

import org.junit.Assert.assertEquals
import org.junit.Test

class CloneOverlayGeometryTest {

    @Test
    fun aBubbleInsideTheScreenKeepsItsPosition() {
        assertEquals(120, CloneOverlayGeometry.clampX(120, 1080, 150))
        assertEquals(400, CloneOverlayGeometry.clampY(400, 1920, 150))
    }

    @Test
    fun draggingPastAnEdgeKeepsTheWholeBubbleVisible() {
        assertEquals(0, CloneOverlayGeometry.clampX(-90, 1080, 150))
        assertEquals(0, CloneOverlayGeometry.clampY(-40, 1920, 150))
        assertEquals(930, CloneOverlayGeometry.clampX(1200, 1080, 150))
        assertEquals(1770, CloneOverlayGeometry.clampY(2400, 1920, 150))
    }

    @Test
    fun aBubbleLargerThanTheScreenSticksToTheCorner() {
        assertEquals(0, CloneOverlayGeometry.clampX(200, 100, 150))
        assertEquals(0, CloneOverlayGeometry.clampY(200, 100, 150))
    }

    @Test
    fun unknownScreenSizeNeverProducesANegativeOffset() {
        assertEquals(0, CloneOverlayGeometry.clampX(0, 0, 150))
        assertEquals(0, CloneOverlayGeometry.clampY(-50, 0, 150))
        assertEquals(0, CloneOverlayGeometry.maxOffset(0, 150))
        assertEquals(930, CloneOverlayGeometry.maxOffset(1080, 150))
    }
}
