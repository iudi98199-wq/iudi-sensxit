package com.example.data.model

enum class NeonPalette(
    val id: String,
    val label: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val glowHex: Long
) {
    PURPLE("purple", "Roxo Neon", 0xFFA855F7, 0xFFE879F9, 0xFF7C3AED),
    CYAN("cyan", "Ciano Cyber", 0xFF22D3EE, 0xFF818CF8, 0xFF06B6D4),
    CRIMSON("crimson", "Carmesim Ultra", 0xFFF43F5E, 0xFFFB7185, 0xFFE11D48),
    EMERALD("emerald", "Esmeralda Plasma", 0xFF10B981, 0xFF34D399, 0xFF059669);

    companion object {
        fun fromId(id: String): NeonPalette = entries.find { it.id == id } ?: PURPLE
    }
}

data class AppPreferences(
    val autoOpenFreeFire: Boolean = false,
    val palette: NeonPalette = NeonPalette.PURPLE,
    val glowIntensity: Float = 0.75f,
    val animationsEnabled: Boolean = true,
    val compactUi: Boolean = false,
    val tutorialSeen: Boolean = false,
    val massinhaModeEnabled: Boolean = false
)

data class SensitivityProfile(
    val id: Long = 0,
    val name: String,
    val description: String,
    val source: String, // "AI Pro", "Personagem", "Arma", "Aleatória", "Personalizada", "Gerador"
    val deviceType: String = "Intermediário",
    val playStyle: String = "Equilibrado",
    val general: Int = 95,
    val redDot: Int = 90,
    val scope2x: Int = 82,
    val scope4x: Int = 74,
    val awmScope: Int = 55,
    val freeLook: Int = 68,
    val dpi: Int = 560,
    val fireButtonSize: Int = 52,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class CharacterPreset(
    val name: String,
    val role: String,
    val tip: String,
    val profile: SensitivityProfile
)

data class WeaponPreset(
    val name: String,
    val category: String,
    val dragStyle: String,
    val profile: SensitivityProfile
)

data class HudControlPoint(
    val label: String,
    val xFraction: Float,
    val yFraction: Float,
    val sizeDp: Float,
    val opacity: Float = 0.85f
)

data class HudPreset(
    val id: String,
    val title: String,
    val fingers: Int,
    val style: String,
    val description: String,
    val fireButtonSize: Int,
    val controls: List<HudControlPoint>
)

data class DeviceSnapshot(
    val manufacturer: String,
    val model: String,
    val androidVersion: String,
    val apiLevel: Int,
    val ramTotalMb: Long,
    val ramAvailableMb: Long,
    val storageTotalGb: Double,
    val storageFreeGb: Double,
    val batteryPercent: Int,
    val batteryCharging: Boolean,
    val batteryTempC: Float,
    val screenWidthPx: Int,
    val screenHeightPx: Int,
    val densityDpi: Int,
    val refreshRateHz: Float,
    val cpuCores: Int,
    val abis: String,
    val networkType: String
)

data class FreeFireStatus(
    val freeFireInstalled: Boolean,
    val freeFireMaxInstalled: Boolean,
    val installedPackage: String?
) {
    val isAnyInstalled: Boolean get() = freeFireInstalled || freeFireMaxInstalled
}

data class TutorialStep(
    val stepNumber: Int,
    val title: String,
    val summary: String,
    val actionHint: String
)

data class ToolEntry(
    val id: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val category: String,
    val route: String,
    val requiresInternet: Boolean = false
)
