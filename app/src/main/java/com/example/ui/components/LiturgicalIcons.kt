package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Consistent custom liturgical vector icons shared across the Sidebar Drawer,
 * Ibadah hub, and Buku Lagu screens.
 *
 * Each icon is built on a 24x24 viewport and tints cleanly with Material Icon(tint = ...).
 */
object LiturgicalIcons {

    /** Rosary: Latin cross at center surrounded by circular beads (dots) around it. */
    val Rosary: ImageVector by lazy {
        ImageVector.Builder(
            name = "LiturgicalRosary",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            val fill = SolidColor(Color.Black)
            val stroke = SolidColor(Color.Black)
            // 10 evenly spaced beads around the central cross
            val cx = 12f
            val cy = 12f
            val rx = 8.4f
            val ry = 8.8f
            val count = 10
            for (i in 0 until count) {
                val angle = (2.0 * PI * i / count) - (PI / 2.0)
                val bx = cx + (rx * cos(angle)).toFloat()
                val by = cy + (ry * sin(angle)).toFloat()
                val r = 1.45f
                path(fill = fill) {
                    moveTo(bx - r, by)
                    arcTo(r, r, 0f, true, true, bx + r, by)
                    arcTo(r, r, 0f, true, true, bx - r, by)
                    close()
                }
            }
            // Central cross
            path(
                stroke = stroke,
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 7.6f)
                lineTo(12f, 16.4f)
                moveTo(8.8f, 10.6f)
                lineTo(15.2f, 10.6f)
            }
        }.build()
    }

    /** Tata Perayaan Ekaristi: Sacred Host (Body of Christ) above a Chalice (Cup). */
    val Eucharist: ImageVector by lazy {
        ImageVector.Builder(
            name = "LiturgicalEucharist",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            val stroke = SolidColor(Color.Black)
            // Host (circular Body of Christ) above chalice
            path(
                stroke = stroke,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                val cx = 12f
                val cy = 5.4f
                val r = 3.2f
                moveTo(cx - r, cy)
                arcTo(r, r, 0f, true, true, cx + r, cy)
                arcTo(r, r, 0f, true, true, cx - r, cy)
                close()
            }
            // Subtle cross on the Host
            path(
                stroke = stroke,
                strokeLineWidth = 1.25f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 3.6f)
                lineTo(12f, 7.2f)
                moveTo(10.3f, 5.1f)
                lineTo(13.7f, 5.1f)
            }
            // Chalice bowl, stem, knop, and base
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Cup rim and curved bowl
                moveTo(6.6f, 10.5f)
                lineTo(17.4f, 10.5f)
                curveTo(17.3f, 14.3f, 15.0f, 16.5f, 12.0f, 16.5f)
                curveTo(9.0f, 16.5f, 6.7f, 14.3f, 6.6f, 10.5f)
                close()
                // Stem
                moveTo(12f, 16.5f)
                lineTo(12f, 20.6f)
                // Knop
                moveTo(10.3f, 18.4f)
                lineTo(13.7f, 18.4f)
                // Base
                moveTo(7.8f, 21.0f)
                lineTo(16.2f, 21.0f)
            }
        }.build()
    }

    /** Tata Perayaan Liturgi Sabda: Open book with a cross on the right page. */
    val LiturgyWord: ImageVector by lazy {
        ImageVector.Builder(
            name = "LiturgicalWord",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            val stroke = SolidColor(Color.Black)
            // Open book outline
            path(
                stroke = stroke,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Left page
                moveTo(12f, 6.4f)
                curveTo(10.2f, 5.2f, 6.4f, 4.8f, 3.0f, 5.4f)
                lineTo(3.0f, 18.2f)
                curveTo(6.4f, 17.6f, 10.2f, 18.0f, 12.0f, 19.3f)
                // Right page
                curveTo(13.8f, 18.0f, 17.6f, 17.6f, 21.0f, 18.2f)
                lineTo(21.0f, 5.4f)
                curveTo(17.6f, 4.8f, 13.8f, 5.2f, 12.0f, 6.4f)
                // Center spine
                moveTo(12f, 6.4f)
                lineTo(12f, 19.3f)
            }
            // Subtle script lines on left page
            path(
                stroke = stroke,
                strokeLineWidth = 1.3f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(5.6f, 9.4f)
                lineTo(9.6f, 9.4f)
                moveTo(5.6f, 12.2f)
                lineTo(9.6f, 12.2f)
                moveTo(5.6f, 15.0f)
                lineTo(8.4f, 15.0f)
            }
            // Cross on the right page
            path(
                stroke = stroke,
                strokeLineWidth = 1.65f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(16.5f, 8.6f)
                lineTo(16.5f, 15.0f)
                moveTo(14.3f, 11.0f)
                lineTo(18.7f, 11.0f)
            }
        }.build()
    }

    /** Magisterium: Heraldic teaching shield crowned with a subtle cross emblem. */
    val Magisterium: ImageVector by lazy {
        ImageVector.Builder(
            name = "LiturgicalMagisterium",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            val stroke = SolidColor(Color.Black)
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Shield crest
                moveTo(12f, 2.8f)
                lineTo(19.5f, 5.6f)
                lineTo(19.5f, 11.8f)
                curveTo(19.5f, 16.4f, 16.3f, 19.6f, 12f, 21.3f)
                curveTo(7.7f, 19.6f, 4.5f, 16.4f, 4.5f, 11.8f)
                lineTo(4.5f, 5.6f)
                close()
                // Papal cross inside shield
                moveTo(12f, 7.2f)
                lineTo(12f, 16.8f)
                moveTo(9.0f, 10.4f)
                lineTo(15.0f, 10.4f)
                // Upper shorter crossbar hinting at Magisterium authority
                moveTo(10.1f, 8.4f)
                lineTo(13.9f, 8.4f)
            }
        }.build()
    }

    /** Puji Syukur (Variant 1): Classic closed book with spine & centered Latin cross. */
    val PujiSyukur: ImageVector by lazy {
        ImageVector.Builder(
            name = "HymnalPujiSyukur",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            val stroke = SolidColor(Color.Black)
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Closed book cover
                moveTo(6.2f, 3.2f)
                lineTo(18.6f, 3.2f)
                curveTo(19.4f, 3.2f, 20.0f, 3.8f, 20.0f, 4.6f)
                lineTo(20.0f, 19.4f)
                curveTo(20.0f, 20.2f, 19.4f, 20.8f, 18.6f, 20.8f)
                lineTo(6.2f, 20.8f)
                curveTo(5.0f, 20.8f, 4.0f, 19.8f, 4.0f, 18.6f)
                lineTo(4.0f, 5.4f)
                curveTo(4.0f, 4.2f, 5.0f, 3.2f, 6.2f, 3.2f)
                close()
                // Left spine divider
                moveTo(7.4f, 3.2f)
                lineTo(7.4f, 20.8f)
                // Clean centered Latin cross on cover
                moveTo(13.7f, 7.2f)
                lineTo(13.7f, 16.4f)
                moveTo(10.5f, 10.6f)
                lineTo(16.9f, 10.6f)
            }
        }.build()
    }

    /** Madah Bakti (Variant 2): Closed book with cross framed in a soft oval/halo & bottom ribbon. */
    val MadahBakti: ImageVector by lazy {
        ImageVector.Builder(
            name = "HymnalMadahBakti",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            val stroke = SolidColor(Color.Black)
            path(
                stroke = stroke,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Book outline with tucked top edge
                moveTo(5.8f, 3.0f)
                lineTo(18.6f, 3.0f)
                lineTo(18.6f, 18.8f)
                lineTo(5.8f, 18.8f)
                curveTo(4.8f, 18.8f, 4.0f, 18.0f, 4.0f, 17.0f)
                lineTo(4.0f, 4.8f)
                curveTo(4.0f, 3.8f, 4.8f, 3.0f, 5.8f, 3.0f)
                close()
                // Bottom page edge stack
                moveTo(4.0f, 17.0f)
                lineTo(4.0f, 19.6f)
                curveTo(4.0f, 20.4f, 4.8f, 21.0f, 5.8f, 21.0f)
                lineTo(18.6f, 21.0f)
                // Bookmark ribbon notch
                moveTo(13.8f, 18.8f)
                lineTo(13.8f, 22.0f)
                lineTo(15.3f, 20.9f)
                lineTo(16.8f, 22.0f)
                lineTo(16.8f, 18.8f)
            }
            // Inner circle halo + cross
            path(
                stroke = stroke,
                strokeLineWidth = 1.4f,
                strokeLineCap = StrokeCap.Round
            ) {
                val cx = 11.4f
                val cy = 10.8f
                val r = 4.4f
                moveTo(cx - r, cy)
                arcTo(r, r, 0f, true, true, cx + r, cy)
                arcTo(r, r, 0f, true, true, cx - r, cy)
                close()
            }
            path(
                stroke = stroke,
                strokeLineWidth = 1.65f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(11.4f, 7.6f)
                lineTo(11.4f, 14.0f)
                moveTo(8.8f, 10.4f)
                lineTo(14.0f, 10.4f)
            }
        }.build()
    }

    /** BETK (Variant 3): Closed book with diamond-framed cross (Batak motif) & clasp detail. */
    val Betk: ImageVector by lazy {
        ImageVector.Builder(
            name = "HymnalBetk",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            val stroke = SolidColor(Color.Black)
            path(
                stroke = stroke,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Closed book cover
                moveTo(5.6f, 3.0f)
                lineTo(19.0f, 3.0f)
                curveTo(19.6f, 3.0f, 20.0f, 3.5f, 20.0f, 4.1f)
                lineTo(20.0f, 19.9f)
                curveTo(20.0f, 20.5f, 19.6f, 21.0f, 19.0f, 21.0f)
                lineTo(5.6f, 21.0f)
                curveTo(4.7f, 21.0f, 4.0f, 20.3f, 4.0f, 19.4f)
                lineTo(4.0f, 4.6f)
                curveTo(4.0f, 3.7f, 4.7f, 3.0f, 5.6f, 3.0f)
                close()
                // Clasp bands on left spine
                moveTo(4.0f, 7.4f)
                lineTo(6.6f, 7.4f)
                moveTo(4.0f, 16.6f)
                lineTo(6.6f, 16.6f)
            }
            // Diamond frame (subtle Batak geometric motif)
            path(
                stroke = stroke,
                strokeLineWidth = 1.35f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(13.0f, 6.2f)
                lineTo(18.0f, 12.0f)
                lineTo(13.0f, 17.8f)
                lineTo(8.0f, 12.0f)
                close()
            }
            // Cross inside diamond
            path(
                stroke = stroke,
                strokeLineWidth = 1.65f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(13.0f, 8.9f)
                lineTo(13.0f, 15.1f)
                moveTo(10.5f, 11.7f)
                lineTo(15.5f, 11.7f)
            }
        }.build()
    }

    /** Sacraments (Munus Sanctificandi): Dove (bird) carrying an olive branch in its mouth. */
    val SacramentsDove: ImageVector by lazy {
        ImageVector.Builder(
            name = "LiturgicalSacramentsDove",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            val stroke = SolidColor(Color.Black)
            val fill = SolidColor(Color.Black)
            // Dove body & raised wings (left-to-right flight profile)
            path(
                stroke = stroke,
                strokeLineWidth = 1.65f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Head & breast curve down to belly & tail
                moveTo(15.8f, 9.2f)
                curveTo(16.6f, 8.2f, 18.0f, 8.2f, 18.6f, 9.4f)
                // Beak tip
                lineTo(20.1f, 10.0f)
                lineTo(18.5f, 10.8f)
                // Throat & chest sweeping to tail
                curveTo(18.4f, 14.3f, 15.6f, 16.9f, 11.4f, 16.8f)
                curveTo(9.0f, 16.7f, 6.8f, 15.8f, 4.2f, 16.6f)
                // Tail fan
                lineTo(2.8f, 14.6f)
                curveTo(5.0f, 13.7f, 7.0f, 12.8f, 8.4f, 11.8f)
                // Upper back meeting raised wing base
                curveTo(9.6f, 11.0f, 11.4f, 10.6f, 13.2f, 10.6f)
                // Swept wing upward arc
                curveTo(11.0f, 9.0f, 7.8f, 6.6f, 5.8f, 4.4f)
                curveTo(8.8f, 4.8f, 11.6f, 6.2f, 13.8f, 8.2f)
                curveTo(14.5f, 8.8f, 15.2f, 9.1f, 15.8f, 9.2f)
                close()
            }
            // Inner wing feather line
            path(
                stroke = stroke,
                strokeLineWidth = 1.3f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(8.2f, 7.4f)
                curveTo(10.0f, 8.2f, 11.8f, 9.4f, 13.0f, 10.4f)
            }
            // Small eye dot
            path(fill = fill) {
                val cx = 17.2f
                val cy = 9.6f
                val r = 0.55f
                moveTo(cx - r, cy)
                arcTo(r, r, 0f, true, true, cx + r, cy)
                arcTo(r, r, 0f, true, true, cx - r, cy)
                close()
            }
            // Olive branch stem held in the dove's beak
            path(
                stroke = stroke,
                strokeLineWidth = 1.35f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.6f, 10.2f)
                curveTo(20.6f, 11.2f, 21.6f, 12.6f, 21.8f, 14.4f)
                // Small upper leaf
                moveTo(20.6f, 11.6f)
                curveTo(21.6f, 11.0f, 22.3f, 11.2f, 22.2f, 12.0f)
                curveTo(21.6f, 12.3f, 21.0f, 12.0f, 20.6f, 11.6f)
                // Small lower leaf
                moveTo(21.2f, 13.2f)
                curveTo(20.1f, 13.0f, 19.6f, 13.6f, 20.1f, 14.2f)
                curveTo(20.6f, 14.4f, 21.0f, 13.8f, 21.2f, 13.2f)
            }
        }.build()
    }

    /** Liturgical Cycle: Two half-circle cycle arcs with arrows and a Latin cross in the middle. */
    val LiturgicalCycle: ImageVector by lazy {
        ImageVector.Builder(
            name = "LiturgicalCycleCross",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            val stroke = SolidColor(Color.Black)
            // Top half-circle arc (clockwise from left to right) + right arrowhead
            path(
                stroke = stroke,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.0f, 10.2f)
                arcTo(8.2f, 8.2f, 0f, false, true, 19.8f, 9.4f)
                // Arrowhead at top-right tip
                moveTo(17.1f, 8.8f)
                lineTo(19.9f, 9.6f)
                lineTo(20.2f, 6.7f)
            }
            // Bottom half-circle arc (clockwise from right to left) + left arrowhead
            path(
                stroke = stroke,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20.0f, 13.8f)
                arcTo(8.2f, 8.2f, 0f, false, true, 4.2f, 14.6f)
                // Arrowhead at bottom-left tip
                moveTo(6.9f, 15.2f)
                lineTo(4.1f, 14.4f)
                lineTo(3.8f, 17.3f)
            }
            // Latin cross centered in the middle
            path(
                stroke = stroke,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12.0f, 7.6f)
                lineTo(12.0f, 16.4f)
                moveTo(8.8f, 10.8f)
                lineTo(15.2f, 10.8f)
            }
        }.build()
    }

    /** Gereja Katolik di Indonesia: Latin cross with a respectful silhouette of Corpus Christi. */
    val CrucifixCorpus: ImageVector by lazy {
        ImageVector.Builder(
            name = "LiturgicalCrucifixCorpus",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            val fill = SolidColor(Color.Black)
            val stroke = SolidColor(Color.Black)
            // Latin cross beams (outline/filled crisp silhouette)
            path(
                stroke = stroke,
                strokeLineWidth = 1.65f,
                strokeLineCap = StrokeCap.Square,
                strokeLineJoin = StrokeJoin.Miter
            ) {
                moveTo(12f, 2.2f)
                lineTo(12f, 21.8f)
                moveTo(5.2f, 7.6f)
                lineTo(18.8f, 7.6f)
            }
            // Subtle Corpus Christi silhouette superimposed on the cross
            // Head slightly bowed to the right
            path(fill = fill) {
                val cx = 12.25f
                val cy = 5.65f
                val r = 1.2f
                moveTo(cx - r, cy)
                arcTo(r, r, 0f, true, true, cx + r, cy)
                arcTo(r, r, 0f, true, true, cx - r, cy)
                close()
            }
            // Outstretched arms curving gracefully onto the crossbar + torso & legs
            path(fill = fill) {
                // Left hand along crossbar to shoulder
                moveTo(6.3f, 7.1f)
                lineTo(10.6f, 7.45f)
                // Torso down to waist / loincloth
                lineTo(10.85f, 12.1f)
                // Slight loincloth flare
                lineTo(10.4f, 13.4f)
                // Legs tapering to crossed feet
                lineTo(11.35f, 18.2f)
                lineTo(12.0f, 18.9f)
                lineTo(12.65f, 18.2f)
                lineTo(13.6f, 13.4f)
                lineTo(13.15f, 12.1f)
                // Right shoulder out to right hand along crossbar
                lineTo(13.4f, 7.45f)
                lineTo(17.7f, 7.1f)
                lineTo(17.7f, 8.25f)
                lineTo(13.7f, 8.75f)
                lineTo(13.3f, 12.3f)
                lineTo(13.85f, 13.75f)
                lineTo(12.55f, 19.2f)
                lineTo(11.45f, 19.2f)
                lineTo(10.15f, 13.75f)
                lineTo(10.7f, 12.3f)
                lineTo(10.3f, 8.75f)
                lineTo(6.3f, 8.25f)
                close()
            }
        }.build()
    }

    fun hymnBookIcon(book: String): ImageVector = when (book) {
        "PUJI_SYUKUR" -> PujiSyukur
        "MADAH_BAKTI" -> MadahBakti
        else -> Betk
    }
}
