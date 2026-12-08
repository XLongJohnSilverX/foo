package com.jasondellapenna.capstone;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("BUG")
public class Bug extends WorkItem {

    public Bug() {
        super();
    }

    public Bug(String title, String description, LocalDateTime createdAt, LocalDateTime dueAt, LocalDateTime updatedAt, User reporter, User assignee, WorkItemStatus status, Project project) {
        super(title, description, createdAt, dueAt, updatedAt, reporter, assignee, status, project);
    }

    @Override
    public String getItemType() {
        return "BUG";
    }
}
