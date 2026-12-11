package com.webtoapp.core.appmodifier

import com.webtoapp.core.activation.ActivationCode
import com.webtoapp.core.activation.offersRemainingDays
import com.webtoapp.core.activation.offersUsageLimit

enum class PreflightSeverity { ERROR, WARNING }

data class PreflightIssue(
    val code: PreflightCode,
    val severity: PreflightSeverity,
    val count: Int = 0
)

enum class PreflightCode {
    NAME_MISSING,
    PACKAGE_INVALID,
    PACKAGE_IN_USE,
    ACTIVATION_NO_CODES,
    ACTIVATION_DUPLICATE_CODES,
    ACTIVATION_EXPIRED_CODES,
    ACTIVATION_INVALID_WINDOW,
    ACTIVATION_TIME_LIMIT_MISSING,
    ACTIVATION_USAGE_LIMIT_MISSING,
    ACTIVATION_USAGE_LIMIT_WITH_EVERY_TIME,
    SPLASH_NO_MEDIA,
    ANNOUNCEMENT_NO_TITLE,
    ANNOUNCEMENT_NEVER_SHOWN
}

object ModifyPreflight {

    fun check(
        appName: String,
        packageName: String,
        packageInstalled: Boolean,
        activationEnabled: Boolean,
        activationRequireEveryTime: Boolean = false,
        codes: List<ActivationCode>,
        remoteEnabled: Boolean,
        splashEnabled: Boolean,
        splashMediaPath: String?,
        announcementEnabled: Boolean,
        announcementTitle: String,
        announcementShowOnLaunch: Boolean,
        announcementShowOnNoNetwork: Boolean,
        now: Long = System.currentTimeMillis()
    ): List<PreflightIssue> {
        val issues = mutableListOf<PreflightIssue>()

        if (appName.isBlank()) {
            issues += PreflightIssue(PreflightCode.NAME_MISSING, PreflightSeverity.ERROR)
        }

        if (packageName.isNotBlank() && !ClonePackageNames.isValid(packageName)) {
            issues += PreflightIssue(PreflightCode.PACKAGE_INVALID, PreflightSeverity.ERROR)
        }

        if (packageInstalled) {
            issues += PreflightIssue(PreflightCode.PACKAGE_IN_USE, PreflightSeverity.ERROR)
        }

        if (activationEnabled) {
            if (codes.isEmpty() && !remoteEnabled) {
                issues += PreflightIssue(PreflightCode.ACTIVATION_NO_CODES, PreflightSeverity.ERROR)
            }

            val normalized = codes.map { normalize(it.code) }.filter { it.isNotEmpty() }
            val duplicates = normalized.size - normalized.toSet().size
            if (duplicates > 0) {
                issues += PreflightIssue(
                    PreflightCode.ACTIVATION_DUPLICATE_CODES,
                    PreflightSeverity.ERROR,
                    duplicates
                )
            }

            val expired = codes.count { it.expiresAt != null && it.expiresAt in 1..now }
            if (expired > 0) {
                issues += PreflightIssue(
                    PreflightCode.ACTIVATION_EXPIRED_CODES,
                    PreflightSeverity.WARNING,
                    expired
                )
            }

            val invalidWindow = codes.count {
                val end = it.expiresAt ?: 0L
                it.startsAt > 0 && end > 0 && end <= it.startsAt
            }
            if (invalidWindow > 0) {
                issues += PreflightIssue(
                    PreflightCode.ACTIVATION_INVALID_WINDOW,
                    PreflightSeverity.ERROR,
                    invalidWindow
                )
            }

            val noTimeLimit = codes.count {
                it.type.offersRemainingDays() && (it.timeLimitMs == null || it.timeLimitMs <= 0L)
            }
            if (noTimeLimit > 0) {
                issues += PreflightIssue(
                    PreflightCode.ACTIVATION_TIME_LIMIT_MISSING,
                    PreflightSeverity.ERROR,
                    noTimeLimit
                )
            }

            val noUsageLimit = codes.count {
                it.type.offersUsageLimit() && (it.usageLimit == null || it.usageLimit <= 0)
            }
            if (noUsageLimit > 0) {
                issues += PreflightIssue(
                    PreflightCode.ACTIVATION_USAGE_LIMIT_MISSING,
                    PreflightSeverity.ERROR,
                    noUsageLimit
                )
            }

            val limitedByUses = codes.count { (it.usageLimit ?: 0) > 0 }
            if (activationRequireEveryTime && limitedByUses > 0) {
                issues += PreflightIssue(
                    PreflightCode.ACTIVATION_USAGE_LIMIT_WITH_EVERY_TIME,
                    PreflightSeverity.WARNING,
                    limitedByUses
                )
            }
        }

        if (splashEnabled && splashMediaPath.isNullOrBlank()) {
            issues += PreflightIssue(PreflightCode.SPLASH_NO_MEDIA, PreflightSeverity.ERROR)
        }

        if (announcementEnabled) {
            if (announcementTitle.isBlank()) {
                issues += PreflightIssue(PreflightCode.ANNOUNCEMENT_NO_TITLE, PreflightSeverity.WARNING)
            }
            if (!announcementShowOnLaunch && !announcementShowOnNoNetwork) {
                issues += PreflightIssue(PreflightCode.ANNOUNCEMENT_NEVER_SHOWN, PreflightSeverity.WARNING)
            }
        }

        return issues
    }

    fun hasErrors(issues: List<PreflightIssue>): Boolean =
        issues.any { it.severity == PreflightSeverity.ERROR }

    private fun normalize(code: String): String =
        code.filterNot { it == '-' || it == ' ' }.lowercase()
}
