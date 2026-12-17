package com.example.data.repository

import com.example.data.model.Tutorial
import com.example.data.model.TutorialStep

object TutorialCatalog {
    val all: List<Tutorial> = listOf(
        Tutorial(
            id = "tut_first_vinyl_decal",
            title = "Explore Air 2 First Vinyl Decal",
            subtitle = "Master the Smart Set Dial, StandardGrip mat loading, 2× Fast Mode, and bubble-free transfer tape.",
            category = "Vinyl Basics",
            difficulty = "Beginner",
            durationMinutes = 8,
            toolsNeeded = listOf(
                "Cricut Explore Air 2",
                "StandardGrip (Green) 12\" × 12\" Mat",
                "Premium Vinyl Sheet",
                "Fine-Point Blade in Clamp B",
                "Weeding Hook & Clear Transfer Tape"
            ),
            practiceDesignId = "lib_monstera_leaf",
            steps = listOf(
                TutorialStep(
                    stepNumber = 1,
                    title = "Load Your StandardGrip Mat",
                    instruction = "Peel off the clear protective liner and lay your vinyl shiny-side UP in the top-left corner (0,0). Burnish firmly with a scraper so it lies flat.",
                    proTip = "Save the clear mat cover! Replacing it after every project keeps dust off the adhesive."
                ),
                TutorialStep(
                    stepNumber = 2,
                    title = "Stay Inside the 11.5\" Safe Cut Box",
                    instruction = "In Studio, keep your Monstera Leaf inside the dashed 0.25\" roller margin. The Explore Air 2 max cut width on a 12\" mat is 11.5\" × 11.5\".",
                    proTip = "Keep Mirror OFF for adhesive vinyl—you cut adhesive vinyl right-side up."
                ),
                TutorialStep(
                    stepNumber = 3,
                    title = "Turn Smart Set Dial to Vinyl & Cut",
                    instruction = "Pair your Explore Air 2 via Bluetooth (PIN 0000 if prompted in Android Settings). Turn the physical Smart Set Dial on the machine to 'Vinyl', optionally toggle 2× Fast Mode in Make It, press Load Mat, and send the cut!",
                    proTip = "A proper kiss-cut slices cleanly through the vinyl film without cutting through the paper backing liner."
                ),
                TutorialStep(
                    stepNumber = 4,
                    title = "Weed & Apply Transfer Tape",
                    instruction = "Lift an outer corner with your weeding hook and peel excess vinyl away at a 45° angle. Apply transfer tape, burnish front and back, then peel the backing paper flat at 180°."
                )
            )
        ),
        Tutorial(
            id = "tut_htv_tshirt",
            title = "Explore Air 2 Iron-On (HTV) Apparel Guide",
            subtitle = "Use the Iron-On dial setting, Mirror mode, and shiny-side-down mat loading for crisp shirts and totes.",
            category = "Iron-On HTV",
            difficulty = "Beginner",
            durationMinutes = 12,
            toolsNeeded = listOf(
                "Cricut Explore Air 2",
                "StandardGrip 12\" × 12\" Mat",
                "Everyday Iron-On (HTV) Sheet",
                "Fine-Point Blade in Clamp B",
                "Heat Press or EasyPress"
            ),
            practiceDesignId = "lib_wildflower_bloom",
            steps = listOf(
                TutorialStep(
                    stepNumber = 1,
                    title = "Load HTV Shiny-Side DOWN",
                    instruction = "Place your Iron-On vinyl on the mat with the glossy clear carrier sheet facing DOWN against the sticky mat, and the dull matte adhesive side facing UP toward Clamp B.",
                    proTip = "The blade cuts through the dull adhesive back so the glossy carrier stays intact as built-in transfer tape."
                ),
                TutorialStep(
                    stepNumber = 2,
                    title = "Turn Smart Set Dial to Iron-On & Mirror",
                    instruction = "Rotate the Smart Set Dial on your Explore Air 2 to 'Iron-On'. In Make It, select 'Everyday Iron-On (HTV)' and verify Mirror Mat is switched ON."
                ),
                TutorialStep(
                    stepNumber = 3,
                    title = "Weed, Pre-Press & Apply Heat",
                    instruction = "Weed excess HTV around the wildflower. Pre-press the cotton garment for 5 seconds, center the carrier, and press at 315°F (155°C) for 30 seconds with firm pressure.",
                    proTip = "For Glitter HTV, turn the Smart Set Dial to 'Custom' and choose the Glitter preset in-app (215g pressure)."
                )
            )
        ),
        Tutorial(
            id = "tut_import_trace_svg",
            title = "Import Custom SVGs & Trace Photos",
            subtitle = "Bring external SVG artwork or trace high-contrast logos on your phone for Explore Air 2 cutting.",
            category = "Design & Import",
            difficulty = "Intermediate",
            durationMinutes = 6,
            toolsNeeded = listOf(
                "Any .SVG file on your device",
                "Or a high-contrast PNG/JPG silhouette"
            ),
            practiceDesignId = "lib_arched_badge",
            steps = listOf(
                TutorialStep(
                    stepNumber = 1,
                    title = "Import Clean Vector SVGs",
                    instruction = "Open the Import tab and tap 'Import .SVG File'. CutCraft Studio parses `<path>`, `<rect>`, `<circle>`, `<polygon>`, and `<g>` transforms directly into cuttable layers."
                ),
                TutorialStep(
                    stepNumber = 2,
                    title = "Trace Raster Images On-Device",
                    instruction = "Tap 'Trace Photo to Cut Path', pick an image, and adjust the Luminance Threshold slider until the contour outline looks crisp with clean edges.",
                    proTip = "Toggle 'Invert Silhouette' if your artwork is light-on-dark."
                ),
                TutorialStep(
                    stepNumber = 3,
                    title = "Assign Clamp A vs Clamp B Operations",
                    instruction = "In Studio's Operation tab, assign outer contours to Basic Cut (Clamp B Blade) and accent lines to Draw (Clamp A Pen) or Score (Clamp A Scoring Stylus)."
                )
            )
        ),
        Tutorial(
            id = "tut_cardstock_scoring",
            title = "Clamp A Scoring Stylus & 3D Cardstock",
            subtitle = "Pair Clamp A Scoring Stylus + Clamp B Blade on Explore Air 2 for crisp gift tags and favor boxes.",
            category = "Paper & 3D",
            difficulty = "Intermediate",
            durationMinutes = 9,
            toolsNeeded = listOf(
                "Cricut Explore Air 2",
                "LightGrip (Blue) 12\" × 12\" Mat",
                "Scoring Stylus in Clamp A",
                "Fine-Point Blade in Clamp B",
                "80 lb Cardstock or Kraft Board"
            ),
            practiceDesignId = "lib_pillow_box",
            steps = listOf(
                TutorialStep(
                    stepNumber = 1,
                    title = "Insert Scoring Stylus in Clamp A",
                    instruction = "Open Clamp A on your Explore Air 2 carriage, drop the Scoring Stylus in until the arrow reaches the top of the housing (or clicks gently), and snap Clamp A shut. Keep your Fine-Point Blade in Clamp B.",
                    proTip = "Explore Air 2 runs Clamp A (score/draw) first, then automatically cuts with Clamp B without unloading the mat!"
                ),
                TutorialStep(
                    stepNumber = 2,
                    title = "Use LightGrip Mat & Cardstock Dial",
                    instruction = "Use a LightGrip (Blue) mat so paper doesn't curl or tear. Set the Smart Set Dial to 'Cardstock' (or 'Custom' for Kraft Board with Deep-Point Blade).",
                    proTip = "To release cardstock flat, flip the mat upside down and peel the MAT away from the paper."
                ),
                TutorialStep(
                    stepNumber = 3,
                    title = "Verify Score vs Cut Layers",
                    instruction = "Open the Pillow Favor Box in Studio and confirm the fold arcs are set to Score (Clamp A) before tapping Make It."
                )
            )
        ),
        Tutorial(
            id = "tut_deep_point_materials",
            title = "Deep-Point Blade: Kraft Board & Faux Leather",
            subtitle = "Cut thicker craft materials (up to 1.5 mm) safely on your Explore Air 2 using Clamp B.",
            category = "Pro Techniques",
            difficulty = "Intermediate",
            durationMinutes = 10,
            toolsNeeded = listOf(
                "Cricut Explore Air 2",
                "StrongGrip (Purple) Mat + Painter's Tape",
                "Deep-Point Blade (Black Housing) in Clamp B",
                "Kraft Board or Paper-Thin Faux Leather"
            ),
            practiceDesignId = "lib_scallop_gift_tag",
            steps = listOf(
                TutorialStep(
                    stepNumber = 1,
                    title = "Switch Smart Set Dial to Custom",
                    instruction = "Rotate your Explore Air 2 Smart Set Dial all the way to 'Custom'. This unlocks app-controlled multi-pass pressure up to 330g."
                ),
                TutorialStep(
                    stepNumber = 2,
                    title = "Install Black Deep-Point Blade",
                    instruction = "Swap your silver Fine-Point housing in Clamp B for the black Deep-Point housing (steeper 60° blade angle). Move all four white star wheels on the roller bar to the far right so they don't leave track marks on faux leather."
                ),
                TutorialStep(
                    stepNumber = 3,
                    title = "Tape Edges & Run 2× Pass",
                    instruction = "Secure material corners onto a StrongGrip mat with painter's tape. Select Kraft Board or Faux Leather in Make It (Fast Mode stays OFF automatically for clean 2× passes)."
                )
            )
        ),
        Tutorial(
            id = "tut_blade_mat_care",
            title = "Explore Air 2 Blade, Bluetooth & Mat Care",
            subtitle = "Fix skipped corners, refresh mat stickiness, and troubleshoot Bluetooth pairing in 5 minutes.",
            category = "Maintenance",
            difficulty = "Beginner",
            durationMinutes = 5,
            toolsNeeded = listOf(
                "Foil Ball (for Fine-Point blade)",
                "Mild Dish Soap & Lukewarm Water",
                "Explore Air 2 Bluetooth PIN: 0000"
            ),
            practiceDesignId = "lib_sunburst_medallion",
            steps = listOf(
                TutorialStep(
                    stepNumber = 1,
                    title = "Clean Blade Tip with Foil Ball",
                    instruction = "Remove the Fine-Point housing from Clamp B, gently push the top plunger to expose the carbide tip, and stab into a rolled aluminum foil ball 15–20 times to knock off vinyl adhesive."
                ),
                TutorialStep(
                    stepNumber = 2,
                    title = "Troubleshoot Bluetooth Pairing",
                    instruction = "If your Explore Air 2 doesn't appear, check that no laptop is actively connected to it. Pair 'Explore Air 2-XXXX' in Android Bluetooth Settings using PIN 0000, then hit Refresh in the Machine tab."
                ),
                TutorialStep(
                    stepNumber = 3,
                    title = "Wash & Air-Dry Your Mat",
                    instruction = "Wash dirty mats under lukewarm water with mild dish soap using your palm, rinse clean, and air-dry completely to restore original grip."
                )
            )
        )
    )
}
