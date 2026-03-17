@file:Suppress("FunctionName")

package com.sevengates.ui

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.sevengates.data.ExerciseDemoAsset
import com.sevengates.data.ExerciseDemoCatalog
import com.sevengates.data.ExerciseDemoCatalogLoader
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

@Composable
internal fun rememberExerciseDemoCatalog(): ExerciseDemoCatalog {
    val context = LocalContext.current.applicationContext
    return remember(context) { ExerciseDemoCatalogCache.get(context) }
}

@Suppress("FunctionName")
@Composable
internal fun ExerciseDemoCard(
    demo: ExerciseDemoAsset,
    modifier: Modifier = Modifier,
) {
    SevenCard(
        modifier =
            modifier
                .fillMaxWidth()
                .testTag("ExerciseDemoCard-${demo.key}"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(
                text = demo.title,
                sevenStyle = SevenTextStyle.TitleSmall,
            )
            ExerciseDemoVisual(demo = demo)
            SevenText(
                text = "What to notice",
                sevenStyle = SevenTextStyle.LabelMedium,
                color = SevenTheme.colors.primary,
            )
            SevenText(
                text = demo.whatToNotice,
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ExerciseDemoVisual(demo: ExerciseDemoAsset) {
    when {
        demo.videoAssetPath != null -> ExerciseDemoVideo(demo = demo)
        demo.posterAssetPath != null -> ExerciseDemoPoster(demo = demo)
        else -> ExerciseDemoPlaceholder(demo = demo)
    }
}

@Composable
private fun ExerciseDemoVideo(demo: ExerciseDemoAsset) {
    val context = LocalContext.current
    val player =
        remember(demo.key, demo.videoAssetPath, demo.loopByDefault) {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri("asset:///${demo.videoAssetPath}"))
                repeatMode = if (demo.loopByDefault) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_OFF
                playWhenReady = false
                prepare()
            }
        }

    DisposableEffect(player) {
        onDispose { player.release() }
    }

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SevenTheme.colors.surfaceVariant)
                .testTag("ExerciseDemoCard-${demo.key}-video"),
    ) {
        AndroidView(
            factory = { androidContext ->
                PlayerView(androidContext).apply {
                    useController = !demo.loopByDefault
                    this.player = player
                }
            },
            update = { view ->
                view.useController = !demo.loopByDefault
                view.player = player
            },
            modifier = Modifier.fillMaxWidth().height(180.dp),
        )
    }
}

@Composable
private fun ExerciseDemoPoster(demo: ExerciseDemoAsset) {
    val context = LocalContext.current
    val bitmap =
        remember(demo.posterAssetPath, context) {
            demo.posterAssetPath?.let { assetPath ->
                runCatching {
                    context.assets.open(assetPath).use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        }

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SevenTheme.colors.surfaceVariant)
                .testTag("ExerciseDemoCard-${demo.key}-poster"),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "${demo.title} poster",
                modifier = Modifier.fillMaxWidth().height(180.dp),
                contentScale = ContentScale.Crop,
            )
        } else {
            SevenText(
                text = "Poster preview",
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ExerciseDemoPlaceholder(demo: ExerciseDemoAsset) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SevenTheme.colors.secondary.copy(alpha = 0.12f))
                .testTag("ExerciseDemoCard-${demo.key}-placeholder"),
        contentAlignment = Alignment.Center,
    ) {
        SevenText(
            text = "Coach cue",
            sevenStyle = SevenTextStyle.TitleSmall,
            color = SevenTheme.colors.secondary,
        )
    }
}

private object ExerciseDemoCatalogCache {
    @Volatile
    private var cached: ExerciseDemoCatalog? = null

    fun get(context: Context): ExerciseDemoCatalog {
        cached?.let { return it }
        return synchronized(this) {
            cached
                ?: runCatching {
                    ExerciseDemoCatalogLoader().load(context)
                }.getOrElse {
                    ExerciseDemoCatalog.Empty
                }.also { loaded ->
                    cached = loaded
                }
        }
    }
}
