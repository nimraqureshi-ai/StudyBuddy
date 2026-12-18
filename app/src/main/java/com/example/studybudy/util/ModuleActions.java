package com.example.studybudy.util;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.Toast;

import com.example.studybudy.AddEditCourseActivity;
import com.example.studybudy.AddEditTaskActivity;
import com.example.studybudy.CourseDetailActivity;
import com.example.studybudy.GroupChatActivity;
import com.example.studybudy.GroupDetailActivity;
import com.example.studybudy.LoginActivity;
import com.example.studybudy.NoteEditorActivity;
import com.example.studybudy.R;
import com.example.studybudy.TaskDetailActivity;
import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.model.Course;
import com.example.studybudy.model.Group;
import com.example.studybudy.model.Note;
import com.example.studybudy.model.Task;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

/**
 * Shared handlers for item PopupMenus, delete confirmation AlertDialogs, sharing,
 * duplication, and logout across list Activities and tab Fragments.
 */
public final class ModuleActions {

    private ModuleActions() {
    }

    public static void showCoursePopup(Context ctx, View anchor, Course course, Runnable onDataChanged) {
        PopupMenu popup = new PopupMenu(ctx, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_popup_course, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> handleCoursePopupItem(ctx, item, course, onDataChanged));
        popup.show();
    }

    private static boolean handleCoursePopupItem(Context ctx, MenuItem item, Course course, Runnable onDataChanged) {
        int id = item.getItemId();
        if (id == R.id.popup_course_details) {
            Intent intent = new Intent(ctx, CourseDetailActivity.class);
            intent.putExtra("COURSE_ID", course.getId());
            ctx.startActivity(intent);
            return true;
        } else if (id == R.id.popup_course_edit) {
            openEditCourse(ctx, course.getId());
            return true;
        } else if (id == R.id.popup_course_share) {
            shareText(ctx, course.getName() + " (" + course.getCode() + ") - " + course.getInstructor());
            return true;
        } else if (id == R.id.popup_course_duplicate) {
            Course copy = new Course(
                    UUID.randomUUID().toString(),
                    course.getName() + " " + ctx.getString(R.string.copy_suffix),
                    course.getCode(),
                    course.getInstructor(),
                    course.getCredits(),
                    course.getSemester(),
                    course.getProgress()
            );
            DatabaseHelper.getInstance(ctx).insertCourse(copy);
            Toast.makeText(ctx, R.string.msg_course_duplicated, Toast.LENGTH_SHORT).show();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
            return true;
        } else if (id == R.id.popup_course_delete) {
            confirmDeleteCourse(ctx, course.getId(), onDataChanged);
            return true;
        }
        return false;
    }

    public static void openEditCourse(Context ctx, String courseId) {
        Intent intent = new Intent(ctx, AddEditCourseActivity.class);
        intent.putExtra("COURSE_ID", courseId);
        ctx.startActivity(intent);
    }

