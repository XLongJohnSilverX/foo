package com.jasondellapenna.capstone;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("TASK")
public class Task extends WorkItem {

    public Task() {
        super();
    }

    public Task(String title, String description, LocalDateTime createdAt, LocalDateTime dueAt, LocalDateTime updatedAt, User reporter, User assignee, WorkItemStatus status, Project project) {
        super(title, description, createdAt, dueAt, updatedAt, reporter, assignee, status, project);
    }

    @Override
    public String getItemType() {
        return "TASK";
    }
}
