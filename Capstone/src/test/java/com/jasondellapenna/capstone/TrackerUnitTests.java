package com.jasondellapenna.capstone;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TrackerUnitTests {

    @Test
    void workItemReturnExpectedTypes() {
        WorkItem task = new Task();
        task.setTitle("Implement report view");

        WorkItem bug = new Bug();
        bug.setTitle("Fix project detail lookup");

        assertEquals("TASK", task.getItemType());
        assertEquals("Implement report view", task.getTitle());
        assertEquals("BUG", bug.getItemType());
        assertEquals("Fix project detail lookup", bug.getTitle());
    }

    @Test
    void projectDueBeforeStartThrowsException() {
        LocalDateTime projectStart = LocalDateTime.of(2026, 12, 10, 9, 0);

        Project project = new Project();
        project.setStartAt(projectStart);

        LocalDateTime invalidDueDate = projectStart.minusDays(1);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> project.setDueAt(invalidDueDate)
        );

    }


}