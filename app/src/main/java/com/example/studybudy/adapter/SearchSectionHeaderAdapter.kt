package com.example.studybudy.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.studybudy.databinding.ItemSearchSectionHeaderBinding

class SearchSectionHeaderAdapter(
    @StringRes private val titleRes: Int,
    @DrawableRes private val iconRes: Int,
    @ColorRes private val accentColorRes: Int,
    @ColorRes private val softBgColorRes: Int
) : RecyclerView.Adapter<SearchSectionHeaderAdapter.HeaderViewHolder>() {

    private var count: Int = 0
    private var showDivider: Boolean = false

    fun update(count: Int, showDivider: Boolean) {
        val wasVisible = this.count > 0
        val isVisible = count > 0
        this.count = count
        this.showDivider = showDivider
        when {
            wasVisible && isVisible -> notifyItemChanged(0)
            !wasVisible && isVisible -> notifyItemInserted(0)
            wasVisible && !isVisible -> notifyItemRemoved(0)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HeaderViewHolder {
        val binding = ItemSearchSectionHeaderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HeaderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HeaderViewHolder, position: Int) {
        holder.bind()
    }

    override fun getItemCount(): Int = if (count > 0) 1 else 0

    inner class HeaderViewHolder(
        private val binding: ItemSearchSectionHeaderBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind() {
            val ctx = binding.root.context
            val accentColor = ContextCompat.getColor(ctx, accentColorRes)
            val softBg = ColorStateList.valueOf(ContextCompat.getColor(ctx, softBgColorRes))

            binding.viewSectionDivider.isVisible = showDivider
            binding.tvSectionTitle.setText(titleRes)
            binding.ivSectionIcon.setImageResource(iconRes)
            binding.ivSectionIcon.imageTintList = ColorStateList.valueOf(accentColor)
            binding.ivSectionIcon.backgroundTintList = softBg

            binding.tvSectionCount.text = count.toString()
            binding.tvSectionCount.setTextColor(accentColor)
            binding.tvSectionCount.backgroundTintList = softBg
        }
    }
}
