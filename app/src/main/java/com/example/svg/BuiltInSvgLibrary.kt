package com.example.svg

import com.example.data.local.DesignEntity

object BuiltInSvgLibrary {

    val all: List<DesignEntity> = listOf(
        DesignEntity(
            id = "lib_monstera_leaf",
            title = "Monstera Botanical Leaf",
            category = "Botanical",
            description = "Clean split-leaf silhouette ideal for window decals, mugs, and layered paper shadow boxes.",
            tags = "leaf,plant,tropical,vinyl,decal,botanical",
            defaultWidthIn = 4.5f,
            defaultHeightIn = 5.2f,
            recommendedMaterial = "Premium Vinyl",
            isBuiltIn = true,
            svgContent = """
                <svg viewBox="0 0 100 115" xmlns="http://www.w3.org/2000/svg">
                  <path id="Leaf Silhouette" fill="#0D7C66" d="M50,8 C22,12 10,36 14,62 L35,58 L16,70 C20,86 35,96 48,98 L48,112 H52 L52,98 C65,96 80,86 84,70 L65,58 L86,62 C90,36 78,12 50,8 Z M50,24 L32,36 L48,38 L30,48 L48,50 L48,86 L52,86 L52,50 L70,48 L52,38 L68,36 Z"/>
                </svg>
            """.trimIndent()
        ),
        DesignEntity(
            id = "lib_eucalyptus_sprig",
            title = "Eucalyptus Wreath Sprig",
            category = "Botanical",
            description = "Delicate two-layer stem and rounded leaves for wedding signage, invitations, and glass jars.",
            tags = "eucalyptus,floral,wedding,stem,botanical",
            defaultWidthIn = 3.8f,
            defaultHeightIn = 6.0f,
            recommendedMaterial = "Cardstock 80lb",
            isBuiltIn = true,
            svgContent = """
                <svg viewBox="0 0 100 140" xmlns="http://www.w3.org/2000/svg">
                  <path id="Main Stem" fill="none" stroke="#191D1B" stroke-width="3" d="M50,132 Q46,85 52,18"/>
                  <ellipse id="Leaf 1" fill="#0D7C66" cx="35" cy="108" rx="12" ry="8" transform="rotate(-25 35 108)"/>
                  <ellipse id="Leaf 2" fill="#0D7C66" cx="65" cy="96" rx="12" ry="8" transform="rotate(25 65 96)"/>
                  <ellipse id="Leaf 3" fill="#2A9D8F" cx="34" cy="76" rx="11" ry="7.5" transform="rotate(-30 34 76)"/>
                  <ellipse id="Leaf 4" fill="#2A9D8F" cx="66" cy="64" rx="11" ry="7.5" transform="rotate(30 66 64)"/>
                  <ellipse id="Leaf 5" fill="#0D7C66" cx="37" cy="44" rx="10" ry="7" transform="rotate(-25 37 44)"/>
                  <ellipse id="Leaf 6" fill="#0D7C66" cx="64" cy="34" rx="9" ry="6.5" transform="rotate(25 64 34)"/>
                  <ellipse id="Top Bud" fill="#2A9D8F" cx="52" cy="14" rx="6" ry="9"/>
                </svg>
            """.trimIndent()
        ),
        DesignEntity(
            id = "lib_wildflower_bloom",
            title = "Pressed Wildflower Trio",
            category = "Botanical",
            description = "Layered petal blossom and center disk crafted for tote bag Iron-On HTV projects.",
            tags = "flower,bloom,htv,tote,botanical",
            defaultWidthIn = 4.2f,
            defaultHeightIn = 4.2f,
            recommendedMaterial = "Everyday Iron-On HTV",
            isBuiltIn = true,
            svgContent = """
                <svg viewBox="0 0 100 100" xmlns="http://www.w3.org/2000/svg">
                  <path id="Outer Petals" fill="#D95D39" d="M50,10 C60,10 64,26 56,36 C68,28 84,32 86,44 C88,54 74,60 62,56 C74,66 72,82 60,86 C50,90 44,74 48,62 C38,74 22,74 18,62 C14,52 28,46 38,48 C26,38 28,22 40,16 C44,14 47,10 50,10 Z"/>
                  <circle id="Flower Center" fill="#C2842D" cx="50" cy="50" r="11"/>
                  <circle id="Center Ring" fill="none" stroke="#FFFFFF" stroke-width="2" cx="50" cy="50" r="6"/>
                </svg>
            """.trimIndent()
        ),
        DesignEntity(
            id = "lib_hex_monogram",
            title = "Hexagon Laurel Monogram",
            category = "Monograms",
            description = "Geometric split-frame hexagon crest ready to customize with vinyl initials or foil accents.",
            tags = "monogram,crest,hexagon,wedding,frame",
            defaultWidthIn = 4.5f,
            defaultHeightIn = 4.5f,
            recommendedMaterial = "Adhesive Foil",
            isBuiltIn = true,
            svgContent = """
                <svg viewBox="0 0 100 100" xmlns="http://www.w3.org/2000/svg">
                  <polygon id="Outer Hexagon" fill="none" stroke="#0D7C66" stroke-width="3.5" points="50,6 88,28 88,72 50,94 12,72 12,28"/>
                  <polygon id="Inner Hexagon" fill="none" stroke="#C2842D" stroke-width="1.8" points="50,14 81,32 81,68 50,86 19,68 19,32"/>
                  <path id="Crest Accent Top" fill="#0D7C66" d="M34,26 L50,19 L66,26 L50,23 Z"/>
                  <path id="Crest Accent Bottom" fill="#0D7C66" d="M34,74 L50,81 L66,74 L50,77 Z"/>
                </svg>
            """.trimIndent()
        ),
        DesignEntity(
            id = "lib_arched_badge",
            title = "Maker Studio Badge",
            category = "Monograms",
            description = "Clean arched stamp badge with inner framing lines for tumblers, notebooks, and craft labels.",
            tags = "badge,stamp,label,arch,monogram",
            defaultWidthIn = 3.5f,
            defaultHeightIn = 4.4f,
            recommendedMaterial = "Premium Vinyl",
            isBuiltIn = true,
            svgContent = """
                <svg viewBox="0 0 100 120" xmlns="http://www.w3.org/2000/svg">
                  <path id="Outer Arch" fill="#0D7C66" d="M12,110 V48 A38,38 0 0 1 88,48 V110 Z"/>
                  <path id="Inner Arch Cutout" fill="#FAF8F5" d="M20,102 V48 A30,30 0 0 1 80,48 V102 Z"/>
                  <path id="Center Diamond" fill="#D95D39" d="M50,32 L64,54 L50,76 L36,54 Z"/>
                  <rect id="Divider Bar" fill="#0D7C66" x="28" y="84" width="44" height="5" rx="2"/>
                </svg>
            """.trimIndent()
        ),
        DesignEntity(
            id = "lib_coffee_cup_sticker",
            title = "Artisan Pour-Over Decal",
            category = "Stickers",
            description = "Layered coffee carafe and rising steam curls designed for kitchen canisters and laptop stickers.",
            tags = "coffee,kitchen,sticker,decal,vinyl",
            defaultWidthIn = 3.2f,
            defaultHeightIn = 4.0f,
            recommendedMaterial = "Premium Vinyl",
            isBuiltIn = true,
            svgContent = """
                <svg viewBox="0 0 100 120" xmlns="http://www.w3.org/2000/svg">
                  <path id="Steam Left" fill="none" stroke="#C2842D" stroke-width="3" d="M38,36 C32,26 44,20 38,10"/>
                  <path id="Steam Right" fill="none" stroke="#C2842D" stroke-width="3" d="M58,36 C52,26 64,20 58,10"/>
                  <path id="Mug Body" fill="#0D7C66" d="M24,44 H70 V78 C70,94 58,104 47,104 C36,104 24,94 24,78 Z"/>
                  <path id="Mug Handle" fill="none" stroke="#0D7C66" stroke-width="6" d="M70,52 H80 C86,52 88,58 88,64 C88,70 86,76 80,76 H70"/>
                  <path id="Heart Accent" fill="#FAF8F5" d="M47,82 C47,82 35,73 35,65 C35,60 39,57 43,57 C45.5,57 47,59 47,59 C47,59 48.5,57 51,57 C55,57 59,60 59,65 C59,73 47,82 47,82 Z"/>
                </svg>
            """.trimIndent()
        ),
        DesignEntity(
            id = "lib_cat_silhouette",
            title = "Curious Cat Silhouette",
            category = "Stickers",
            description = "Crisp single-cut cat silhouette with curled tail, easy to weed for car windows and hoodies.",
            tags = "cat,pet,animal,silhouette,htv,sticker",
            defaultWidthIn = 3.6f,
            defaultHeightIn = 4.2f,
            recommendedMaterial = "Everyday Iron-On HTV",
            isBuiltIn = true,
            svgContent = """
                <svg viewBox="0 0 100 110" xmlns="http://www.w3.org/2000/svg">
                  <path id="Cat Body" fill="#191D1B" d="M35,14 L42,26 C46,24 54,24 58,26 L65,14 L68,32 C72,38 72,46 66,52 C70,62 72,78 70,92 H80 C86,92 88,82 82,76 C78,72 82,66 86,70 C94,78 92,98 78,98 H30 C24,84 26,64 34,52 C28,46 28,38 32,32 Z"/>
                  <circle id="Collar Tag" fill="#D95D39" cx="50" cy="54" r="4"/>
                </svg>
            """.trimIndent()
        ),
        DesignEntity(
            id = "lib_celestial_moon",
            title = "Crescent & Stars Trio",
            category = "Stickers",
            description = "Celestial crescent moon surrounded by four-point sparkle stars for journals and phone cases.",
            tags = "moon,stars,celestial,foil,sticker",
            defaultWidthIn = 3.5f,
            defaultHeightIn = 3.5f,
            recommendedMaterial = "Glitter Vinyl",
            isBuiltIn = true,
            svgContent = """
                <svg viewBox="0 0 100 100" xmlns="http://www.w3.org/2000/svg">
                  <path id="Crescent Moon" fill="#C2842D" d="M58,14 C38,16 22,33 22,53 C22,74 39,90 60,90 C68,90 76,87 82,82 C66,84 50,72 48,54 C46,37 56,22 70,16 C66,14.5 62,14 58,14 Z"/>
                  <path id="Big Star" fill="#D95D39" d="M72,30 L75,40 L85,43 L75,46 L72,56 L69,46 L59,43 L69,40 Z"/>
                  <path id="Small Star" fill="#0D7C66" d="M84,18 L86,23 L91,25 L86,27 L84,32 L82,27 L77,25 L82,23 Z"/>
                </svg>
            """.trimIndent()
        ),
        DesignEntity(
            id = "lib_pantry_label",
            title = "Scalloped Pantry Frame",
            category = "Home Decor",
            description = "Classic kitchen pantry jar label frame ready for permanent matte vinyl or write-on chalkboard.",
            tags = "label,pantry,kitchen,jar,organization",
            defaultWidthIn = 3.8f,
            defaultHeightIn = 2.4f,
            recommendedMaterial = "Premium Vinyl",
            isBuiltIn = true,
            svgContent = """
                <svg viewBox="0 0 140 90" xmlns="http://www.w3.org/2000/svg">
                  <path id="Outer Frame" fill="#0D7C66" d="M22,10 H118 C118,18 124,24 132,24 V66 C124,66 118,72 118,80 H22 C22,72 16,66 8,66 V24 C16,24 22,18 22,10 Z"/>
                  <path id="Inner Border" fill="none" stroke="#FAF8F5" stroke-width="2" d="M26,17 H114 C115,23 120,28 126,29 V61 C120,62 115,67 114,73 H26 C25,67 20,62 14,61 V29 C20,28 25,23 26,17 Z"/>
                </svg>
            """.trimIndent()
        ),
        DesignEntity(
            id = "lib_mountain_sun",
            title = "Alpine Peak & Sunburst",
            category = "Home Decor",
            description = "Multi-color outdoor adventure emblem for water bottles, coolers, and wooden welcome signs.",
            tags = "mountain,outdoor,camping,tumbler,home",
            defaultWidthIn = 4.8f,
            defaultHeightIn = 3.6f,
            recommendedMaterial = "Premium Vinyl",
            isBuiltIn = true,
            svgContent = """
                <svg viewBox="0 0 120 90" xmlns="http://www.w3.org/2000/svg">
                  <circle id="Sun Disk" fill="#D95D39" cx="60" cy="36" r="22"/>
                  <path id="Back Ridge" fill="#2A9D8F" d="M10,76 L44,32 L68,62 L84,42 L110,76 Z"/>
                  <path id="Front Ridge" fill="#0D7C66" d="M24,76 L58,38 L92,76 Z"/>
                  <rect id="Horizon Base" fill="#191D1B" x="10" y="79" width="100" height="4" rx="2"/>
                </svg>
            """.trimIndent()
        ),
        DesignEntity(
            id = "lib_scallop_gift_tag",
            title = "Scalloped Gift Tag + Score",
            category = "Cards & 3D",
            description = "Foldable cardstock gift tag featuring an outer cut perimeter, punch hole, and center score fold line.",
            tags = "tag,gift,cardstock,score,fold,card",
            defaultWidthIn = 3.0f,
            defaultHeightIn = 5.0f,
            recommendedMaterial = "Cardstock 80lb",
            isBuiltIn = true,
            svgContent = """
                <svg viewBox="0 0 90 150" xmlns="http://www.w3.org/2000/svg">
                  <path id="Tag Cut Contour" fill="#F1EDE5" stroke="#0D7C66" stroke-width="2.5" d="M22,12 H68 L80,26 V138 H10 V26 Z"/>
                  <circle id="Ribbon Hole" fill="#FFFFFF" stroke="#0D7C66" stroke-width="2" cx="45" cy="24" r="5"/>
                  <line id="Fold Score Line" stroke="#D95D39" stroke-width="2" x1="12" y1="80" x2="78" y2="80"/>
                  <path id="Heart Window" fill="#D95D39" d="M45,122 C45,122 31,111 31,102 C31,96 36,93 40,93 C43,93 45,95.5 45,95.5 C45,95.5 47,93 50,93 C54,93 59,96 59,102 C59,111 45,122 45,122 Z"/>
                </svg>
            """.trimIndent()
        ),
        DesignEntity(
            id = "lib_pillow_box",
            title = "Foldable Pillow Favor Box",
            category = "Cards & 3D",
            description = "3D cardstock favor box template with curved side score arcs and interlocking end flaps.",
            tags = "box,3d,favor,cardstock,score,packaging",
            defaultWidthIn = 6.5f,
            defaultHeightIn = 5.0f,
            recommendedMaterial = "Kraft Board",
            isBuiltIn = true,
            svgContent = """
                <svg viewBox="0 0 160 120" xmlns="http://www.w3.org/2000/svg">
                  <path id="Box Cut Outline" fill="#F1EDE5" stroke="#0D7C66" stroke-width="2.5" d="M20,24 Q50,8 80,24 Q110,8 140,24 V96 Q110,112 80,96 Q50,112 20,96 Z"/>
                  <line id="Center Spine Score" stroke="#D95D39" stroke-width="2" x1="80" y1="24" x2="80" y2="96"/>
                  <path id="Left Top Arc Score" fill="none" stroke="#D95D39" stroke-width="1.8" d="M20,24 Q50,40 80,24"/>
                  <path id="Right Top Arc Score" fill="none" stroke="#D95D39" stroke-width="1.8" d="M80,24 Q110,40 140,24"/>
                  <path id="Left Bottom Arc Score" fill="none" stroke="#D95D39" stroke-width="1.8" d="M20,96 Q50,80 80,96"/>
                  <path id="Right Bottom Arc Score" fill="none" stroke="#D95D39" stroke-width="1.8" d="M80,96 Q110,80 140,96"/>
                </svg>
            """.trimIndent()
        ),
        DesignEntity(
            id = "lib_lotus_mandala",
            title = "Eight-Petal Lotus Mandala",
            category = "Mandala",
            description = "Symmetrical layered lotus mandala suited for multi-layer cardstock art or metallic foil transfers.",
            tags = "mandala,lotus,geometric,layered,cardstock",
            defaultWidthIn = 5.5f,
            defaultHeightIn = 5.5f,
            recommendedMaterial = "Cardstock 80lb",
            isBuiltIn = true,
            svgContent = """
                <svg viewBox="0 0 120 120" xmlns="http://www.w3.org/2000/svg">
                  <circle id="Outer Halo" fill="none" stroke="#0D7C66" stroke-width="3" cx="60" cy="60" r="52"/>
                  <g id="Petal Ring" fill="#0D7C66">
                    <path d="M60,12 C68,26 68,42 60,52 C52,42 52,26 60,12 Z"/>
                    <path d="M60,12 C68,26 68,42 60,52 C52,42 52,26 60,12 Z" transform="rotate(45 60 60)"/>
                    <path d="M60,12 C68,26 68,42 60,52 C52,42 52,26 60,12 Z" transform="rotate(90 60 60)"/>
                    <path d="M60,12 C68,26 68,42 60,52 C52,42 52,26 60,12 Z" transform="rotate(135 60 60)"/>
                    <path d="M60,12 C68,26 68,42 60,52 C52,42 52,26 60,12 Z" transform="rotate(180 60 60)"/>
                    <path d="M60,12 C68,26 68,42 60,52 C52,42 52,26 60,12 Z" transform="rotate(225 60 60)"/>
                    <path d="M60,12 C68,26 68,42 60,52 C52,42 52,26 60,12 Z" transform="rotate(270 60 60)"/>
                    <path d="M60,12 C68,26 68,42 60,52 C52,42 52,26 60,12 Z" transform="rotate(315 60 60)"/>
                  </g>
                  <circle id="Inner Core" fill="#D95D39" cx="60" cy="60" r="14"/>
                  <circle id="Center Gem" fill="#FAF8F5" cx="60" cy="60" r="6"/>
                </svg>
            """.trimIndent()
        ),
        DesignEntity(
            id = "lib_sunburst_medallion",
            title = "Geometric Sunburst Crest",
            category = "Mandala",
            description = "Bold geometric starburst with clean straight cuts for foil cards, coasters, and wall stencils.",
            tags = "geometric,sunburst,stencil,foil,mandala",
            defaultWidthIn = 5.0f,
            defaultHeightIn = 5.0f,
            recommendedMaterial = "Adhesive Foil",
            isBuiltIn = true,
            svgContent = """
                <svg viewBox="0 0 120 120" xmlns="http://www.w3.org/2000/svg">
                  <polygon id="Starburst 1" fill="#C2842D" points="60,8 69,41 102,32 79,56 112,60 79,69 102,92 69,79 60,112 51,79 18,92 41,69 8,60 41,51 18,32 51,41"/>
                  <circle id="Inner Ring" fill="#FAF8F5" cx="60" cy="60" r="20"/>
                  <polygon id="Center Octagon" fill="#0D7C66" points="60,44 71,49 76,60 71,71 60,76 49,71 44,60 49,49"/>
                </svg>
            """.trimIndent()
        ),
        DesignEntity(
            id = "lib_butterfly_cutout",
            title = "Papercraft Butterfly",
            category = "Cards & 3D",
            description = "Detailed wing cutouts for 3D wall butterflies, cake toppers, and greeting card pop-ups.",
            tags = "butterfly,cake topper,3d,cardstock,paper",
            defaultWidthIn = 4.0f,
            defaultHeightIn = 3.4f,
            recommendedMaterial = "Cardstock 80lb",
            isBuiltIn = true,
            svgContent = """
                <svg viewBox="0 0 120 100" xmlns="http://www.w3.org/2000/svg">
                  <path id="Left Wings" fill="#D95D39" d="M57,46 C42,18 12,14 14,38 C16,52 34,56 46,56 C30,62 22,80 36,86 C48,92 56,74 57,62 Z"/>
                  <path id="Right Wings" fill="#D95D39" d="M63,46 C78,18 108,14 106,38 C104,52 86,56 74,56 C90,62 98,80 84,86 C72,92 64,74 63,62 Z"/>
                  <rect id="Body" fill="#191D1B" x="57" y="34" width="6" height="40" rx="3"/>
                  <path id="Antennae" fill="none" stroke="#191D1B" stroke-width="2" d="M59,34 Q52,20 44,18 M61,34 Q68,20 76,18"/>
                </svg>
            """.trimIndent()
        ),
        DesignEntity(
            id = "lib_registration_marks",
            title = "Layer Alignment Marks",
            category = "Home Decor",
            description = "Two precision diamond/crosshair registration targets to align multi-color vinyl decals effortlessly.",
            tags = "registration,alignment,layering,vinyl,tool",
            defaultWidthIn = 6.0f,
            defaultHeightIn = 1.5f,
            recommendedMaterial = "Premium Vinyl",
            isBuiltIn = true,
            svgContent = """
                <svg viewBox="0 0 180 45" xmlns="http://www.w3.org/2000/svg">
                  <path id="Left Target" fill="#D95D39" d="M22,6 L30,22 L22,38 L14,22 Z"/>
                  <path id="Right Target" fill="#D95D39" d="M158,6 L166,22 L158,38 L150,22 Z"/>
                  <rect id="Guide Frame" fill="none" stroke="#0D7C66" stroke-width="2" x="42" y="10" width="96" height="24" rx="4"/>
                </svg>
            """.trimIndent()
        )
    )
}
