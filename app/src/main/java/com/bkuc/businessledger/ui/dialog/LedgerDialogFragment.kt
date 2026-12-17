package com.bkuc.businessledger.ui.dialog

import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import com.bkuc.businessledger.R
import com.bkuc.businessledger.databinding.ViewDialogHeaderBinding

abstract class LedgerDialogFragment : DialogFragment() {

    override fun onStart() {
        super.onStart()

        val window = dialog?.window ?: return
        window.setBackgroundDrawableResource(android.R.color.transparent)
        window.setWindowAnimations(R.style.DialogWindowAnimation)
        window.setDimAmount(0.52f)

        val density = resources.displayMetrics.density
        val screenWidth = resources.displayMetrics.widthPixels
        val width = minOf(
            (screenWidth * 0.92f).toInt(),
            screenWidth - (32 * density).toInt(),
            (560 * density).toInt()
        )
        window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)

        view?.let { content ->
            content.alpha = 0f
            content.scaleX = 0.97f
            content.scaleY = 0.97f
            content.translationY = 8 * density
            content.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0f)
                .setDuration(220)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }
    }

    protected fun configureHeader(
        header: ViewDialogHeaderBinding,
        title: String,
        subtitle: String,
        @DrawableRes icon: Int,
        @ColorRes iconTint: Int = R.color.icon_blue,
        @ColorRes iconBackground: Int = R.color.icon_blue_bg
    ) {
        header.tvDialogTitle.text = title
        header.tvDialogSubtitle.text = subtitle
        header.ivIcon.setImageResource(icon)
        header.ivIcon.imageTintList =
            android.content.res.ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), iconTint)
            )
        header.cardIcon.setCardBackgroundColor(
            ContextCompat.getColor(requireContext(), iconBackground)
        )
    }
}
