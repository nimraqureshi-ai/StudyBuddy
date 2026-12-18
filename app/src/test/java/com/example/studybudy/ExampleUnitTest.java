package com.example.studybudy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.studybudy.model.Course;
import com.example.studybudy.model.Group;
import com.example.studybudy.model.Note;
import com.example.studybudy.model.Priority;
import com.example.studybudy.model.Task;
import com.example.studybudy.util.UserProfile;

import org.junit.Test;

/**
 * Local unit tests verifying StudyBudy models and profile helpers in Java.
 */
public class ExampleUnitTest {
    @Test
    public void addition_isCorrect() {
        assertEquals(4, 2 + 2);
    }

    @Test
    public void userProfile_initialsAndFirstName_work() {
        UserProfile profile = new UserProfile("John Doe", "johndoe@example.com", "+1 234");
        assertEquals("JD", profile.getInitials());
        assertEquals("John", profile.getFirstName());
        assertEquals("?", UserProfile.computeInitials("   "));
        assertEquals("A", UserProfile.computeInitials("Alice"));
    }

    @Test
    public void models_preserveDefaultsAndFields() {
        Course course = new Course("1", "Mobile Development", "CS401", "Dr. Smith", 3, "Fall 2024");
        assertEquals(0, course.getProgress());
        assertEquals("CS401", course.getCode());

        Task task = new Task("1", "Submit Project Proposal", "Draft", "1", 1000L, Priority.HIGH);
        assertFalse(task.isDone());
        assertFalse(task.hasReminder());
        task.setDone(true);
        assertTrue(task.isDone());

        Note note = new Note("1", "SQL Joins", "Inner join", "2", 2000L, 0xFFD97706);
        assertEquals("SQL Joins", note.getTitle());

        Group group = new Group("1", "Android Study Group", "UI", 12, false, true);
        assertTrue(group.isJoined());
        assertFalse(group.isPrivate());
    }
}
