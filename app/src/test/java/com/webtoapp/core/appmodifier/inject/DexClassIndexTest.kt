package com.webtoapp.core.appmodifier.inject

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DexClassIndexTest {

    private fun dexBytes(): ByteArray =
        javaClass.classLoader!!.getResourceAsStream("fixtures/sample.dex")!!.readBytes()

    private fun fixture(): DexClassIndex = DexClassIndex.parse("classes.dex", dexBytes())

    @Test
    fun theIndexFindsEveryClassInTheDex() {
        val index = fixture()

        assertNotNull(index.find("Lcom/example/SampleActivity;"))
        assertNotNull(index.find("Lcom/example/NoOnCreateActivity;"))
        assertNotNull(index.find("Lcom/example/Plain;"))
        assertNull(index.find("Lcom/example/DoesNotExist;"))
    }

    @Test
    fun onCreateIsDetectedOnlyWhereItIsDeclared() {
        val index = fixture()

        assertTrue(index.find("Lcom/example/SampleActivity;")!!.declaresOnCreate)
        assertFalse(index.find("Lcom/example/NoOnCreateActivity;")!!.declaresOnCreate)
        assertFalse(index.find("Lcom/example/Plain;")!!.declaresOnCreate)
    }

    @Test
    fun theSuperclassChainIsReadable() {
        val index = fixture()

        assertEquals(
            "Landroid/app/Activity;",
            index.find("Lcom/example/SampleActivity;")!!.superDescriptor
        )
        assertEquals(
            listOf("Landroid/app/Activity;"),
            index.superChain("Lcom/example/SampleActivity;")
        )
    }

    @Test
    fun garbageIsRejectedInsteadOfCrashing() {
        assertTrue(DexClassIndex.parse("bad.dex", ByteArray(0)).all().isEmpty())
        assertTrue(DexClassIndex.parse("bad.dex", ByteArray(200)).all().isEmpty())
        assertTrue(DexClassIndex.parse("bad.dex", "not a dex at all".toByteArray()).all().isEmpty())
    }

    @Test
    fun thePlannerReportsHowEachActivityWillBeHooked() {
        val plan = InjectionPlanner.plan(
            listOf("com.example.SampleActivity", "com.example.NoOnCreateActivity", "com.example.Ghost"),
            listOf(fixture())
        )

        assertEquals(3, plan.size)
        val sample = plan.first { it.className == "com.example.SampleActivity" }
        assertEquals(InjectionPlanEntry.Status.HOOKS_ON_CREATE, sample.status)
        assertEquals("classes.dex", sample.dexName)

        val inherited = plan.first { it.className == "com.example.NoOnCreateActivity" }
        assertEquals(InjectionPlanEntry.Status.HOOKS_INHERITED_CREATE, inherited.status)

        val ghost = plan.first { it.className == "com.example.Ghost" }
        assertEquals(InjectionPlanEntry.Status.MISSING, ghost.status)
        assertTrue(ghost.isFailure)
        assertEquals(listOf("com.example.Ghost"), InjectionPlanner.missingTargets(plan))
    }

    @Test
    fun thePlannerSearchesEveryDexNotJustTheFirst() {
        val empty = DexClassIndex.parse("classes.dex", ByteArray(0))
        val second = DexClassIndex.parse("classes2.dex", dexBytes())

        val plan = InjectionPlanner.plan(listOf("com.example.Plain"), listOf(empty, second))

        assertEquals(InjectionPlanEntry.Status.HOOKS_INHERITED_CREATE, plan.single().status)
        assertEquals("classes2.dex", plan.single().dexName)
    }

    @Test
    fun aDescriptorIsBuiltFromTheManifestClassName() {
        assertEquals("Lcom/example/MainActivity;", InjectionPlanner.descriptorOf("com.example.MainActivity"))
        assertEquals("Lcom/example/MainActivity;", InjectionPlanner.descriptorOf("Lcom/example/MainActivity;"))
    }
}
