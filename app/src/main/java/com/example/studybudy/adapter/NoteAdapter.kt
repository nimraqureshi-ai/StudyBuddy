package com.example.studybudy.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.studybudy.R
import com.example.studybudy.databinding.ItemNoteBinding
import com.example.studybudy.model.Note
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NoteAdapter(
    private var notes: List<Note>,
    private val useListSpacing: Boolean = false,
    private val onItemClick: (Note) -> Unit
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    fun updateData(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        if (useListSpacing) {
            val lp = binding.root.layoutParams as ViewGroup.MarginLayoutParams
            val horizontal = parent.context.resources.getDimensionPixelSize(R.dimen.screen_padding)
            val vertical = parent.context.resources.getDimensionPixelSize(R.dimen.spacing_small)
            lp.setMargins(horizontal, vertical, horizontal, vertical)
            binding.root.layoutParams = lp
        }
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(notes[position])
    }

    override fun getItemCount() = notes.size

    inner class NoteViewHolder(private val binding: ItemNoteBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(note: Note) {
            binding.tvNoteTitle.text = note.title
            binding.tvNotePreview.text = note.content
            binding.tvNoteDate.text = dateFormat.format(Date(note.date))
            binding.llNoteContent.backgroundTintList = ColorStateList.valueOf(note.color)

            binding.root.setOnClickListener { onItemClick(note) }
        }
    }
}
