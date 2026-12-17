package com.example.data.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path

enum class CutOperation(val label: String, val shortLabel: String, val clampHint: String) {
    CUT("Basic Cut", "Cut", "Clamp B • Blade"),
    SCORE("Score Line", "Score", "Clamp A • Scoring Stylus"),
    DRAW("Pen / Draw", "Draw", "Clamp A • Pen")
}

enum class BladeType(val displayName: String, val housingColor: String, val clampSlot: String) {
    FINE_POINT("Fine-Point Blade", "Silver", "Clamp B"),
    DEEP_POINT("Deep-Point Blade", "Black", "Clamp B"),
    BONDED_FABRIC("Bonded-Fabric Blade", "Pink", "Clamp B"),
    SCORING_STYLUS("Scoring Stylus", "Silver/Teal", "Clamp A")
}

enum class SmartSetDialPosition(val label: String) {
    PAPER("Paper"),
    VINYL("Vinyl"),
    IRON_ON("Iron-On"),
    LIGHT_CARDSTOCK("Light Cardstock"),
    CARDSTOCK("Cardstock"),
    POSTER_BOARD("Poster Board"),
    CUSTOM("Custom (In-App)")
}

enum class MatSize(val label: String, val widthInches: Float, val heightInches: Float, val maxCutWidthIn: Float, val maxCutHeightIn: Float) {
    MAT_12X12("12\" × 12\" Standard", 12f, 12f, 11.5f, 11.5f),
    MAT_12X24("12\" × 24\" Long", 12f, 24f, 11.5f, 23.5f)
}

data class MaterialPreset(
    val id: String,
    val name: String,
    val category: String,
    val dialPosition: SmartSetDialPosition,
    val pressureGrams: Int,
    val speedLevel: Int, // 1..5
    val multiPass: Int,
    val bladeType: BladeType,
    val supportsFastMode: Boolean = false,
    val recommendMirror: Boolean = false,
    val swatchHex: Long
)

data class SvgPoint(val x: Float, val y: Float)

data class SvgLayer(
    val index: Int,
    val name: String,
    val composePath: Path,
    val polylines: List<List<SvgPoint>>,
    val fillColor: Color,
    val strokeColor: Color?,
    val strokeWidth: Float
)

data class ParsedSvg(
    val viewBoxMinX: Float,
    val viewBoxMinY: Float,
    val viewBoxWidth: Float,
    val viewBoxHeight: Float,
    val layers: List<SvgLayer>
)

data class StudioItem(
    val instanceId: String,
    val designId: String,
    val title: String,
    val svgContent: String,
    val parsedSvg: ParsedSvg,
    val xInches: Float,
    val yInches: Float,
    val widthInches: Float,
    val heightInches: Float,
    val rotationDegrees: Float = 0f,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false,
    val lockAspectRatio: Boolean = true,
    val operation: CutOperation = CutOperation.CUT,
    val hiddenLayerIndices: Set<Int> = emptySet(),
    val tintOverride: Color? = null
)

data class TutorialStep(
    val stepNumber: Int,
    val title: String,
    val instruction: String,
    val proTip: String? = null
)

data class Tutorial(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val difficulty: String,
    val durationMinutes: Int,
    val toolsNeeded: List<String>,
    val practiceDesignId: String,
    val steps: List<TutorialStep>
)

enum class BluetoothDeviceKind {
    CLASSIC,
    BLE,
    DUAL
}

data class DiscoveredMachine(
    val name: String,
    val address: String,
    val rssi: Int?,
    val isBonded: Boolean,
    val kind: BluetoothDeviceKind
)

sealed class ConnectionState {
    data object Disconnected : ConnectionState()
    data class Connecting(val deviceName: String, val address: String) : ConnectionState()
    data class Connected(val machine: DiscoveredMachine, val protocol: String) : ConnectionState()
    data class Error(val message: String) : ConnectionState()
}

sealed class CutJobState {
    data object Idle : CutJobState()
    data class Preparing(val totalSegments: Int) : CutJobState()
    data class Running(
        val progress: Float,
        val completedSegments: Int,
        val totalSegments: Int,
        val isVirtualPreview: Boolean,
        val machineName: String
    ) : CutJobState()
    data class Paused(val progress: Float, val isVirtualPreview: Boolean) : CutJobState()
    data class Completed(
        val totalSegments: Int,
        val totalLengthInches: Float,
        val isVirtualPreview: Boolean,
        val machineName: String
    ) : CutJobState()
    data class Failed(val reason: String) : CutJobState()
}
