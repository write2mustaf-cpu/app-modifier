package com.webtoapp.core.appmodifier.inject

data class InjectionPlanEntry(
    val className: String,
    val dexName: String?,
    val declaresOnCreate: Boolean,
    val superDescriptor: String?,
    val status: Status
) {
    enum class Status {
        HOOKS_ON_CREATE,
        HOOKS_INHERITED_CREATE,
        MISSING,
        ABSTRACT
    }

    val isFailure: Boolean
        get() = status == Status.MISSING || status == Status.ABSTRACT
}

object InjectionPlanner {

    fun descriptorOf(className: String): String {
        val normalized = className.trim().removePrefix("L").removeSuffix(";")
        return "L" + normalized.replace('.', '/') + ";"
    }

    fun plan(targets: Collection<String>, indexes: List<DexClassIndex>): List<InjectionPlanEntry> =
        targets.distinct().sorted().map { className -> entryFor(className, indexes) }

    private fun entryFor(className: String, indexes: List<DexClassIndex>): InjectionPlanEntry {
        val descriptor = descriptorOf(className)
        val index = indexes.firstOrNull { it.find(descriptor) != null }
        val info = index?.find(descriptor)
            ?: return InjectionPlanEntry(className, null, false, null, InjectionPlanEntry.Status.MISSING)

        if (info.isAbstract) {
            return InjectionPlanEntry(
                className,
                index.dexName,
                info.declaresOnCreate,
                info.superDescriptor,
                InjectionPlanEntry.Status.ABSTRACT
            )
        }

        val status = if (info.declaresOnCreate) {
            InjectionPlanEntry.Status.HOOKS_ON_CREATE
        } else {
            InjectionPlanEntry.Status.HOOKS_INHERITED_CREATE
        }
        return InjectionPlanEntry(
            className,
            index.dexName,
            info.declaresOnCreate,
            info.superDescriptor,
            status
        )
    }

    fun missingTargets(entries: List<InjectionPlanEntry>): List<String> =
        entries.filter { it.status == InjectionPlanEntry.Status.MISSING }.map { it.className }
}
