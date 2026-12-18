package com.example.studybudy.adapter;

import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studybudy.R;
import com.example.studybudy.databinding.ItemMessageBinding;
import com.example.studybudy.model.Message;
import com.google.android.material.shape.CornerFamily;
import com.google.android.material.shape.ShapeAppearanceModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView adapter displaying group chat message bubbles.
 */
public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    private final List<Message> messages = new ArrayList<>();
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    public MessageAdapter(List<Message> initialMessages) {
        if (initialMessages != null) {
            messages.addAll(initialMessages);
        }
    }

    public void updateData(List<Message> newMessages) {
        messages.clear();
        if (newMessages != null) {
            messages.addAll(newMessages);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMessageBinding binding = ItemMessageBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new MessageViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        holder.bind(messages.get(position));
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    public class MessageViewHolder extends RecyclerView.ViewHolder {
        private final ItemMessageBinding binding;

        MessageViewHolder(ItemMessageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Message message) {
            Context ctx = binding.getRoot().getContext();
            float density = ctx.getResources().getDisplayMetrics().density;
            float largeCorner = 16f * density;
            float tailCorner = 4f * density;
            int sideGap = (int) (48 * density);
            int strokePx = (int) density;

            binding.tvSenderName.setText(message.getSenderName());
            binding.tvMessageText.setText(message.getText());
            binding.tvTimestamp.setText(timeFormat.format(new Date(message.getTimestamp())));

            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) binding.cvMessage.getLayoutParams();

            if (message.isMine()) {
                binding.getRoot().setGravity(Gravity.END);
                params.setMarginStart(sideGap);
                params.setMarginEnd(0);
                binding.cvMessage.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.primary));
                binding.cvMessage.setStrokeWidth(0);
                binding.cvMessage.setCardElevation(0f);
                binding.cvMessage.setShapeAppearanceModel(
                        ShapeAppearanceModel.builder()
                                .setTopLeftCorner(CornerFamily.ROUNDED, largeCorner)
                                .setTopRightCorner(CornerFamily.ROUNDED, largeCorner)
                                .setBottomLeftCorner(CornerFamily.ROUNDED, largeCorner)
                                .setBottomRightCorner(CornerFamily.ROUNDED, tailCorner)
                                .build()
                );
                binding.tvMessageText.setTextColor(ContextCompat.getColor(ctx, R.color.onPrimary));
                binding.tvSenderName.setVisibility(View.GONE);
            } else {
                binding.getRoot().setGravity(Gravity.START);
                params.setMarginStart(0);
                params.setMarginEnd(sideGap);
                binding.cvMessage.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.surface));
                binding.cvMessage.setStrokeColor(ContextCompat.getColor(ctx, R.color.border));
                binding.cvMessage.setStrokeWidth(strokePx);
                binding.cvMessage.setCardElevation(density);
                binding.cvMessage.setShapeAppearanceModel(
                        ShapeAppearanceModel.builder()
                                .setTopLeftCorner(CornerFamily.ROUNDED, largeCorner)
                                .setTopRightCorner(CornerFamily.ROUNDED, largeCorner)
                                .setBottomLeftCorner(CornerFamily.ROUNDED, tailCorner)
                                .setBottomRightCorner(CornerFamily.ROUNDED, largeCorner)
                                .build()
                );
                binding.tvMessageText.setTextColor(ContextCompat.getColor(ctx, R.color.text_primary));
                binding.tvSenderName.setVisibility(View.VISIBLE);
            }
            binding.cvMessage.setLayoutParams(params);
        }
    }
}
