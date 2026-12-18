package com.example.studybudy.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studybudy.R;
import com.example.studybudy.databinding.ItemNoteBinding;
import com.example.studybudy.model.Note;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView adapter displaying Note cards in grid or list layouts.
 */
public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    public interface OnNoteClickListener {
        void onNoteClick(Note note);
    }

    public interface OnNoteLongClickListener {
        void onNoteLongClick(Note note, View view);
    }

    public interface OnNoteMoreClickListener {
        void onNoteMoreClick(Note note, View anchorView);
    }

    private final List<Note> notes = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private boolean useListSpacing;
    private final OnNoteClickListener clickListener;
    private OnNoteLongClickListener longClickListener;
    private OnNoteMoreClickListener moreClickListener;

    public NoteAdapter(List<Note> initialNotes, boolean useListSpacing, OnNoteClickListener clickListener) {
        if (initialNotes != null) {
            notes.addAll(initialNotes);
        }
        this.useListSpacing = useListSpacing;
        this.clickListener = clickListener;
    }

    public NoteAdapter(List<Note> initialNotes, OnNoteClickListener clickListener) {
        this(initialNotes, false, clickListener);
    }

    public void setUseListSpacing(boolean useListSpacing) {
        this.useListSpacing = useListSpacing;
        notifyDataSetChanged();
    }

    public void setOnNoteLongClickListener(OnNoteLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
    }

    public void setOnNoteMoreClickListener(OnNoteMoreClickListener moreClickListener) {
        this.moreClickListener = moreClickListener;
    }

    public void updateData(List<Note> newNotes) {
        notes.clear();
        if (newNotes != null) {
            notes.addAll(newNotes);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemNoteBinding binding = ItemNoteBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new NoteViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        holder.bind(notes.get(position));
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    public class NoteViewHolder extends RecyclerView.ViewHolder {
        private final ItemNoteBinding binding;

        NoteViewHolder(ItemNoteBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Note note) {
            Context ctx = binding.getRoot().getContext();
            ViewGroup.LayoutParams rawLp = binding.getRoot().getLayoutParams();
            if (rawLp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) rawLp;
                if (useListSpacing) {
                    int horizontal = ctx.getResources().getDimensionPixelSize(R.dimen.screen_padding);
                    int vertical = ctx.getResources().getDimensionPixelSize(R.dimen.spacing_small);
                    lp.setMargins(horizontal, vertical, horizontal, vertical);
                } else {
                    int gridMargin = ctx.getResources().getDimensionPixelSize(R.dimen.spacing_small);
                    lp.setMargins(gridMargin, gridMargin, gridMargin, gridMargin);
                }
                binding.getRoot().setLayoutParams(lp);
            }

            binding.tvNoteTitle.setText(note.getTitle());
            binding.tvNotePreview.setText(note.getContent());
            binding.tvNoteDate.setText(dateFormat.format(new Date(note.getDate())));

            int cardColor = note.getColor() == Color.WHITE
                    ? ContextCompat.getColor(ctx, R.color.surface)
                    : note.getColor();
            binding.getRoot().setCardBackgroundColor(cardColor);

            // Pick foreground tint with higher contrast so both seeded dark notes and pastel notes stay legible.
            int darkInk = 0xFF20243A;
            boolean useDarkInk = ColorUtils.calculateContrast(darkInk, cardColor)
                    >= ColorUtils.calculateContrast(Color.WHITE, cardColor);
            int primaryTextColor = useDarkInk ? darkInk : Color.WHITE;
            int secondaryTextColor = useDarkInk ? 0xCC20243A : 0xE6FFFFFF;

            binding.tvNoteTitle.setTextColor(primaryTextColor);
            binding.tvNotePreview.setTextColor(secondaryTextColor);
            binding.tvNoteDate.setTextColor(secondaryTextColor);
            binding.btnMore.setImageTintList(ColorStateList.valueOf(primaryTextColor));

            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onNoteClick(note);
                }
            });

            binding.getRoot().setOnLongClickListener(v -> {
                if (longClickListener != null) {
                    longClickListener.onNoteLongClick(note, v);
                    return true;
                }
                return false;
            });

            binding.btnMore.setOnClickListener(v -> {
                if (moreClickListener != null) {
                    moreClickListener.onNoteMoreClick(note, v);
                }
            });
        }
    }
}
