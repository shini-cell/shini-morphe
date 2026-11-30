package app.shinicell.morphepatches.patches.citymapper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.shinicell.morphepatches.patches.shared.Constants.COMPATIBILITY_CITYMAPPER
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object FamiliarFlagInitFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("L"),
    strings = listOf("familiar"),
)

internal object UseLiveUpdateNotificationFingerprint : Fingerprint(
    strings = listOf("useLiveUpdateNotification"),
)

internal class FamiliarLiveUpdateEnabledFingerprint(
    familiarFlagClass: String,
) : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            definingClass = familiarFlagClass,
            type = "[Lkotlin/reflect/KProperty;",
            opcode = Opcode.SGET_OBJECT,
        ),
        methodCall(
            definingClass = "Ljava/lang/Boolean;",
            name = "booleanValue",
            returnType = "Z",
        ),
    ),
)

@Suppress("unused")
val citymapperLiveUpdatesPatch = bytecodePatch(
    name = "Enable Live Updates",
    description = "Forces Citymapper's familiar GO trip notification to use its built-in Android 16 Live Updates pipeline.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CITYMAPPER)

    execute {
        val flagMatches = FamiliarFlagInitFingerprint.matchAllOrNull()
            ?.filter { UseLiveUpdateNotificationFingerprint.matchOrNull(it.classDef) != null }
            .orEmpty()
        require(flagMatches.size == 1) {
            "FamiliarFlagInitFingerprint + UseLiveUpdateNotificationFingerprint matched ${flagMatches.size} classes: " +
                flagMatches.joinToString { "${it.classDef.type}->${it.method.name}" }
        }
        val familiarFlagClass = flagMatches.single().classDef.type

        val gateMatches = FamiliarLiveUpdateEnabledFingerprint(familiarFlagClass)
            .matchAllOrNull()
            .orEmpty()
        require(gateMatches.size == 1) {
            "FamiliarLiveUpdateEnabledFingerprint matched ${gateMatches.size} methods for $familiarFlagClass: " +
                gateMatches.joinToString { "${it.classDef.type}->${it.method.name}" }
        }

        gateMatches.single().method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )
    }
}
