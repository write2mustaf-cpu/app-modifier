package com.webtoapp.ui.screens

import android.net.Uri
import androidx.compose.runtime.Stable
import com.webtoapp.core.activation.ActivationCode
import com.webtoapp.core.appmodifier.AppModifyConfig
import com.webtoapp.core.appmodifier.InstalledAppInfo
import com.webtoapp.core.appmodifier.ModifierPreset
import com.webtoapp.data.model.ActivationDialogConfig
import com.webtoapp.data.model.Announcement
import com.webtoapp.data.model.SplashConfig

@Stable
data class AppModifierEditState(
    val newAppName: String = "",
    val newPackageName: String = "",
    val newIconPath: String? = null,

    val splashEnabled: Boolean = false,
    val splashConfig: SplashConfig = SplashConfig(),

    val splashMediaUri: Uri? = null,

    val activationEnabled: Boolean = false,
    val activationCodes: List<ActivationCode> = emptyList(),
    val activationRequireEveryTime: Boolean = false,
    val activationTrialDays: Int = 0,
    val activationValidDays: Int = 0,
    val activationDialogConfig: ActivationDialogConfig = ActivationDialogConfig(),
    val activationRemoteConfig: com.webtoapp.data.model.RemoteActivationConfig = com.webtoapp.data.model.RemoteActivationConfig(),

    val announcementEnabled: Boolean = false,
    val announcement: Announcement = Announcement(),

    val floatingButtonEnabled: Boolean = false,
    val floatingButtonSizeDp: Int = 52,
    val floatingButtonOpacity: Int = 90,

    val targetActivities: List<String> = emptyList(),
    val injectAllActivities: Boolean = false,
    val buttonDesign: com.webtoapp.core.appmodifier.ButtonDesign = com.webtoapp.core.appmodifier.ButtonDesign(),
    val modder: com.webtoapp.core.appmodifier.ModderSpec = com.webtoapp.core.appmodifier.ModderSpec()
) {
    fun toConfig(originalApp: InstalledAppInfo): AppModifyConfig {
        return AppModifyConfig(
            originalApp = originalApp,
            newAppName = newAppName,
            newPackageName = newPackageName.trim().takeIf { it.isNotBlank() },
            newIconPath = newIconPath,
            splashEnabled = splashEnabled && !splashConfig.mediaPath.isNullOrBlank(),
            splashConfig = splashConfig,
            activationEnabled = activationEnabled,
            activationCodes = activationCodes,
            activationRequireEveryTime = activationRequireEveryTime,
            activationTrialDays = activationTrialDays,
            activationValidDays = activationValidDays,
            activationDialogConfig = activationDialogConfig,
            activationRemoteConfig = activationRemoteConfig,
            announcementEnabled = announcementEnabled,
            announcement = announcement,
            floatingButtonEnabled = floatingButtonEnabled,
            floatingButtonSizeDp = floatingButtonSizeDp,
            floatingButtonOpacity = floatingButtonOpacity,
            targetActivities = targetActivities,
            injectAllActivities = injectAllActivities,
            buttonDesign = buttonDesign,
            modder = modder.normalized()
        )
    }

    fun applyPreset(preset: ModifierPreset): AppModifierEditState {
        val keepMedia = splashConfig.type == preset.splash.type
        return copy(
            splashEnabled = preset.splashEnabled,
            splashConfig = preset.splash.copy(
                mediaPath = if (keepMedia) splashConfig.mediaPath else null,
                logoPath = splashConfig.logoPath
            ),
            splashMediaUri = if (keepMedia) splashMediaUri else null,
            activationEnabled = preset.activationEnabled,
            activationRequireEveryTime = preset.activationRequireEveryTime,
            activationTrialDays = preset.activationTrialDays,
            activationValidDays = preset.activationValidDays,
            activationCodes = preset.activationCodes,
            activationDialogConfig = preset.activationDialog,
            activationRemoteConfig = preset.activationRemote,
            announcementEnabled = preset.announcementEnabled,
            announcement = preset.announcement.copy(
                customIconPath = announcement.customIconPath,
                window = preset.announcement.window.copy(iconPath = announcement.window.iconPath),
                secondWindow = preset.announcement.secondWindow?.copy(
                    iconPath = announcement.secondWindow?.iconPath
                )
            ),
            floatingButtonEnabled = preset.floatingButtonEnabled,
            floatingButtonSizeDp = preset.floatingButtonSizeDp,
            floatingButtonOpacity = preset.floatingButtonOpacity,
            targetActivities = preset.targetActivities,
            injectAllActivities = preset.injectAllActivities,
            buttonDesign = preset.buttonDesign
        )
    }
}
