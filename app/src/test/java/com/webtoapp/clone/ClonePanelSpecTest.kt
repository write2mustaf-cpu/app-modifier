package com.webtoapp.clone

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ClonePanelSpecTest {

    private fun window(title: String, iconAsset: String = "") = WindowSpec().apply {
        this.title = title
        this.iconAsset = iconAsset
        buttons = mutableListOf(
            WindowSpec.Button().apply {
                id = "ok"
                text = "OK"
                action = WindowSpec.ACTION_CLOSE
            }
        )
    }

    private fun config(
        announcementEnabled: Boolean = true,
        window: WindowSpec? = window("Panel"),
        second: WindowSpec? = null
    ) = CloneConfig().apply {
        this.announcementEnabled = announcementEnabled
        this.announcementWindow = window
        this.secondWindow = second
    }

    @Test
    fun theBubbleOnlyExistsWhenThePanelHasSomethingToShow() {
        assertNull("a disabled announcement leaves no panel", ClonePanelSpec.primary(config(announcementEnabled = false)))
        assertNull("a window without buttons is not a panel", ClonePanelSpec.primary(config(window = WindowSpec())))
        assertNull(ClonePanelSpec.primary(null))

        val panel = ClonePanelSpec.primary(config())
        assertNotNull(panel)
        assertEquals("Panel", panel!!.title)
    }

    @Test
    fun theSecondWindowIsOnlyOfferedWhenItCanBeShown() {
        assertNull(ClonePanelSpec.next(config()))
        assertNull(ClonePanelSpec.next(config(second = WindowSpec())))

        val next = ClonePanelSpec.next(config(second = window("Second")))
        assertEquals("Second", next!!.title)
    }

    @Test
    fun theBubbleBorrowsThePanelIconAsset() {
        assertEquals("", ClonePanelSpec.iconAsset(config()))
        assertEquals("", ClonePanelSpec.iconAsset(null))
        assertEquals(
            "clone_window_icon.png",
            ClonePanelSpec.iconAsset(config(window = window("Panel", iconAsset = "clone_window_icon.png")))
        )
    }
}
