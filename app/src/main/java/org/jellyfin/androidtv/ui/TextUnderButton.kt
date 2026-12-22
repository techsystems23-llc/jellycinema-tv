package org.jellyfin.androidtv.ui

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.util.TypedValue
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.annotation.DrawableRes
import androidx.core.view.isVisible
import androidx.core.view.setPadding
import org.jellyfin.androidtv.databinding.TextUnderButtonBinding
import org.jellyfin.androidtv.util.AndroidVersion
import org.jellyfin.androidtv.util.dp

class TextUnderButton @JvmOverloads constructor(
	context: Context,
	attrs: AttributeSet? = null,
	defStyleAttr: Int = 0,
	defStyleRes: Int = 0,
) : FrameLayout(context, attrs, defStyleAttr, defStyleRes) {
	val binding = TextUnderButtonBinding.inflate(LayoutInflater.from(context), this, true)

	init {
		isFocusable = true
		isFocusableInTouchMode = true
		descendantFocusability = FOCUS_BLOCK_DESCENDANTS
		if (AndroidVersion.isAtLeastO) defaultFocusHighlightEnabled = false
	}

	fun setLabel(text: String?) {
		binding.label.isVisible = text != null
		binding.label.text = text
		binding.imageButton.contentDescription = text
	}

	fun setIcon(@DrawableRes resource: Int, maxHeight: Int? = null) {
		binding.imageButton.setImageResource(resource)
		binding.imageButton.maxHeight = maxHeight ?: Int.MAX_VALUE
	}

	fun setPadding(padding: Int?) {
		binding.imageButton.setPadding(padding?.dp(context) ?: 0)
	}

	/** Play / Resume on a movie or show page: drawn as the white pill in the Jelly Cinema style. */
	var primary: Boolean = false

	/**
	 * Jelly Cinema look on movie and show pages (detail.polish), the same as the Home banner's buttons: Play / Resume
	 * is a white pill with the icon and word on one line; the other buttons are round, white-outlined and see-through.
	 * Highlighted with the remote, a button gets a red outline and grows a little; Watched / Favorite show a red icon
	 * while on. Same place and order as Jellyfin's buttons.
	 */
	fun applyJellyCinemaStyle() {
		val d = resources.displayMetrics.density
		fun px(v: Float) = (v * d).toInt()
		val red = 0xFFE0262B.toInt()
		val focusRed = 0xFFFF4D4F.toInt()
		fun shape(fill: Int, stroke: Int = 0, strokeWidth: Int = 0) = GradientDrawable().apply {
			if (primary) cornerRadius = 100f * d else shape = GradientDrawable.OVAL
			setColor(fill)
			if (strokeWidth > 0) setStroke(strokeWidth, stroke)
		}
		val focused = intArrayOf(android.R.attr.state_focused)
		val activated = intArrayOf(android.R.attr.state_activated)
		val background = StateListDrawable().apply {
			if (primary) {
				addState(focused, shape(Color.WHITE, focusRed, px(3f)))
				addState(intArrayOf(), shape(0xE6FFFFFF.toInt()))
			} else {
				addState(focused, shape(0x3DFFFFFF, focusRed, px(3f)))
				addState(intArrayOf(), shape(0x14FFFFFF, 0x73FFFFFF, px(2f)))
			}
		}
		val dark = 0xFF111111.toInt()
		val iconTint = if (primary) ColorStateList.valueOf(dark)
		else ColorStateList(arrayOf(activated, intArrayOf()), intArrayOf(red, Color.WHITE))
		// grows a little when highlighted, like the banner's buttons
		stateListAnimator = android.animation.StateListAnimator().apply {
			fun scaleTo(v: Float) = android.animation.AnimatorSet().apply {
				playTogether(
					android.animation.ObjectAnimator.ofFloat(this@TextUnderButton, "scaleX", v),
					android.animation.ObjectAnimator.ofFloat(this@TextUnderButton, "scaleY", v),
				)
				duration = 150
			}
			// the wide white pills don't grow (a long "Resume from 1:02:33" pill would push over its neighbour);
			// their red ring shows the highlight
			addState(focused, scaleTo(if (primary) 1f else 1.05f))
			addState(intArrayOf(), scaleTo(1f))
		}
		val icon = binding.imageButton
		val label = binding.label
		icon.imageTintList = iconTint
		icon.maxHeight = Int.MAX_VALUE
		if (primary) {
			binding.root.background = background
			binding.root.layoutParams = (binding.root.layoutParams ?: LayoutParams(0, 0)).apply {
				width = ViewGroup.LayoutParams.WRAP_CONTENT; height = px(36f)
			}
			binding.root.setPaddingRelative(px(14f), 0, px(16f), 0)
			icon.background = null
			icon.setPadding(0)
			icon.layoutParams = (icon.layoutParams as RelativeLayout.LayoutParams).apply {
				width = px(16f); height = px(16f)
				removeRule(RelativeLayout.ALIGN_PARENT_TOP); removeRule(RelativeLayout.CENTER_HORIZONTAL)
				addRule(RelativeLayout.CENTER_VERTICAL)
			}
			label.layoutParams = (label.layoutParams as RelativeLayout.LayoutParams).apply {
				width = ViewGroup.LayoutParams.WRAP_CONTENT; topMargin = 0; marginStart = px(6f)
				removeRule(RelativeLayout.BELOW); removeRule(RelativeLayout.CENTER_HORIZONTAL)
				addRule(RelativeLayout.END_OF, icon.id); addRule(RelativeLayout.CENTER_VERTICAL)
			}
			label.maxLines = 1
			label.alpha = 1f
			label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
			label.maxWidth = px(200f)
			label.ellipsize = android.text.TextUtils.TruncateAt.END
			label.setTypeface(label.typeface, Typeface.BOLD)
			label.setTextColor(dark)
		} else {
			// round buttons sized like the banner's, with a short one-line label, so a full row of them fits
			// next to the poster (the old 48 dp buttons with 85 dp labels ran past the edge)
			icon.background = background
			icon.setPadding(px(9f))
			icon.layoutParams = icon.layoutParams.apply { width = px(40f); height = px(40f) }
			label.layoutParams = (label.layoutParams as RelativeLayout.LayoutParams).apply { width = px(66f); topMargin = px(4f) }
			label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
			label.maxLines = 1
			label.ellipsize = android.text.TextUtils.TruncateAt.END
		}
	}

	companion object {
		@JvmStatic
		@Suppress("LongParameterList")
		fun create(
			context: Context,
			@DrawableRes icon: Int,
			maxHeight: Int? = null,
			padding: Int? = null,
			label: String? = null,
			onClickListener: OnClickListener
		) = TextUnderButton(context).apply {
			setLabel(label)
			setIcon(icon, maxHeight)
			setPadding(padding)
			setOnClickListener(onClickListener)
		}
	}
}
