package ir.music.rinu.amir.feature.player.background

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import ir.music.rinu.amir.core.datastore.MiniPlayerBackgroundStyle

/** How far the cover is blurred behind the mini player - a small surface, so a softer blur than the player's. */
private val MiniCoverBlurRadius = 24.dp

/** The cover keeps a little transparency, so what is beneath the mini player shows past its background. */
private const val MiniCoverAlpha = 0.88f

/** The theme's surface over the cover, for the mini player's own text to read - lighter than the player's veil. */
private const val MiniCoverVeilAlpha = 0.28f

/**
 * How far the no-cover surface is drawn toward the theme's [androidx.compose.material3.ColorScheme.primaryContainer]
 * - its boldest tinted tone - so the theme's own colour shows strongly rather than as a near-neutral grey. The
 * container stays dark in a dark theme and light in a light one, so the mini player's own text still reads over it.
 */
private const val MiniNoCoverTint = 0.7f

private const val MiniCoverCrossfadeMillis = 600

/**
 * What the mini player is drawn over: ArchiveTune's `MiniPlayerBackground`, plus Rinu's blurred cover. A cover
 * style with no cover colours to draw from - nothing playing, or a cover that cannot be read - is drawn as the
 * theme's. Every style is drawn in the theme's tones, as the expanded player's are - see [PlayerBackground] -
 * veiled in the mini player's own surface, so the theme's text reads over each.
 */
@Composable
internal fun MiniPlayerBackground(
    style: MiniPlayerBackgroundStyle,
    coverArtUri: String?,
    gradientColors: List<Color>,
    modifier: Modifier = Modifier,
) {
    val surface = MaterialTheme.colorScheme.surfaceContainerHigh
    if (style == MiniPlayerBackgroundStyle.BLUR) {
        MiniBlurredCover(coverArtUri, surface, modifier)
        return
    }
    val first = gradientColors.firstOrNull()
    if (style == MiniPlayerBackgroundStyle.FOLLOW_THEME || first == null) {
        Box(modifier = modifier.background(surface))
        return
    }
    val second = gradientColors.getOrElse(1) { first }
    val third = gradientColors.getOrElse(2) { second }
    val fourth = gradientColors.getOrElse(3) { first }

    when (style) {
        MiniPlayerBackgroundStyle.GRADIENT ->
            Box(modifier = modifier) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0f to first.copy(alpha = 0.95f),
                                    0.52f to second.copy(alpha = 0.82f),
                                    1f to third.copy(alpha = 0.72f),
                                ),
                            ),
                        ),
                )
                Box(modifier = Modifier.fillMaxSize().background(surface.copy(alpha = 0.32f)))
            }

        MiniPlayerBackgroundStyle.GLOW ->
            Box(
                modifier = modifier.drawWithCache {
                    val width = size.width
                    val height = size.height
                    val startGlow = Brush.radialGradient(
                        colors = listOf(first.copy(alpha = 0.82f), first.copy(alpha = 0.38f), Color.Transparent),
                        center = Offset(width * 0.12f, height * 0.42f),
                        radius = width * 0.72f,
                    )
                    val endGlow = Brush.radialGradient(
                        colors = listOf(second.copy(alpha = 0.78f), second.copy(alpha = 0.34f), Color.Transparent),
                        center = Offset(width * 0.88f, height * 0.58f),
                        radius = width * 0.72f,
                    )
                    val topGlow = Brush.radialGradient(
                        colors = listOf(third.copy(alpha = 0.58f), Color.Transparent),
                        center = Offset(width * 0.52f, height * 0.05f),
                        radius = width * 0.54f,
                    )
                    val bottomGlow = Brush.radialGradient(
                        colors = listOf(fourth.copy(alpha = 0.46f), Color.Transparent),
                        center = Offset(width * 0.46f, height * 1.05f),
                        radius = width * 0.54f,
                    )
                    onDrawBehind {
                        drawRect(surface)
                        drawRect(startGlow)
                        drawRect(endGlow)
                        drawRect(topGlow)
                        drawRect(bottomGlow)
                        drawRect(surface.copy(alpha = 0.24f))
                    }
                },
            )

        MiniPlayerBackgroundStyle.FOLLOW_THEME, MiniPlayerBackgroundStyle.BLUR -> Unit
    }
}

/**
 * The playing cover, blurred into the mini player's background and left a little see-through. Blur needs
 * Android 12; below it - and with no cover to draw - the theme's own surface stands in.
 */
@Composable
private fun MiniBlurredCover(coverArtUri: String?, surface: Color, modifier: Modifier = Modifier) {
    val noCover = lerp(surface, MaterialTheme.colorScheme.primaryContainer, MiniNoCoverTint)
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || coverArtUri == null) {
        // No cover to blur: the theme's tone stands in for it, drawn at the cover's own transparency and veiled the
        // same, so this looks exactly as see-through as a blurred cover does.
        Box(modifier = modifier) {
            Box(modifier = Modifier.fillMaxSize().background(noCover.copy(alpha = MiniCoverAlpha)))
            Box(modifier = Modifier.fillMaxSize().background(surface.copy(alpha = MiniCoverVeilAlpha)))
        }
        return
    }
    AnimatedContent(
        targetState = coverArtUri,
        transitionSpec = {
            fadeIn(tween(MiniCoverCrossfadeMillis)) togetherWith fadeOut(tween(MiniCoverCrossfadeMillis))
        },
        label = "mini-player-blurred-cover",
        modifier = modifier,
    ) { artworkUri ->
        // A track can carry a cover address with no art behind it - a file with no embedded picture - and the load
        // then draws nothing. Until the cover is actually on screen, and for good if it never is, the theme stands
        // in beneath it, so the mini player is never left see-through over the list.
        var coverLoaded by remember(artworkUri) { mutableStateOf(false) }
        Box(modifier = Modifier.fillMaxSize()) {
            if (!coverLoaded) {
                // The themed tone at the cover's own alpha; the veil below completes the same transparency.
                Box(modifier = Modifier.fillMaxSize().background(noCover.copy(alpha = MiniCoverAlpha)))
            }
            AsyncImage(
                model = artworkUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                onSuccess = { coverLoaded = true },
                modifier = Modifier.fillMaxSize().blur(MiniCoverBlurRadius).alpha(MiniCoverAlpha),
            )
            Box(modifier = Modifier.fillMaxSize().background(surface.copy(alpha = MiniCoverVeilAlpha)))
        }
    }
}
