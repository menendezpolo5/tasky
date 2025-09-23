package com.tasky.service;

import com.tasky.dto.TaskDto;
import com.tasky.entity.Task;
import com.tasky.entity.User;
import com.tasky.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for task-related operations
 */
@Service
@Transactional
public class TaskService {
    
    private static final Logger logger = LoggerFactory.getLogger(TaskService.class);
    
    @Autowired
    private TaskRepository taskRepository;
    
    @Autowired
    private UserService userService;
    
    /**
     * Create a new task
     * @param taskDto the task data
     * @param userId the ID of the user creating the task
     * @return the created task as DTO
     */
    public TaskDto createTask(TaskDto taskDto, Long userId) {
        logger.info("Creating new task for user ID: {}", userId);
        
        User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        Task task = new Task();
        task.setTitle(taskDto.getTitle());
        task.setDescription(taskDto.getDescription());
        task.setStatus(taskDto.getStatus() != null ? taskDto.getStatus() : Task.TaskStatus.PENDING);
        task.setAssignedUser(user);
        
        Task savedTask = taskRepository.save(task);
        logger.info("Task created successfully with ID: {}", savedTask.getId());
        
        return convertToDto(savedTask);
    }
    
    /**
     * Get all tasks for a specific user
     * @param userId the user ID
     * @return list of tasks as DTOs
     */
    @Transactional(readOnly = true)
    public List<TaskDto> getAllTasksByUserId(Long userId) {
        logger.debug("Getting all tasks for user ID: {}", userId);
        
        User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        List<Task> tasks = taskRepository.findByAssignedUserOrderByCreatedAtDesc(user);
        logger.debug("Found {} tasks for user ID: {}", tasks.size(), userId);
        
        return tasks.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Get task by ID and user ID
     * @param taskId the task ID
     * @param userId the user ID
     * @return the task as DTO
     */
    @Transactional(readOnly = true)
    public TaskDto getTaskByIdAndUserId(Long taskId, Long userId) {
        logger.debug("Getting task ID: {} for user ID: {}", taskId, userId);
        
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with ID: " + taskId));
        
        if (!task.getAssignedUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Task does not belong to user with ID: " + userId);
        }
        
        return convertToDto(task);
    }
    
    /**
     * Update a task
     * @param taskId the task ID
     * @param taskDto the updated task data
     * @param userId the user ID
     * @return the updated task as DTO
     */
    public TaskDto updateTask(Long taskId, TaskDto taskDto, Long userId) {
        logger.info("Updating task ID: {} for user ID: {}", taskId, userId);
        
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with ID: " + taskId));
        
        if (!task.getAssignedUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Task does not belong to user with ID: " + userId);
        }
        
        task.setTitle(taskDto.getTitle());
        task.setDescription(taskDto.getDescription());
        task.setStatus(taskDto.getStatus());
        
        Task updatedTask = taskRepository.save(task);
        logger.info("Task updated successfully with ID: {}", updatedTask.getId());
        
        return convertToDto(updatedTask);
    }
    
    /**
     * Delete a task
     * @param taskId the task ID
     * @param userId the user ID
     */
    public void deleteTask(Long taskId, Long userId) {
        logger.info("Deleting task ID: {} for user ID: {}", taskId, userId);
        
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with ID: " + taskId));
        
        if (!task.getAssignedUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Task does not belong to user with ID: " + userId);
        }
        
        taskRepository.delete(task);
        logger.info("Task deleted successfully with ID: {}", taskId);
    }
    
    /**
     * Get tasks by status for a specific user
     * @param userId the user ID
     * @param status the task status
     * @return list of tasks as DTOs
     */
    @Transactional(readOnly = true)
    public List<TaskDto> getTasksByStatus(Long userId, Task.TaskStatus status) {
        logger.debug("Getting tasks with status: {} for user ID: {}", status, userId);
        
        User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        List<Task> tasks = taskRepository.findByAssignedUserAndStatus(user, status);
        logger.debug("Found {} tasks with status: {} for user ID: {}", tasks.size(), status, userId);
        
        return tasks.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Get task statistics for a user
     * @param userId the user ID
     * @return map of task counts by status
     */
    @Transactional(readOnly = true)
    public java.util.Map<Task.TaskStatus, Long> getTaskStatistics(Long userId) {
        logger.debug("Getting task statistics for user ID: {}", userId);
        
        User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        java.util.Map<Task.TaskStatus, Long> statistics = new java.util.HashMap<>();
        for (Task.TaskStatus status : Task.TaskStatus.values()) {
            long count = taskRepository.countByAssignedUserAndStatus(user, status);
            statistics.put(status, count);
        }
        
        logger.debug("Task statistics for user ID: {} - {}", userId, statistics);
        return statistics;
    }
    
    /**
     * Convert Task entity to TaskDto
     * @param task the task entity
     * @return the task DTO
     */
    private TaskDto convertToDto(Task task) {
        TaskDto dto = new TaskDto();
        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setStatus(task.getStatus());
        dto.setCreatedAt(task.getCreatedAt());
        dto.setUpdatedAt(task.getUpdatedAt());
        dto.setAssignedUserId(task.getAssignedUser().getId());
        dto.setAssignedUsername(task.getAssignedUser().getUsername());
        return dto;
    }
}
