package com.example.studybudy.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.studybudy.R
import com.example.studybudy.databinding.ItemGroupBinding
import com.example.studybudy.model.Group

class GroupAdapter(
    private var groups: List<Group>,
    private val onJoinClick: (Group) -> Unit,
    private val onItemClick: (Group) -> Unit
) : RecyclerView.Adapter<GroupAdapter.GroupViewHolder>() {

    fun updateData(newGroups: List<Group>) {
        groups = newGroups
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroupViewHolder {
        val binding = ItemGroupBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GroupViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GroupViewHolder, position: Int) {
        holder.bind(groups[position])
    }

    override fun getItemCount() = groups.size

    inner class GroupViewHolder(private val binding: ItemGroupBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(group: Group) {
            val ctx = binding.root.context
            binding.tvGroupName.text = group.name
            binding.tvGroupDescription.text = group.description
            binding.tvGroupDescription.isVisible = group.description.isNotBlank()
            binding.tvMemberCount.text = ctx.resources.getQuantityString(
                R.plurals.members_count,
                group.memberCount,
                group.memberCount
            )

            if (group.isPrivate) {
                binding.tvPrivacyBadge.text = ctx.getString(R.string.private_group)
                binding.tvPrivacyBadge.setTextColor(ContextCompat.getColor(ctx, R.color.secondary))
                binding.tvPrivacyBadge.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(ctx, R.color.soft_blue)
                )
            } else {
                binding.tvPrivacyBadge.text = ctx.getString(R.string.public_group)
                binding.tvPrivacyBadge.setTextColor(ContextCompat.getColor(ctx, R.color.primary))
                binding.tvPrivacyBadge.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(ctx, R.color.soft_purple)
                )
            }

            if (group.isJoined) {
                binding.btnJoin.text = ctx.getString(R.string.joined)
                binding.btnJoin.isEnabled = false
                binding.btnJoin.setTextColor(ContextCompat.getColor(ctx, R.color.primary))
                binding.btnJoin.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(ctx, R.color.soft_purple)
                )
            } else {
                binding.btnJoin.text = ctx.getString(R.string.join)
                binding.btnJoin.isEnabled = true
                binding.btnJoin.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                binding.btnJoin.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(ctx, R.color.primary)
                )
            }

            binding.btnJoin.setOnClickListener { onJoinClick(group) }
            binding.root.setOnClickListener { onItemClick(group) }
        }
    }
}
