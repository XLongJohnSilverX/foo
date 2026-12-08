package com.jasondellapenna.capstone;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "item_type", discriminatorType = DiscriminatorType.STRING)
public abstract class WorkItem {

    @Id
    @GeneratedValue
    private Long id;

    private String title;

    private String description;

    private LocalDateTime createdAt;

    private LocalDateTime dueAt;

    private LocalDateTime updatedAt;

    @ManyToOne
    @JoinColumn(name = "reporter_id")
    private User reporter;

    @ManyToOne
    @JoinColumn(name = "assignee_id")
    private User assignee;

    @Enumerated(EnumType.STRING)
    private WorkItemStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    public WorkItem(String title, String description, LocalDateTime now, LocalDateTime dueAt, LocalDateTime now1, User currentUser, User assignee, WorkItemStatus status) {
        this.title = title;
        this.description = description;
        this.createdAt = now;
        this.dueAt = dueAt;
        this.updatedAt = now;
        this.reporter = currentUser;
        this.assignee = assignee;
        this.status = status;
    }

    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public User getAssignee() {
        return assignee;
    }

    public void setAssignee(User assignee) {
        this.assignee = assignee;
    }

    public User getReporter() {
        return reporter;
    }

    public void setReporter(User reporter) {
        this.reporter = reporter;
    }

    public WorkItem() {
    }

    public WorkItem(String title, String description, LocalDateTime createdAt, LocalDateTime dueAt, LocalDateTime updatedAt, User reporter, User assignee, WorkItemStatus status, Project project) {
        this.title = title;
        this.description = description;
        this.createdAt = createdAt;
        this.dueAt = dueAt;
        this.updatedAt = updatedAt;
        this.reporter = reporter;
        this.assignee = assignee;
        this.status = status;
        this.project = project;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getDueAt() {
        return dueAt;
    }

    public void setDueAt(LocalDateTime dueAt) {
        this.dueAt = dueAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public abstract String getItemType();

    public WorkItemStatus getStatus() {
        return status;
    }

    public void setStatus(WorkItemStatus status) {
        this.status = status;
    }
}
