package org.jellyfin.androidtv.jellycinema

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jellyfin.androidtv.ui.base.Text

/**
 * The Jelly Cinema look of Skip Intro and Up Next in the player (playback.overlays), matching the web version:
 * a frosted dark card (about 74% black with a thin light edge) in the bottom-right corner, sliding up and
 * fading in. The highlighted button is red with a white ring.
 */
object PlayerOverlayStyle {
	val ease = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
	val card = Color.Black.copy(alpha = 0.74f)
	val edge = Color.White.copy(alpha = 0.18f)
	val cardShape = RoundedCornerShape(20.dp)
	val pill = RoundedCornerShape(50)

	/** Space from the side and bottom of the screen (about 3% and 14%). */
	const val sideInset = 0.03f
	const val bottomInset = 0.14f

	fun enter(slidePx: Int): EnterTransition =
		fadeIn(tween(300, easing = ease)) + slideInVertically(tween(300, easing = ease)) { slidePx }

	fun exit(slidePx: Int): ExitTransition =
		fadeOut(tween(200, easing = ease)) + slideOutVertically(tween(200, easing = ease)) { slidePx }

	fun Modifier.frosted(shape: Shape): Modifier = this
		.clip(shape)
		.background(card)
		.border(1.dp, edge, shape)
}

/** A pill button for the player cards: red with a white ring when highlighted; [progress] fills it (Up Next timer). */
@Composable
fun PlayerPillButton(
	text: String,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	progress: Float = 0f,
) {
	val interaction = remember { MutableInteractionSource() }
	val focused by interaction.collectIsFocusedAsState()
	val shape = PlayerOverlayStyle.pill
	Box(
		modifier = modifier
			.then(if (focused) Modifier.border(2.dp, Color.White, shape) else Modifier)
			.clip(shape)
			.background(if (focused) JellyCinemaTheme.accent else Color.White.copy(alpha = 0.14f))
			.drawBehind { if (progress > 0f) drawRect(Color.White.copy(alpha = 0.22f), size = size.copy(width = size.width * progress)) }
			.clickable(interactionSource = interaction, indication = null, onClick = onClick)
			.padding(horizontal = 20.dp, vertical = 9.dp),
		contentAlignment = Alignment.Center,
	) {
		Text(text, style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White))
	}
}
