package com.example.studybudy.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studybudy.R;
import com.example.studybudy.databinding.ItemGroupBinding;
import com.example.studybudy.model.Group;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter displaying Study Group cards with Join/Joined button and overflow menu.
 */
public class GroupAdapter extends RecyclerView.Adapter<GroupAdapter.GroupViewHolder> {

    public interface OnGroupJoinClickListener {
        void onJoinClick(Group group);
    }

    public interface OnGroupClickListener {
        void onGroupClick(Group group);
    }

    public interface OnGroupLongClickListener {
        void onGroupLongClick(Group group, View view);
    }

    public interface OnGroupMoreClickListener {
        void onGroupMoreClick(Group group, View anchorView);
    }

    private final List<Group> groups = new ArrayList<>();
    private final OnGroupJoinClickListener joinClickListener;
    private final OnGroupClickListener clickListener;
    private OnGroupLongClickListener longClickListener;
    private OnGroupMoreClickListener moreClickListener;

    public GroupAdapter(
            List<Group> initialGroups,
            OnGroupJoinClickListener joinClickListener,
            OnGroupClickListener clickListener
    ) {
        if (initialGroups != null) {
            groups.addAll(initialGroups);
        }
        this.joinClickListener = joinClickListener;
        this.clickListener = clickListener;
    }

    public void setOnGroupLongClickListener(OnGroupLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
    }

    public void setOnGroupMoreClickListener(OnGroupMoreClickListener moreClickListener) {
        this.moreClickListener = moreClickListener;
    }

    public void updateData(List<Group> newGroups) {
        groups.clear();
        if (newGroups != null) {
            groups.addAll(newGroups);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GroupViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemGroupBinding binding = ItemGroupBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new GroupViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull GroupViewHolder holder, int position) {
        holder.bind(groups.get(position));
    }

    @Override
    public int getItemCount() {
        return groups.size();
    }

    public class GroupViewHolder extends RecyclerView.ViewHolder {
        private final ItemGroupBinding binding;

        GroupViewHolder(ItemGroupBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Group group) {
            Context ctx = binding.getRoot().getContext();
            binding.tvGroupName.setText(group.getName());
            String description = group.getDescription() != null ? group.getDescription() : "";
            binding.tvGroupDescription.setText(description);
            binding.tvGroupDescription.setVisibility(description.trim().isEmpty() ? View.GONE : View.VISIBLE);
            binding.tvMemberCount.setText(ctx.getResources().getQuantityString(
                    R.plurals.members_count,
                    group.getMemberCount(),
                    group.getMemberCount()
            ));

            if (group.isPrivate()) {
                binding.tvPrivacyBadge.setText(ctx.getString(R.string.private_group));
                binding.tvPrivacyBadge.setTextColor(ContextCompat.getColor(ctx, R.color.secondary));
                binding.tvPrivacyBadge.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, R.color.soft_blue)
                ));
            } else {
                binding.tvPrivacyBadge.setText(ctx.getString(R.string.public_group));
                binding.tvPrivacyBadge.setTextColor(ContextCompat.getColor(ctx, R.color.primary));
                binding.tvPrivacyBadge.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, R.color.soft_purple)
                ));
            }

            if (group.isJoined()) {
                binding.btnJoin.setText(ctx.getString(R.string.joined));
                binding.btnJoin.setEnabled(false);
                binding.btnJoin.setTextColor(ContextCompat.getColor(ctx, R.color.primary));
                binding.btnJoin.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, R.color.soft_purple)
                ));
            } else {
                binding.btnJoin.setText(ctx.getString(R.string.join));
                binding.btnJoin.setEnabled(true);
                binding.btnJoin.setTextColor(ContextCompat.getColor(ctx, R.color.white));
                binding.btnJoin.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, R.color.primary)
                ));
            }

            binding.btnJoin.setOnClickListener(v -> {
                if (joinClickListener != null) {
                    joinClickListener.onJoinClick(group);
                }
            });

            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onGroupClick(group);
                }
            });

            binding.getRoot().setOnLongClickListener(v -> {
                if (longClickListener != null) {
                    longClickListener.onGroupLongClick(group, v);
                    return true;
                }
                return false;
            });

            binding.btnMore.setOnClickListener(v -> {
                if (moreClickListener != null) {
                    moreClickListener.onGroupMoreClick(group, v);
                }
            });
        }
    }
}
