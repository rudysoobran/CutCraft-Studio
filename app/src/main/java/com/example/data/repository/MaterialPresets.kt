package com.example.data.repository

import com.example.data.model.BladeType
import com.example.data.model.MaterialPreset
import com.example.data.model.SmartSetDialPosition

object MaterialPresets {
    val all: List<MaterialPreset> = listOf(
        MaterialPreset(
            id = "mat_premium_vinyl",
            name = "Premium Vinyl (Permanent / Removable)",
            category = "Vinyl",
            dialPosition = SmartSetDialPosition.VINYL,
            pressureGrams = 135,
            speedLevel = 4,
            multiPass = 1,
            bladeType = BladeType.FINE_POINT,
            supportsFastMode = true,
            recommendMirror = false,
            swatchHex = 0xFF0D7C66
        ),
        MaterialPreset(
            id = "mat_everyday_htv",
            name = "Everyday Iron-On (HTV)",
            category = "Iron-On",
            dialPosition = SmartSetDialPosition.IRON_ON,
            pressureGrams = 155,
            speedLevel = 3,
            multiPass = 1,
            bladeType = BladeType.FINE_POINT,
            supportsFastMode = true,
            recommendMirror = true,
            swatchHex = 0xFFD95D39
        ),
        MaterialPreset(
            id = "mat_light_cardstock",
            name = "Light Cardstock (65 lb / 176 gsm)",
            category = "Paper",
            dialPosition = SmartSetDialPosition.LIGHT_CARDSTOCK,
            pressureGrams = 205,
            speedLevel = 3,
            multiPass = 1,
            bladeType = BladeType.FINE_POINT,
            supportsFastMode = true,
            recommendMirror = false,
            swatchHex = 0xFFEDE0D4
        ),
        MaterialPreset(
            id = "mat_cardstock_80",
            name = "Medium Cardstock (80 lb / 216 gsm)",
            category = "Paper",
            dialPosition = SmartSetDialPosition.CARDSTOCK,
            pressureGrams = 240,
            speedLevel = 3,
            multiPass = 1,
            bladeType = BladeType.FINE_POINT,
            supportsFastMode = true,
            recommendMirror = false,
            swatchHex = 0xFFE6CCB2
        ),
        MaterialPreset(
            id = "mat_glitter_vinyl",
            name = "Glitter Vinyl / Glitter Iron-On",
            category = "Custom",
            dialPosition = SmartSetDialPosition.CUSTOM,
            pressureGrams = 215,
            speedLevel = 3,
            multiPass = 1,
            bladeType = BladeType.FINE_POINT,
            supportsFastMode = false,
            recommendMirror = true,
            swatchHex = 0xFFC2842D
        ),
        MaterialPreset(
            id = "mat_window_cling",
            name = "Window Cling / Washi Sheet",
            category = "Custom",
            dialPosition = SmartSetDialPosition.CUSTOM,
            pressureGrams = 105,
            speedLevel = 4,
            multiPass = 1,
            bladeType = BladeType.FINE_POINT,
            supportsFastMode = false,
            recommendMirror = false,
            swatchHex = 0xFF4EA8DE
        ),
        MaterialPreset(
            id = "mat_poster_board",
            name = "Poster Board / Heavy Cardstock",
            category = "Heavy",
            dialPosition = SmartSetDialPosition.POSTER_BOARD,
            pressureGrams = 290,
            speedLevel = 2,
            multiPass = 2,
            bladeType = BladeType.FINE_POINT,
            supportsFastMode = false,
            recommendMirror = false,
            swatchHex = 0xFFDDB892
        ),
        MaterialPreset(
            id = "mat_kraft_board",
            name = "Kraft Board / Craft Foam (1.5mm max)",
            category = "Heavy",
            dialPosition = SmartSetDialPosition.CUSTOM,
            pressureGrams = 315,
            speedLevel = 2,
            multiPass = 2,
            bladeType = BladeType.DEEP_POINT,
            supportsFastMode = false,
            recommendMirror = false,
            swatchHex = 0xFFA47148
        ),
        MaterialPreset(
            id = "mat_bonded_fabric",
            name = "Bonded Cotton Fabric (w/ Stabilizer)",
            category = "Fabric",
            dialPosition = SmartSetDialPosition.CUSTOM,
            pressureGrams = 260,
            speedLevel = 2,
            multiPass = 1,
            bladeType = BladeType.BONDED_FABRIC,
            supportsFastMode = false,
            recommendMirror = false,
            swatchHex = 0xFFD96B98
        ),
        MaterialPreset(
            id = "mat_faux_leather",
            name = "Faux Leather (Paper-Thin)",
            category = "Heavy",
            dialPosition = SmartSetDialPosition.CUSTOM,
            pressureGrams = 330,
            speedLevel = 2,
            multiPass = 2,
            bladeType = BladeType.DEEP_POINT,
            supportsFastMode = false,
            recommendMirror = false,
            swatchHex = 0xFF6B4226
        )
    )

    fun findByName(name: String): MaterialPreset {
        return all.firstOrNull {
            it.name.contains(name, ignoreCase = true)
        } ?: all.first()
    }
}
