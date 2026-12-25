package com.rakshith.mypersonalos.ui.health

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Hand-built line icons matching the approved Gym & Diet preview. Tinted at
 * the call site, so every vector is authored in white.
 */
object ForgeIcons {
    val Dumbbell = lineIcon("dumbbell", "M3 9v6M6 7v10M18 7v10M21 9v6M6 12h12")
    val Cable = lineIcon("cable", circle(12f, 4.6f, 2.1f), "M12 6.7v7M8 18.5l4-4.8 4 4.8M9 18.5h6")
    val Machine = lineIcon("machine", "M4 20V5h7v15M11 9h8v11M7 5v4M14 13h5M14 17h5")
    val Barbell = lineIcon("barbell", "M2 12h20M5 8v8M8 6v12M16 6v12M19 8v8")
    val Bodyweight = lineIcon("bodyweight", circle(12f, 5.6f, 2.2f), "M5 17c3-4 11-4 14 0M7.5 13.5l4.5-2 4.5 2")
    val Cardio = lineIcon("cardio", "M3 12h4l2.5-6 4 12 2.5-6H21")
    val Sunrise = lineIcon("sunrise", "M3 18h18M6 18a6 6 0 0 1 12 0M12 4v3M5.6 8.6l1.8 1.8M18.4 8.6l-1.8 1.8")
    val Bolt = lineIcon("bolt", "M13 2 5 13h6l-1 9 9-12h-6l0-8z")
    val Flame = lineIcon("flame", "M12 3c3 4 6 6.5 6 11a6 6 0 0 1-12 0c0-2.2 1-4 2.5-5.8C10 9.6 11 7 12 3z")
    val Seeds = lineIcon("seeds", circle(7f, 9f, 2.2f), circle(15f, 7f, 2.2f), circle(12f, 15f, 2.2f), "M9 11l2 2M13 9l1.5 3")
    val Moon = lineIcon("moon", "M20 14.5A8 8 0 0 1 9.5 4a8 8 0 1 0 10.5 10.5z")
    val Recovery = lineIcon("recovery", "M12 3c3 4 5 6.5 5 9.5a5 5 0 0 1-10 0C7 9.5 9 7 12 3z")

    val Check = lineIcon("check", "M5 12.5l4.5 4.5L19 7.5", strokeWidth = 3.2f)
    val Back = lineIcon("back", "M15 5l-7 7 7 7", strokeWidth = 2f)
    val Chevron = lineIcon("chevron", "M6 9l6 6 6-6", strokeWidth = 2f)
    val Plus = lineIcon("plus", "M12 5v14M5 12h14", strokeWidth = 2f)
    val Dots = lineIcon(
        "dots",
        fills = listOf(circle(12f, 5.5f, 1.7f), circle(12f, 12f, 1.7f), circle(12f, 18.5f, 1.7f))
    )
    val Fork = lineIcon("fork", "M7 3v6a2 2 0 0 0 4 0V3M9 3v18M17 3c-1.6 2-2.4 4.4-2.4 6.8 0 1.4 1 2.4 2.4 2.4V21")
    val Target = lineIcon("target", circle(12f, 12f, 8f), circle(12f, 12f, 3.4f), "M12 2v3M12 19v3M2 12h3M19 12h3")
    val Sparkle = lineIcon(
        "sparkle",
        "M12 3l1.8 5.2L19 10l-5.2 1.8L12 17l-1.8-5.2L5 10l5.2-1.8L12 3zM19 16l.8 2.2L22 19l-2.2.8L19 22l-.8-2.2L16 19l2.2-.8L19 16z"
    )
    val Edit = lineIcon("edit", "M4 20h4L19 9l-4-4L4 16v4zM14 6l4 4")
    val Trash = lineIcon("trash", "M4 7h16M9 7V4h6v3M7 7l1 13h8l1-13M10 11v5M14 11v5")
    val Drag = lineIcon("drag", "M8 7h8M8 12h8M8 17h8", strokeWidth = 2f)

    fun forGlyph(glyph: ForgeGlyph): ImageVector = when (glyph) {
        ForgeGlyph.DUMBBELL -> Dumbbell
        ForgeGlyph.CABLE -> Cable
        ForgeGlyph.MACHINE -> Machine
        ForgeGlyph.BARBELL -> Barbell
        ForgeGlyph.BODYWEIGHT -> Bodyweight
        ForgeGlyph.CARDIO -> Cardio
        ForgeGlyph.RECOVERY -> Recovery
        ForgeGlyph.SUNRISE -> Sunrise
        ForgeGlyph.BOLT -> Bolt
        ForgeGlyph.FLAME -> Flame
        ForgeGlyph.SEEDS -> Seeds
        ForgeGlyph.MOON -> Moon
    }
}

private fun circle(cx: Float, cy: Float, r: Float): String =
    "M${cx - r} ${cy}a$r $r 0 1 0 ${r * 2} 0a$r $r 0 1 0 ${-r * 2} 0Z"

