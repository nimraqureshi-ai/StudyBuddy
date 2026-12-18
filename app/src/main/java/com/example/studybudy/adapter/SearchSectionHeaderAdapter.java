package com.example.studybudy.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studybudy.databinding.ItemSearchSectionHeaderBinding;

/**
 * Single-item adapter rendering a styled section header inside ConcatAdapter search results.
 */
public class SearchSectionHeaderAdapter extends RecyclerView.Adapter<SearchSectionHeaderAdapter.HeaderViewHolder> {

    @StringRes
    private final int titleRes;
    @DrawableRes
    private final int iconRes;
    @ColorRes
    private final int accentColorRes;
    @ColorRes
    private final int softBgColorRes;

    private int count = 0;
    private boolean showDivider = false;

    public SearchSectionHeaderAdapter(
            @StringRes int titleRes,
            @DrawableRes int iconRes,
            @ColorRes int accentColorRes,
            @ColorRes int softBgColorRes
    ) {
        this.titleRes = titleRes;
        this.iconRes = iconRes;
        this.accentColorRes = accentColorRes;
        this.softBgColorRes = softBgColorRes;
    }

    public void update(int count, boolean showDivider) {
        boolean wasVisible = this.count > 0;
        boolean isVisible = count > 0;
        this.count = count;
        this.showDivider = showDivider;
        if (wasVisible && isVisible) {
            notifyItemChanged(0);
        } else if (!wasVisible && isVisible) {
            notifyItemInserted(0);
        } else if (wasVisible) {
            notifyItemRemoved(0);
        }
    }

    @NonNull
    @Override
    public HeaderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSearchSectionHeaderBinding binding = ItemSearchSectionHeaderBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new HeaderViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull HeaderViewHolder holder, int position) {
        holder.bind();
    }

    @Override
    public int getItemCount() {
        return count > 0 ? 1 : 0;
    }

    public class HeaderViewHolder extends RecyclerView.ViewHolder {
        private final ItemSearchSectionHeaderBinding binding;

        HeaderViewHolder(ItemSearchSectionHeaderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind() {
            Context ctx = binding.getRoot().getContext();
            int accentColor = ContextCompat.getColor(ctx, accentColorRes);
            ColorStateList softBg = ColorStateList.valueOf(ContextCompat.getColor(ctx, softBgColorRes));

            binding.viewSectionDivider.setVisibility(showDivider ? View.VISIBLE : View.GONE);
            binding.tvSectionTitle.setText(titleRes);
            binding.ivSectionIcon.setImageResource(iconRes);
            binding.ivSectionIcon.setImageTintList(ColorStateList.valueOf(accentColor));
            binding.ivSectionIcon.setBackgroundTintList(softBg);

            binding.tvSectionCount.setText(String.valueOf(count));
            binding.tvSectionCount.setTextColor(accentColor);
            binding.tvSectionCount.setBackgroundTintList(softBg);
        }
    }
}