    public static void confirmDeleteCourse(Context ctx, String courseId, Runnable onDeleted) {
        new MaterialAlertDialogBuilder(ctx)
                .setTitle(R.string.delete_course)
                .setMessage(R.string.delete_course_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    DatabaseHelper.getInstance(ctx).deleteCourse(courseId);
                    Toast.makeText(ctx, R.string.msg_course_deleted, Toast.LENGTH_SHORT).show();
                    if (onDeleted != null) {
                        onDeleted.run();
                    }
                })
                .show();
    }

    public static void showTaskPopup(Context ctx, View anchor, Task task, Runnable onDataChanged) {
        PopupMenu popup = new PopupMenu(ctx, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_popup_task, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> handleTaskPopupItem(ctx, item, task, onDataChanged));
        popup.show();
    }

    private static boolean handleTaskPopupItem(Context ctx, MenuItem item, Task task, Runnable onDataChanged) {
        int id = item.getItemId();
        if (id == R.id.popup_task_details) {
            Intent intent = new Intent(ctx, TaskDetailActivity.class);
            intent.putExtra("TASK_ID", task.getId());
            ctx.startActivity(intent);
            return true;
        } else if (id == R.id.popup_task_edit) {
            openEditTask(ctx, task.getId());
            return true;
        } else if (id == R.id.popup_task_reminder) {
            boolean newState = !task.hasReminder();
            task.setHasReminder(newState);
            DatabaseHelper.getInstance(ctx).updateTask(task);
            Toast.makeText(ctx, newState ? R.string.msg_reminder_on : R.string.msg_reminder_off, Toast.LENGTH_SHORT).show();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
            return true;
        } else if (id == R.id.popup_task_share) {
            String due = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(new Date(task.getDueDate()));
            shareText(ctx, task.getTitle() + " (Due: " + due + ")\n" + task.getDescription());
            return true;
        } else if (id == R.id.popup_task_duplicate) {
            Task copy = new Task(
                    UUID.randomUUID().toString(),
                    task.getTitle() + " " + ctx.getString(R.string.copy_suffix),
                    task.getDescription(),
                    task.getCourseId(),
                    task.getDueDate(),
                    task.getPriority(),
                    false,
                    task.hasReminder()
            );
            DatabaseHelper.getInstance(ctx).insertTask(copy);
            Toast.makeText(ctx, R.string.msg_task_duplicated, Toast.LENGTH_SHORT).show();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
            return true;
        } else if (id == R.id.popup_task_delete) {
            confirmDeleteTask(ctx, task.getId(), onDataChanged);
            return true;
        }
        return false;
    }

    public static void openEditTask(Context ctx, String taskId) {
        Intent intent = new Intent(ctx, AddEditTaskActivity.class);
        intent.putExtra("TASK_ID", taskId);
        ctx.startActivity(intent);
    }

    public static void confirmDeleteTask(Context ctx, String taskId, Runnable onDeleted) {
        new MaterialAlertDialogBuilder(ctx)
                .setTitle(R.string.delete_task)
                .setMessage(R.string.delete_task_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    DatabaseHelper.getInstance(ctx).deleteTask(taskId);
                    Toast.makeText(ctx, R.string.msg_task_deleted, Toast.LENGTH_SHORT).show();
                    if (onDeleted != null) {
                        onDeleted.run();
                    }
                })
                .show();
    }

    public static void showNotePopup(Context ctx, View anchor, Note note, Runnable onDataChanged) {
        PopupMenu popup = new PopupMenu(ctx, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_popup_note, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> handleNotePopupItem(ctx, item, note, onDataChanged));
        popup.show();
    }

    private static boolean handleNotePopupItem(Context ctx, MenuItem item, Note note, Runnable onDataChanged) {
        int id = item.getItemId();
        if (id == R.id.popup_note_edit) {
            openEditNote(ctx, note.getId());
            return true;
        } else if (id == R.id.popup_note_share) {
            shareText(ctx, note.getTitle() + "\n\n" + note.getContent());
            return true;
        } else if (id == R.id.popup_note_duplicate) {
            Note copy = new Note(
                    UUID.randomUUID().toString(),
                    note.getTitle() + " " + ctx.getString(R.string.copy_suffix),
                    note.getContent(),
                    note.getCourseId(),
                    System.currentTimeMillis(),
                    note.getColor()
            );
            DatabaseHelper.getInstance(ctx).insertNote(copy);
            Toast.makeText(ctx, R.string.msg_note_duplicated, Toast.LENGTH_SHORT).show();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
            return true;
        } else if (id == R.id.popup_note_delete) {
            confirmDeleteNote(ctx, note.getId(), onDataChanged);
            return true;
        }
        return false;
    }

    public static void openEditNote(Context ctx, String noteId) {
        Intent intent = new Intent(ctx, NoteEditorActivity.class);
        intent.putExtra("NOTE_ID", noteId);
        ctx.startActivity(intent);
    }

    public static void confirmDeleteNote(Context ctx, String noteId, Runnable onDeleted) {
        new MaterialAlertDialogBuilder(ctx)
                .setTitle(R.string.delete_note)
                .setMessage(R.string.delete_note_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    DatabaseHelper.getInstance(ctx).deleteNote(noteId);
                    Toast.makeText(ctx, R.string.msg_note_deleted, Toast.LENGTH_SHORT).show();
                    if (onDeleted != null) {
                        onDeleted.run();
                    }
                })
                .show();
    }

    public static void showGroupPopup(Context ctx, View anchor, Group group, Runnable onDataChanged) {
        PopupMenu popup = new PopupMenu(ctx, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_popup_group, popup.getMenu());
        MenuItem toggleItem = popup.getMenu().findItem(R.id.popup_group_toggle_join);
        if (toggleItem != null) {
            toggleItem.setTitle(group.isJoined() ? R.string.leave_group : R.string.join);
        }
        popup.setOnMenuItemClickListener(item -> handleGroupPopupItem(ctx, item, group, onDataChanged));
        popup.show();
    }

    private static boolean handleGroupPopupItem(Context ctx, MenuItem item, Group group, Runnable onDataChanged) {
        int id = item.getItemId();
        if (id == R.id.popup_group_details) {
            Intent intent = new Intent(ctx, GroupDetailActivity.class);
            intent.putExtra("GROUP_ID", group.getId());
            ctx.startActivity(intent);
            return true;
        } else if (id == R.id.popup_group_toggle_join) {
            boolean joinNow = !group.isJoined();
            DatabaseHelper.getInstance(ctx).setGroupJoined(group.getId(), joinNow);
            String msg = ctx.getString(joinNow ? R.string.msg_group_joined : R.string.msg_group_left, group.getName());
            Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
            return true;
        } else if (id == R.id.popup_group_chat) {
            Intent intent = new Intent(ctx, GroupChatActivity.class);
            intent.putExtra("GROUP_ID", group.getId());
            ctx.startActivity(intent);
            return true;
        } else if (id == R.id.popup_group_share) {
            shareText(ctx, group.getName() + " - " + group.getDescription());
            return true;
        }
        return false;
    }

    public static void shareText(Context ctx, String text) {
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/plain");
        sendIntent.putExtra(Intent.EXTRA_TEXT, text);
        ctx.startActivity(Intent.createChooser(sendIntent, ctx.getString(R.string.share_via)));
    }

    public static void confirmLogout(Activity activity) {
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.logout, (dialog, which) -> performLogout(activity))
                .show();
    }

    public static void performLogout(Activity activity) {
        SharedPreferences prefs = activity.getSharedPreferences("studybudy_prefs", Context.MODE_PRIVATE);
        prefs.edit().putBoolean("is_logged_in", false).apply();

        Intent intent = new Intent(activity, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        ActivityTransitions.startActivityWithFade(activity, intent);
        activity.finish();
    }
}