private fun pathNodes(d: String): List<PathNode> = PathParser().parsePathString(d).toNodes()

private fun lineIcon(
    name: String,
    vararg paths: String,
    strokeWidth: Float = 1.7f,
    fills: List<String> = emptyList()
): ImageVector {
    val builder = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    )
    paths.forEach { d ->
        builder.addPath(
            pathData = pathNodes(d),
            fill = null,
            stroke = SolidColor(Color.White),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
    }
    fills.forEach { d ->
        builder.addPath(
            pathData = pathNodes(d),
            fill = SolidColor(Color.White),
            stroke = null
        )
    }
    return builder.build()
}

/** Abstract phase motifs echoing each family's material (200 x 220 viewport). */
object ForgeMotifs {
    private fun motif(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 200.dp,
            defaultHeight = 220.dp,
            viewportWidth = 200f,
            viewportHeight = 220f
        ).apply(block).build()

    private fun ImageVector.Builder.stroke(d: String, width: Float, alpha: Float) {
        addPath(
            pathData = pathNodes(d),
            fill = null,
            stroke = SolidColor(Color.White),
            strokeAlpha = alpha,
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
    }

    private fun ImageVector.Builder.dot(cx: Float, cy: Float, r: Float, alpha: Float = 1f) {
        addPath(
            pathData = pathNodes(circle(cx, cy, r)),
            fill = SolidColor(Color.White),
            fillAlpha = alpha,
            stroke = null
        )
    }

    val Ember = motif("ember") {
        stroke(circle(168f, 46f, 46f), 1.6f, 0.5f)
        stroke(circle(168f, 46f, 86f), 1.4f, 0.3f)
        stroke(circle(168f, 46f, 128f), 1.4f, 0.18f)
        stroke("M112 196l46-52 46 52M112 156l46-52 46 52", 5f, 0.55f)
        dot(168f, 46f, 7f, 0.9f)
    }

    val Steel = motif("steel") {
        stroke("M42 0v220M92 0v220M142 0v220M192 0v220", 1f, 0.28f)
        stroke(circle(92f, 58f, 15f), 2f, 0.6f)
        dot(92f, 58f, 4f, 0.75f)
        stroke("M92 73v66M62 152h60M62 152v24M122 152v24", 2.4f, 0.55f)
        stroke("M142 26l58 118", 1f, 0.2f)
        stroke(circle(142f, 142f, 28f), 1.5f, 0.3f)
    }

    val Basalt = motif("basalt") {
        addGroup(name = "slab1", rotate = -14f, pivotX = 84f, pivotY = 34f)
        stroke("M84 34h92v30H84z", 2f, 0.55f)
        clearGroup()
        addGroup(name = "slab2", rotate = -14f, pivotX = 72f, pivotY = 82f)
        stroke("M72 82h112v34H72z", 2f, 0.45f)
        clearGroup()
        addGroup(name = "slab3", rotate = -14f, pivotX = 60f, pivotY = 134f)
        stroke("M60 134h132v38H60z", 2f, 0.35f)
        clearGroup()
        stroke("M30 192h150M46 206h118", 2f, 0.22f)
    }

    val Titanium = motif("titanium") {
        stroke("M20 20h170v180H20z", 1f, 0.2f)
        stroke("M20 60h170M20 100h170M20 140h170M20 180h170M60 20v180M100 20v180M140 20v180M180 20v180", 1f, 0.16f)
        stroke("M60 200L190 40M90 200L200 70", 2.4f, 0.4f)
        addGroup(name = "diamond", rotate = 45f, pivotX = 152f, pivotY = 42f)
        stroke("M140 30h24v24h-24z", 2f, 0.6f)
        clearGroup()
        dot(80f, 120f, 5f, 0.7f)
    }

    val Gold = motif("gold") {
        stroke(circle(152f, 86f, 34f), 3f, 0.7f)
        stroke(circle(152f, 86f, 62f), 1.5f, 0.42f)
        stroke(circle(152f, 86f, 94f), 1.5f, 0.24f)
        stroke("M30 192h140M60 192v-34M90 192v-50M120 192v-34M150 192v-58", 3f, 0.4f)
        dot(152f, 86f, 8f, 0.8f)
    }

    val Carbon = motif("carbon") {
        stroke("M0 120h48l16-42 24 84 20-64 16 22h76", 3.2f, 0.7f)
        stroke("M0 160h60l14-26 22 52 16-34h88", 1.5f, 0.3f)
        stroke("M0 80h120", 1f, 0.18f)
    }

    fun of(family: ForgeFamily): ImageVector = when (family) {
        ForgeFamily.EMBER -> Ember
        ForgeFamily.STEEL -> Steel
        ForgeFamily.BASALT -> Basalt
        ForgeFamily.TITANIUM -> Titanium
        ForgeFamily.GOLD -> Gold
        ForgeFamily.CARBON -> Carbon
    }
}
