package com.example.studybudy.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studybudy.R;
import com.example.studybudy.databinding.ItemCourseBinding;
import com.example.studybudy.model.Course;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter displaying Course cards from item_course.xml.
 */
public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseViewHolder> {

    public interface OnCourseClickListener {
        void onCourseClick(Course course);
    }

    public interface OnCourseLongClickListener {
        void onCourseLongClick(Course course, View view);
    }

    public interface OnCourseMoreClickListener {
        void onCourseMoreClick(Course course, View anchorView);
    }

    private final List<Course> courses = new ArrayList<>();
    private final OnCourseClickListener clickListener;
    private OnCourseLongClickListener longClickListener;
    private OnCourseMoreClickListener moreClickListener;

    public CourseAdapter(List<Course> initialCourses, OnCourseClickListener clickListener) {
        if (initialCourses != null) {
            courses.addAll(initialCourses);
        }
        this.clickListener = clickListener;
    }

    public void setOnCourseLongClickListener(OnCourseLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
    }

    public void setOnCourseMoreClickListener(OnCourseMoreClickListener moreClickListener) {
        this.moreClickListener = moreClickListener;
    }

    public void updateData(List<Course> newCourses) {
        courses.clear();
        if (newCourses != null) {
            courses.addAll(newCourses);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCourseBinding binding = ItemCourseBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new CourseViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        holder.bind(courses.get(position));
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    public class CourseViewHolder extends RecyclerView.ViewHolder {
        private final ItemCourseBinding binding;

        CourseViewHolder(ItemCourseBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Course course) {
            Context ctx = binding.getRoot().getContext();
            binding.tvCourseName.setText(course.getName());
            binding.tvCourseCode.setText(course.getCode());
            binding.tvInstructor.setText(course.getInstructor());
            binding.tvCredits.setText(ctx.getResources().getQuantityString(
                    R.plurals.credits_count,
                    course.getCredits(),
                    course.getCredits()
            ));
            binding.pbCourseProgress.setProgress(course.getProgress());

            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onCourseClick(course);
                }
            });

            binding.getRoot().setOnLongClickListener(v -> {
                if (longClickListener != null) {
                    longClickListener.onCourseLongClick(course, v);
                    return true;
                }
                return false;
            });

            binding.btnMore.setOnClickListener(v -> {
                if (moreClickListener != null) {
                    moreClickListener.onCourseMoreClick(course, v);
                }
            });
        }
    }
}
