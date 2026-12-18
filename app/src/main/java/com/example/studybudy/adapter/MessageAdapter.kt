package com.example.studybudy.adapter

import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.studybudy.R
import com.example.studybudy.databinding.ItemMessageBinding
import com.example.studybudy.model.Message
import com.google.android.material.shape.CornerFamily
import com.google.android.material.shape.ShapeAppearanceModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MessageAdapter(
    private var messages: List<Message>
) : RecyclerView.Adapter<MessageAdapter.MessageViewHolder>() {

    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    fun updateData(newMessages: List<Message>) {
        messages = newMessages
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val binding = ItemMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MessageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(messages[position])
    }

    override fun getItemCount() = messages.size

    inner class MessageViewHolder(private val binding: ItemMessageBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(message: Message) {
            val ctx = binding.root.context
            val density = ctx.resources.displayMetrics.density
            val largeCorner = 16f * density
            val tailCorner = 4f * density
            val sideGap = (48 * density).toInt()
            val strokePx = (1 * density).toInt()

            binding.tvSenderName.text = message.senderName
            binding.tvMessageText.text = message.text
            binding.tvTimestamp.text = timeFormat.format(Date(message.timestamp))

            val params = binding.cvMessage.layoutParams as LinearLayout.LayoutParams

            if (message.isMine) {
                binding.root.gravity = Gravity.END
                params.marginStart = sideGap
                params.marginEnd = 0
                binding.cvMessage.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.primary))
                binding.cvMessage.strokeWidth = 0
                binding.cvMessage.cardElevation = 0f
                binding.cvMessage.shapeAppearanceModel = ShapeAppearanceModel.builder()
                    .setTopLeftCorner(CornerFamily.ROUNDED, largeCorner)
                    .setTopRightCorner(CornerFamily.ROUNDED, largeCorner)
                    .setBottomLeftCorner(CornerFamily.ROUNDED, largeCorner)
                    .setBottomRightCorner(CornerFamily.ROUNDED, tailCorner)
                    .build()
                binding.tvMessageText.setTextColor(ContextCompat.getColor(ctx, R.color.onPrimary))
                binding.tvSenderName.visibility = View.GONE
            } else {
                binding.root.gravity = Gravity.START
                params.marginStart = 0
                params.marginEnd = sideGap
                binding.cvMessage.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.surface))
                binding.cvMessage.strokeColor = ContextCompat.getColor(ctx, R.color.border)
                binding.cvMessage.strokeWidth = strokePx
                binding.cvMessage.cardElevation = density
                binding.cvMessage.shapeAppearanceModel = ShapeAppearanceModel.builder()
                    .setTopLeftCorner(CornerFamily.ROUNDED, largeCorner)
                    .setTopRightCorner(CornerFamily.ROUNDED, largeCorner)
                    .setBottomLeftCorner(CornerFamily.ROUNDED, tailCorner)
                    .setBottomRightCorner(CornerFamily.ROUNDED, largeCorner)
                    .build()
                binding.tvMessageText.setTextColor(ContextCompat.getColor(ctx, R.color.text_primary))
                binding.tvSenderName.visibility = View.VISIBLE
            }
            binding.cvMessage.layoutParams = params
        }
    }
}
