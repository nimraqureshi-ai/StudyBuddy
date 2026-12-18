package com.example.studybudy.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studybudy.R;
import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.databinding.ItemTaskBinding;
import com.example.studybudy.model.Course;
import com.example.studybudy.model.Priority;
import com.example.studybudy.model.Task;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * RecyclerView adapter displaying Task items with completion checkbox, priority dot, and due date.
 */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskCheckedListener {
        void onTaskChecked(Task task, boolean isChecked);
    }

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    public interface OnTaskLongClickListener {
        void onTaskLongClick(Task task, View view);
    }

    public interface OnTaskMoreClickListener {
        void onTaskMoreClick(Task task, View anchorView);
    }

    private final List<Task> tasks = new ArrayList<>();
    private final Map<String, String> courseNameMap = new HashMap<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private final OnTaskCheckedListener checkedListener;
    private final OnTaskClickListener clickListener;
    private OnTaskLongClickListener longClickListener;
    private OnTaskMoreClickListener moreClickListener;

    public TaskAdapter(
            List<Task> initialTasks,
            OnTaskCheckedListener checkedListener,
            OnTaskClickListener clickListener
    ) {
        if (initialTasks != null) {
            tasks.addAll(initialTasks);
        }
        this.checkedListener = checkedListener;
        this.clickListener = clickListener;
    }

    public void setOnTaskLongClickListener(OnTaskLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
    }

    public void setOnTaskMoreClickListener(OnTaskMoreClickListener moreClickListener) {
        this.moreClickListener = moreClickListener;
    }

    public void updateData(List<Task> newTasks) {
        tasks.clear();
        if (newTasks != null) {
            tasks.addAll(newTasks);
        }
        courseNameMap.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTaskBinding binding = ItemTaskBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new TaskViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(tasks.get(position));
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    private String resolveCourseName(Context ctx, String courseId) {
        if (courseId == null || courseId.isEmpty()) {
            return ctx.getString(R.string.no_course);
        }
        if (courseNameMap.containsKey(courseId)) {
            return courseNameMap.get(courseId);
        }
        Course course = DatabaseHelper.getInstance(ctx).getCourseById(courseId);
        String name = course != null ? course.getName() : ctx.getString(R.string.no_course);
        courseNameMap.put(courseId, name);
        return name;
    }

    public class TaskViewHolder extends RecyclerView.ViewHolder {
        private final ItemTaskBinding binding;

        TaskViewHolder(ItemTaskBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Task task) {
            Context ctx = binding.getRoot().getContext();
            binding.tvTaskTitle.setText(task.getTitle());
            binding.cbDone.setOnCheckedChangeListener(null);
            binding.cbDone.setChecked(task.isDone());

            if (task.isDone()) {
                binding.tvTaskTitle.setPaintFlags(binding.tvTaskTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                binding.tvTaskTitle.setAlpha(0.6f);
            } else {
                binding.tvTaskTitle.setPaintFlags(binding.tvTaskTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
                binding.tvTaskTitle.setAlpha(1.0f);
            }

            binding.tvCourseName.setText(resolveCourseName(ctx, task.getCourseId()));
            binding.tvDueDate.setText(dateFormat.format(new Date(task.getDueDate())));

            int priorityColor;
            Priority priority = task.getPriority() != null ? task.getPriority() : Priority.MEDIUM;
            switch (priority) {
                case LOW:
                    priorityColor = 0xFF4CAF50;
                    break;
                case HIGH:
                    priorityColor = 0xFFF44336;
                    break;
                case MEDIUM:
                default:
                    priorityColor = 0xFFFFC107;
                    break;
            }
            binding.viewPriority.setBackgroundTintList(ColorStateList.valueOf(priorityColor));

            binding.cbDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (checkedListener != null) {
                    checkedListener.onTaskChecked(task, isChecked);
                }
            });

            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onTaskClick(task);
                }
            });

            binding.getRoot().setOnLongClickListener(v -> {
                if (longClickListener != null) {
                    longClickListener.onTaskLongClick(task, v);
                    return true;
                }
                return false;
            });

            binding.btnMore.setOnClickListener(v -> {
                if (moreClickListener != null) {
                    moreClickListener.onTaskMoreClick(task, v);
                }
            });
        }
    }
}
