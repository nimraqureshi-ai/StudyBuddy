package com.example.studybudy.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.studybudy.fragment.CoursesFragment;
import com.example.studybudy.fragment.GroupsFragment;
import com.example.studybudy.fragment.NotesFragment;
import com.example.studybudy.fragment.TasksFragment;

/**
 * ViewPager2 adapter providing the four module Fragments: Courses, Tasks, Notes, and Groups.
 */
public class DashboardPagerAdapter extends FragmentStateAdapter {

    public static final int TAB_COURSES = 0;
    public static final int TAB_TASKS = 1;
    public static final int TAB_NOTES = 2;
    public static final int TAB_GROUPS = 3;
    public static final int TAB_COUNT = 4;

    public DashboardPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case TAB_TASKS:
                return new TasksFragment();
            case TAB_NOTES:
                return new NotesFragment();
            case TAB_GROUPS:
                return new GroupsFragment();
            case TAB_COURSES:
            default:
                return new CoursesFragment();
        }
    }

    @Override
    public int getItemCount() {
        return TAB_COUNT;
    }
}
