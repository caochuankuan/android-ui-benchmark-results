```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ---------------------------------------------------------------------------
 *  Design tokens extracted from the reference screen
 * ------------------------------------------------------------------------- */
private val Cream = Color(0xFFFAF7EA)
private val Ink = Color(0xFF0E0E0C)
private val SubtleGray = Color(0xFF8A8A7C)
private val ChipYellow = Color(0xFFF6EFC4)
private val LogoYellow = Color(0xFFEDC93C)
private val LogoInk = Color(0xFF2E2A0C)
private val SoftGrayBtn = Color(0xFFEBE8DA)
private val Mint = Color(0xFFA8D8AA)
private val MintInk = Color(0xFF0E2A13)
private val Olive = Color(0xFF5C6A26)
private val CardWhite = Color(0xFFFFFFFF)

/* ---------------------------------------------------------------------------
 *  Mock data
 * ------------------------------------------------------------------------- */
private enum class Artwork { JIND, ZIKAR, MANGDA, AROMA, ATTACK, DAILY_A, DAILY_B }

private data class QuickPick(
    val title: String,
    val subtitle: String,
    val artwork: Artwork
)

private data class Track(
    val title: String,
    val subtitle: String,
    val artwork: Artwork
)

private val quickPicks = listOf(
    QuickPick("Jind Mahi (Remix)", "Mastane, Raaginder, Sunidhi", Artwork.JIND),
    QuickPick("Zikar", "Rito Riba, Saaheal", Artwork.ZIKAR),
    QuickPick("Mangda Wale", "Talwiinder, Kidd Manny", Artwork.MANGDA),
    QuickPick("Aroma", "Nirvair Pannu, Jaymeet", Artwork.AROMA)
)

private val dailyTracks = listOf(
    Track("Attach", "Sidhu Moose Wala, Steel Banglez", Artwork.ATTACK),
    Track("Mangda Wale", "Talwiinder, Kidd Manny", Artwork.MANGDA),
    Track("Zikar", "Rito Riba, Saaheal", Artwork.ZIKAR)
)

/* ---------------------------------------------------------------------------
 *  Screen
 * ------------------------------------------------------------------------- */
@Composable
fun PixelMusicScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = WindowInsets.systemBars.asPaddingValues()
        ) {
            item { TopBar() }
            item { GreetingHeader() }
            item { QuickPicksHeader() }
            item { QuickPicksRow() }
            item { YourMixSection() }
            item { DailyMixCard() }
            items(dailyTracks) { track -> TrackRow(track) }
            item { Spacer(modifier = Modifier.height(28.dp)) }
        }
    }
}

/* ---------------------------------------------------------------------------
 *  Top bar
 * ------------------------------------------------------------------------- */
@Composable
private fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(ChipYellow)
                .padding(start = 7.dp, end = 13.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LogoMark(modifier = Modifier.size(21.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "PixelMusic",
                color = Ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        RoundIconButton {
            CloudIcon(modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(9.dp))
        RoundIconButton {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = "Settings",
                tint = Ink,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun RoundIconButton(
    size: Dp = 36.dp,
    background: Color = CardWhite,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .shadow(elevation = 3.dp, shape = CircleShape, clip = false)
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun LogoMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = LogoYellow,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(w * 0.30f)
        )
        val cx = w / 2f
        val cy = h / 2f
        val r = w * 0.32f
        val petal = Path().apply {
            moveTo(cx, cy - r)
            quadraticBezierTo(cx + r * 0.34f, cy - r * 0.34f, cx + r, cy)
            quadraticBezierTo(cx + r * 0.34f, cy + r * 0.34f, cx, cy + r)
            quadraticBezierTo(cx - r * 0.34f, cy + r * 0.34f, cx - r, cy)
            quadraticBezierTo(cx - r * 0.34f, cy - r * 0.34f, cx, cy - r)
            close()
        }
        drawPath(petal, LogoInk)
        drawCircle(color = LogoYellow, radius = r * 0.28f, center = Offset(cx, cy))
    }
}

@Composable
private fun CloudIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cloud = Path().apply {
            moveTo(w * 0.20f, h * 0.82f)
            cubicTo(w * 0.00f, h * 0.82f, w * 0.01f, h * 0.46f, w * 0.26f, h * 0.46f)
            cubicTo(w * 0.28f, h * 0.10f, w * 0.72f, h * 0.08f, w * 0.75f, h * 0.44f)
            cubicTo(w * 0.97f, h * 0.40f, w * 1.00f, h * 0.82f, w * 0.79f, h * 0.82f)
            close()
        }
        drawPath(cloud, Ink)
    }
}

/* ---------------------------------------------------------------------------
 *  Greeting + Quick Picks header
 * ------------------------------------------------------------------------- */
@Composable
private fun GreetingHeader() {
    Text(
        text = "Glad to see you, Yo! ANSHU. \uD83C\uDF55",
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp),
        color = Ink,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.3).sp
    )
}

@Composable
private fun QuickPicksHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Quick Picks",
            color = Ink,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.2).sp
        )
        Spacer(modifier = Modifier.weight(1f))
        RoundIconButton(size = 38.dp, background = SoftGrayBtn) {
            Icon(
                imageVector = Icons.Filled.ArrowForward,
                contentDescription = "See all",
                tint = Ink,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun QuickPicksRow() {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(quickPicks) { pick ->
            Column(modifier = Modifier.width(118.dp)) {
                ArtworkBox(
                    artwork = pick.artwork,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(136.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = pick.title,
                    color = Ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = pick.subtitle,
                    color = SubtleGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/* ---------------------------------------------------------------------------
 *  Your Mix
 * ------------------------------------------------------------------------- */
@Composable
private fun YourMixSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 34.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Your\nMix",
                color = Ink,
                fontSize = 46.sp,
                lineHeight = 43.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1.6).sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Today's Mix for you",
                color = SubtleGray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(96.dp)
                .shadow(elevation = 2.dp, shape = CircleShape, clip = false)
                .clip(CircleShape)
                .background(Mint),
            contentAlignment = Alignment.Center
        ) {
            ShuffleIcon(modifier = Modifier.size(36.dp))
        }
    }
}

@Composable
private fun ShuffleIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round)

        val topToBottom = Path().apply {
            moveTo(w * 0.08f, h * 0.28f)
            lineTo(w * 0.20f, h * 0.28f)
            cubicTo(w * 0.44f, h * 0.28f, w * 0.56f, h * 0.72f, w * 0.78f, h * 0.72f)
        }
        val bottomToTop = Path().apply {
            moveTo(w * 0.08f, h * 0.72f)
            lineTo(w * 0.20f, h * 0.72f)
            cubicTo(w * 0.44f, h * 0.72f, w * 0.56f, h * 0.28f, w * 0.78f, h * 0.28f)
        }
        drawPath(topToBottom, MintInk, style = stroke)
        drawPath(bottomToTop, MintInk, style = stroke)

        drawArrowHead(tip = Offset(w * 0.95f, h * 0.72f), color = MintInk, unit = w)
        drawArrowHead(tip = Offset(w * 0.95f, h * 0.28f), color = MintInk, unit = w)
    }
}

private fun DrawScope.drawArrowHead(tip: Offset, color: Color, unit: Float) {
    val head = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(tip.x - unit * 0.20f, tip.y - unit * 0.15f)
        lineTo(tip.x - unit * 0.20f, tip.y + unit * 0.15f)
        close()
    }
    drawPath(head, color)
}

/* ---------------------------------------------------------------------------
 *  Daily Mix card
 * ------------------------------------------------------------------------- */
@Composable
private fun DailyMixCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 30.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Olive)
            .padding(start = 16.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "DAILY MIX",
                color = CardWhite,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.3.sp
            )
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = "Based on History",
                color = CardWhite.copy(alpha = 0.82f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .width(78.dp)
                .height(46.dp)
        ) {
            ArtworkBox(
                artwork = Artwork.DAILY_A,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(46.dp)
                    .shadow(elevation = 2.dp, shape = RoundedCornerShape(9.dp), clip = true)
                    .clip(RoundedCornerShape(9.dp))
            )
            ArtworkBox(
                artwork = Artwork.DAILY_B,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(46.dp)
                    .shadow(elevation = 2.dp, shape = RoundedCornerShape(9.dp), clip = true)
                    .clip(RoundedCornerShape(9.dp))
            )
        }
    }
}

/* ---------------------------------------------------------------------------
 *  Track row
 * ------------------------------------------------------------------------- */
@Composable
private fun TrackRow(track: Track) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CardWhite)
            .padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ArtworkBox(
            artwork = track.artwork,
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(8.dp))
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = Ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = track.subtitle,
                color = SubtleGray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(SoftGrayBtn),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = "More options",
                tint = Ink,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/* ---------------------------------------------------------------------------
 *  Artwork placeholders (gradient / vector, tone matched to the reference)
 * ------------------------------------------------------------------------- */
@Composable
private fun ArtworkBox(artwork: Artwork, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        when (artwork) {
            Artwork.JIND -> drawJind()
            Artwork.ZIKAR -> drawZikar()
            Artwork.MANGDA -> drawMangda()
            Artwork.AROMA -> drawAroma()
            Artwork.ATTACK -> drawAttack()
            Artwork.DAILY_A -> drawDailyA()
            Artwork.DAILY_B -> drawDailyB()
        }
    }
}

private fun DrawScope.drawJind() {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFFEBDCB4), Color(0xFFDDC47C), Color(0xFFB99A3C))
        )
    )
    drawCircle(
        color = Color(0x33FFF6CE),
        radius = w * 0.45f,
        center = Offset(w * 0.78f, h * 0.16f)
    )
    var x = -w * 0.1f
    while (x < w * 1.2f) {
        drawLine(
            color = Color(0xFF8E7A2C).copy(alpha = 0.40f),
            start = Offset(x, h * 0.70f),
            end = Offset(x + w * 0.10f, h),
            strokeWidth = w * 0.012f
        )
        x += w * 0.09f
    }
    val dots = listOf(
        0.12f to 0.78f, 0.30f to 0.88f, 0.62f to 0.80f,
        0.78f to 0.90f, 0.46f to 0.93f, 0.90f to 0.76f
    )
    dots.forEach { dot ->
        drawCircle(
            color = Color(0xFFF3DF7C),
            radius = w * 0.022f,
            center = Offset(w * dot.first, h * dot.second)
        )
    }
    drawOval(
        color = Color(0xFFCE6B2F),
        topLeft = Offset(w * 0.24f, h * 0.55f),
        size = Size(w * 0.46f, h * 0.34f)
    )
    drawOval(
        color = Color(0xFFE29445),
        topLeft = Offset(w * 0.19f, h * 0.60f),
        size = Size(w * 0.30f, h * 0.27f)
    )
    drawCircle(color = Color(0xFFB9581F), radius = w * 0.135f, center = Offset(w * 0.47f, h * 0.50f))
    drawCircle(color = Color(0xFFE09B52), radius = w * 0.085f, center = Offset(w * 0.47f, h * 0.475f))
}

private fun DrawScope.drawZikar() {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFFE5A4B8), Color(0xFFD4809A), Color(0xFFC46C88))
        )
    )
    drawRoundRect(
        color = Color(0xFFAF2B3C).copy(alpha = 0.5f),
        topLeft = Offset(w * 0.06f, h * 0.05f),
        size = Size(w * 0.88f, h * 0.90f),
        cornerRadius = CornerRadius(w * 0.06f),
        style = Stroke(width = w * 0.022f)
    )
    drawRoundRect(
        color = Color(0xFF161616),
        topLeft = Offset(w * 0.24f, h * 0.44f),
        size = Size(w * 0.52f, h * 0.38f),
        cornerRadius = CornerRadius(w * 0.14f)
    )
    drawCircle(color = Color(0xFF161616), radius = w * 0.11f, center = Offset(w * 0.52f, h * 0.37f))
    drawCircle(color = Color(0xFFD8B79A), radius = w * 0.072f, center = Offset(w * 0.54f, h * 0.355f))
    var i = 0
    while (i < 5) {
        drawRoundRect(
            color = Color(0xFFB3243A),
            topLeft = Offset(w * (0.16f + i * 0.14f), h * 0.15f),
            size = Size(w * 0.085f, h * 0.045f),
            cornerRadius = CornerRadius(w * 0.012f)
        )
        i++
    }
}

private fun DrawScope.drawMangda() {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF2B3126), Color(0xFF15190F), Color(0xFF090A07))
        )
    )
    drawCircle(color = Color(0x223C5A34), radius = w * 0.75f, center = Offset(w * 0.18f