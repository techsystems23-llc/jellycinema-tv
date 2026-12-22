package org.jellyfin.androidtv.ui.presentation

import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.leanback.widget.RowPresenter
import org.jellyfin.androidtv.ui.DetailRowView
import org.jellyfin.androidtv.ui.itemdetail.MyDetailsOverviewRow
import org.jellyfin.androidtv.util.InfoLayoutHelper
import org.jellyfin.androidtv.util.MarkdownRenderer
import org.jellyfin.sdk.model.api.BaseItemKind

class MyDetailsOverviewRowPresenter(
	private val markdownRenderer: MarkdownRenderer,
) : RowPresenter() {
	class ViewHolder(
		private val detailRowView: DetailRowView,
		private val markdownRenderer: MarkdownRenderer,
	) : RowPresenter.ViewHolder(detailRowView) {
		private val binding get() = detailRowView.binding

		fun setItem(row: MyDetailsOverviewRow) {
			setTitle(row.item.name)

			InfoLayoutHelper.addInfoRow(view.context, row.item, row.item.mediaSources?.getOrNull(row.selectedMediaSourceIndex), binding.fdMainInfoRow, false)
			binding.fdGenreRow.text = row.item.genres?.joinToString(" / ")

			binding.infoTitle1.text = row.infoItem1?.label
			binding.infoValue1.text = row.infoItem1?.value

			binding.infoTitle2.text = row.infoItem2?.label
			binding.infoValue2.text = row.infoItem2?.value

			binding.infoTitle3.text = row.infoItem3?.label
			binding.infoValue3.text = row.infoItem3?.value

			binding.mainImage.load(row.imageDrawable, null, null, 1.0, 0)

			setSummary(row.summary)

			if (row.item.type == BaseItemKind.PERSON) {
				binding.fdSummaryText.maxLines = 9
				binding.fdGenreRow.isVisible = false
			}

			// Jelly Cinema look on movie and show pages (detail.polish): rounded poster and buttons
			val polish = runCatching {
				org.koin.java.KoinJavaComponent.get<org.jellyfin.androidtv.jellycinema.JellyCinemaRepository>(
					org.jellyfin.androidtv.jellycinema.JellyCinemaRepository::class.java
				).config.detailPolish
			}.getOrDefault(true)
			if (polish) {
				val radius = 16f * view.resources.displayMetrics.density
				binding.mainImage.outlineProvider = object : android.view.ViewOutlineProvider() {
					override fun getOutline(v: View, outline: android.graphics.Outline) =
						outline.setRoundRect(0, 0, v.width, v.height, radius)
				}
				binding.mainImage.clipToOutline = true
			}

			binding.fdButtonRow.removeAllViews()
			for (button in row.actions) {
				val parent = button.parent
				if (parent is ViewGroup) parent.removeView(button)

				if (polish) button.applyJellyCinemaStyle()
				binding.fdButtonRow.addView(button)
			}
			if (polish) {
				// room for the red ring and the slight grow on the highlighted button: the row and the views
				// around it must not cut it off
				val pad = (6 * view.resources.displayMetrics.density).toInt()
				binding.fdButtonRow.setPaddingRelative(0, pad, pad, pad)
				// a gap between the buttons, so a highlighted button's ring never touches the next one
				val gap = (10 * view.resources.displayMetrics.density).toInt()
				for (i in 0 until binding.fdButtonRow.childCount) {
					val child = binding.fdButtonRow.getChildAt(i)
					val lp = (child.layoutParams as? android.widget.LinearLayout.LayoutParams)
						?: android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
					lp.marginEnd = gap
					lp.gravity = android.view.Gravity.TOP
					child.layoutParams = lp
				}
				var v: View? = binding.fdButtonRow
				while (v is ViewGroup) {
					v.clipChildren = false
					v.clipToPadding = false
					if (v === view) break
					v = v.parent as? View
				}
			}
		}

		fun setTitle(title: String?) {
			binding.fdTitle.text = title
		}

		fun setSummary(summary: String?) {
			binding.fdSummaryText.text = summary?.let { markdownRenderer.toMarkdownSpanned(it) }
		}

		fun setInfoValue3(text: String?) {
			binding.infoValue3.text = text
		}
	}

	var viewHolder: ViewHolder? = null
		private set

	init {
		syncActivatePolicy = SYNC_ACTIVATED_CUSTOM
	}

	override fun createRowViewHolder(parent: ViewGroup): ViewHolder {
		val view = DetailRowView(parent.context)
		viewHolder = ViewHolder(view, markdownRenderer)
		return viewHolder!!
	}

	override fun onBindRowViewHolder(viewHolder: RowPresenter.ViewHolder, item: Any) {
		super.onBindRowViewHolder(viewHolder, item)
		if (item !is MyDetailsOverviewRow) return
		if (viewHolder !is ViewHolder) return

		viewHolder.setItem(item)
	}

	override fun onSelectLevelChanged(holder: RowPresenter.ViewHolder) = Unit
}
