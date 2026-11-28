package com.ashish.task_workflow_api.repository;

import com.ashish.task_workflow_api.entity.Task;
import com.ashish.task_workflow_api.entity.TaskPriority;
import com.ashish.task_workflow_api.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByStatus(TaskStatus status);

    List<Task> findByPriority(TaskPriority priority);

    List<Task> findByAssigneeIgnoreCase(String assignee);

    List<Task> findByStatusAndPriority(TaskStatus status, TaskPriority priority);
}