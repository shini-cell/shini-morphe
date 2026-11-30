package app.shinicell.morphepatches.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_CITYMAPPER = Compatibility(
        name = "Citymapper",
        packageName = "com.citymapper.app.release",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00C89B,
        targets = listOf(AppTarget(version = null)),
    )

    val COMPATIBILITY_NAGRAM_XF = Compatibility(
        name = "Nagram XF",
        packageName = "fork.risin42.nagramx",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF5C4D,
        targets = listOf(AppTarget(version = null)),
    )
}
