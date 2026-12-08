package com.jasondellapenna.capstone;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkItemRepository extends JpaRepository<WorkItem, Long> {
    List<WorkItem> findByReporterOrAssigneeOrderByDueAtAsc(User reporter, User assignee);
    List<WorkItem> findByProjectOrderByDueAtAsc(Project project);
    List<WorkItem> findAllByOrderByDueAtAsc();

    List<WorkItem> findByProject(Project project);
}