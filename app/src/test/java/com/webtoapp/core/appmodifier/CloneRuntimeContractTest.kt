package com.webtoapp.core.appmodifier

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CloneRuntimeContractTest {

    private val launcherSource = File("../clone-host/src/main/java/com/webtoapp/clone/CloneLauncherActivity.java")
    private val windowSource = File("../clone-host/src/main/java/com/webtoapp/clone/CloneWindow.java")

    private fun launcher(): String {
        assertTrue("clone launcher source missing: ${launcherSource.absolutePath}", launcherSource.isFile)
        return launcherSource.readText()
    }

    @Test
    fun cloneRuntimeNeverRemovesItsOwnTask() {
        val source = launcher()

        assertFalse(
            "finishAndRemoveTask() destroys the task that is about to receive the target activity",
            source.contains("finishAndRemoveTask")
        )
        assertTrue(
            "the target must replace the launcher atomically via NEW_TASK | CLEAR_TASK",
            source.contains("FLAG_ACTIVITY_CLEAR_TASK")
        )
    }

    @Test
    fun everyTargetLaunchGoesThroughOneGuardedEntryPoint() {
        val source = launcher()
        val openTarget = source.substringAfter("private void openTarget()").substringBefore("private void startNetworkWatch")
        val guardIndex = source.indexOf("if (targetLaunched) return;")

        assertTrue("openTarget() must be idempotent", guardIndex > 0)
        assertEquals(
            "no stage may launch the target on its own",
            2,
            Regex("startActivity\\(").findAll(source).count()
        )
        assertTrue(
            "openTarget() must run only after the chain is done",
            openTarget.contains("targetLaunched = true")
        )
    }

    @Test
    fun stagesDismissThePreviousWindowBeforeShowingTheNext() {
        val source = launcher()
        val window = windowSource.readText()

        assertTrue("CloneWindow must expose a synchronous reset", window.contains("public static void dismissActive()"))
        assertTrue(
            "an activation success window outranks the announcement and would swallow it",
            source.substringAfter("private boolean showAnnouncement()").substringBefore("private void startNetworkWatch")
                .contains("CloneWindow.dismissActive()")
        )
        assertTrue(
            "a re-shown activation prompt must not stack on the old dialog",
            source.substringAfter("private void showActivationPrompt").substringBefore("private boolean runActivation")
                .contains("CloneWindow.dismissActive()")
        )
    }

    @Test
    fun backIsIgnoredWhileTheChainIsRunning() {
        val source = launcher()
        val back = source.substringAfter("public void onBackPressed()").substringBefore("onDestroy")

        assertTrue("back must not close the clone before the target runs", back.contains("return;"))
        assertTrue(back.contains("targetLaunched"))
    }
}
