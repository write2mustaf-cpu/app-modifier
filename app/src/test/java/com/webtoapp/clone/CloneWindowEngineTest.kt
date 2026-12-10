package com.webtoapp.clone

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class CloneWindowEngineTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    private fun flatten(view: View): List<View> {
        val result = mutableListOf(view)
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                result.addAll(flatten(view.getChildAt(index)))
            }
        }
        return result
    }

    private fun spec() = WindowSpec().apply {
        title = "عنوان الإعلان"
        content = "محتوى الإعلان"
        theme = "DARK"
        cornerRadiusDp = 18
        widthPercent = 80
        buttons = listOf(
            WindowSpec.Button().apply {
                text = "إغلاق"
                action = WindowSpec.ACTION_CLOSE
                style = "OUTLINE"
            },
            WindowSpec.Button().apply {
                text = "فتح"
                action = WindowSpec.ACTION_OPEN_URL
                value = "https://example.com"
            }
        )
    }

    @Test
    fun rendersTitleContentAndButtons() {
        val view = CloneWindowView.create(context, spec(), null)
        val views = flatten(view)

        val texts = views.filterIsInstance<TextView>().map { it.text.toString() }
        assertTrue("title rendered", texts.contains("عنوان الإعلان"))
        assertTrue("content rendered", texts.contains("محتوى الإعلان"))

        val buttons = views.filterIsInstance<Button>()
        assertEquals(2, buttons.size)
        assertEquals("إغلاق", buttons[0].text.toString())
        assertEquals("فتح", buttons[1].text.toString())
    }

    @Test
    fun buttonClicksReachTheListener() {
        var clicked: WindowSpec.Button? = null
        val view = CloneWindowView.create(context, spec()) { _, button -> clicked = button }
        val button = flatten(view).filterIsInstance<Button>().first()

        button.performClick()

        assertNotNull(clicked)
        assertEquals(WindowSpec.ACTION_CLOSE, clicked!!.action)
    }

    @Test
    fun inputFieldAppearsOnlyWhenRequested() {
        val plain = flatten(CloneWindowView.create(context, spec(), null))
        assertEquals(0, plain.filterIsInstance<EditText>().size)

        val withInput = spec().apply {
            inputHint = "رمز التفعيل"
            inputSecret = true
        }
        val views = flatten(CloneWindowView.create(context, withInput, null))
        val inputs = views.filterIsInstance<EditText>()
        assertEquals(1, inputs.size)
        assertEquals("رمز التفعيل", inputs[0].hint.toString())

        val rendered = CloneWindowView(context, withInput, null)
        rendered.build()
        assertEquals("", rendered.inputText())
    }

    @Test
    fun countdownTextFollowsSpecTemplate() {
        val window = spec().apply {
            autoCloseSeconds = 5
            countdownVisible = true
            countdownText = "باقي %d ثانية"
        }
        val view = CloneWindowView(context, window, null)
        view.build()
        view.updateCountdown(3)

        val texts = flatten(view.root()).filterIsInstance<TextView>().map { it.text.toString() }
        assertTrue(texts.any { it.contains("3") })
    }

    @Test
    fun specRoundTripsThroughJson() {
        val original = spec().apply {
            background = WindowSpec.parseColor("#FF102030")
            accent = WindowSpec.parseColor("#FF445566")
            autoCloseSeconds = 9
            draggable = true
            animation = "FADE"
            inputHint = "hint"
            contentIsHtml = true
        }
        val restored = WindowSpec.parse(original.toJson().toString())

        assertNotNull(restored)
        assertEquals(original.title, restored!!.title)
        assertEquals(original.content, restored.content)
        assertEquals(original.background, restored.background)
        assertEquals(original.accent, restored.accent)
        assertEquals(9, restored.autoCloseSeconds)
        assertTrue(restored.draggable)
        assertEquals("FADE", restored.animation)
        assertEquals("hint", restored.inputHint)
        assertTrue(restored.contentIsHtml)
        assertEquals(2, restored.buttons.size)
        assertEquals(WindowSpec.ACTION_OPEN_URL, restored.buttons[1].action)
        assertEquals("https://example.com", restored.buttons[1].value)
    }

    @Test
    fun colorParserHandlesSupportedFormats() {
        assertEquals(0, WindowSpec.parseColor(""))
        assertEquals(0, WindowSpec.parseColor("not-a-color"))
        assertEquals(0xFFFF0000.toInt(), WindowSpec.parseColor("#FF0000"))
        assertEquals(0x80FF0000.toInt(), WindowSpec.parseColor("#80FF0000"))
        assertEquals(0xFFFFFFFF.toInt(), WindowSpec.parseColor("#FFF"))
    }

    @Test
    fun singleWindowGuardPreventsOverlap() {
        val controller = org.robolectric.Robolectric.buildActivity(android.app.Activity::class.java)
            .setup()
            .get()
        val handler = android.os.Handler(android.os.Looper.getMainLooper())
        val actionHandler = object : CloneWindow.ActionHandler {
            override fun onLaunchTarget() = Unit
            override fun onNextWindow(next: WindowSpec?) = Unit
            override fun onSubmit(window: CloneWindow?, spec: WindowSpec?, input: String?): Boolean = false
        }

        val first = CloneWindow.show(controller, spec(), 50, handler, actionHandler)
        assertNotNull(first)
        val second = CloneWindow.show(controller, spec(), 10, handler, actionHandler)
        assertEquals(null, second)
        val higher = CloneWindow.show(controller, spec(), 90, handler, actionHandler)
        assertNotNull(higher)
        higher?.dismiss()
        controller.finish()
    }
}
