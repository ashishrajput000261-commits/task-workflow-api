package com.ashish.task_workflow_api.service;

import com.ashish.task_workflow_api.dto.TaskRequestDto;
import com.ashish.task_workflow_api.dto.TaskResponseDto;
import com.ashish.task_workflow_api.entity.Task;
import com.ashish.task_workflow_api.entity.TaskPriority;
import com.ashish.task_workflow_api.entity.TaskStatus;
import com.ashish.task_workflow_api.exception.InvalidStatusTransitionException;
import com.ashish.task_workflow_api.exception.ResourceNotFoundException;
import com.ashish.task_workflow_api.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public TaskResponseDto createTask(TaskRequestDto request) {
        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus() != null ? request.getStatus() : TaskStatus.TODO);
        task.setPriority(request.getPriority() != null ? request.getPriority() : TaskPriority.MEDIUM);
        task.setAssignee(request.getAssignee());

        Task savedTask = taskRepository.save(task);
        return TaskResponseDto.fromEntity(savedTask);
    }

    public List<TaskResponseDto> getAllTasks(TaskStatus status, TaskPriority priority, String assignee) {
        List<Task> tasks;

        if (status != null && priority != null) {
            tasks = taskRepository.findByStatusAndPriority(status, priority);
        } else if (status != null) {
            tasks = taskRepository.findByStatus(status);
        } else if (priority != null) {
            tasks = taskRepository.findByPriority(priority);
        } else if (assignee != null && !assignee.isBlank()) {
            tasks = taskRepository.findByAssigneeIgnoreCase(assignee);
        } else {
            tasks = taskRepository.findAll();
        }

        return tasks.stream()
                .map(TaskResponseDto::fromEntity)
                .toList();
    }

    public TaskResponseDto getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return TaskResponseDto.fromEntity(task);
    }

    public TaskResponseDto updateTask(Long id, TaskRequestDto request) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }
        task.setAssignee(request.getAssignee());

        if (request.getStatus() != null && request.getStatus() != task.getStatus()) {
            validateStatusTransition(task.getStatus(), request.getStatus());
            task.setStatus(request.getStatus());
        }

        Task updatedTask = taskRepository.save(task);
        return TaskResponseDto.fromEntity(updatedTask);
    }

    public TaskResponseDto updateTaskStatus(Long id, TaskStatus newStatus) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        if (task.getStatus() != newStatus) {
            validateStatusTransition(task.getStatus(), newStatus);
            task.setStatus(newStatus);
        }

        Task updatedTask = taskRepository.save(task);
        return TaskResponseDto.fromEntity(updatedTask);
    }

    public void deleteTask(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        taskRepository.delete(task);
    }

    private void validateStatusTransition(TaskStatus current, TaskStatus target) {
        boolean allowed = switch (current) {
            case TODO -> target == TaskStatus.IN_PROGRESS || target == TaskStatus.BLOCKED;
            case IN_PROGRESS -> target == TaskStatus.BLOCKED || target == TaskStatus.DONE || target == TaskStatus.TODO;
            case BLOCKED -> target == TaskStatus.IN_PROGRESS || target == TaskStatus.TODO;
            case DONE -> target == TaskStatus.IN_PROGRESS;
        };

        if (!allowed) {
            throw new InvalidStatusTransitionException(
                    "Invalid workflow transition from " + current + " to " + target
            );
        }
    }
}