package com.tasky.controller;

import com.tasky.dto.TaskDto;
import com.tasky.entity.Task;
import com.tasky.service.TaskService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for task operations
 */
@RestController
@RequestMapping("/tasks")
@CrossOrigin(origins = "http://localhost:4200")
public class TaskController {
    
    private static final Logger logger = LoggerFactory.getLogger(TaskController.class);
    
    @Autowired
    private TaskService taskService;
    
    /**
     * Get all tasks for the authenticated user
     * @return ResponseEntity with list of tasks
     */
    @GetMapping
    public ResponseEntity<?> getAllTasks() {
        try {
            Long userId = getCurrentUserId();
            logger.debug("Getting all tasks for user ID: {}", userId);
            
            List<TaskDto> tasks = taskService.getAllTasksByUserId(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("tasks", tasks);
            response.put("count", tasks.size());
            
            logger.debug("Retrieved {} tasks for user ID: {}", tasks.size(), userId);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting tasks: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to retrieve tasks");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    /**
     * Get task by ID
     * @param id the task ID
     * @return ResponseEntity with task data
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getTaskById(@PathVariable Long id) {
        try {
            Long userId = getCurrentUserId();
            logger.debug("Getting task ID: {} for user ID: {}", id, userId);
            
            TaskDto task = taskService.getTaskByIdAndUserId(id, userId);
            
            logger.debug("Retrieved task ID: {} for user ID: {}", id, userId);
            return ResponseEntity.ok(task);
            
        } catch (IllegalArgumentException e) {
            logger.error("Error getting task: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            logger.error("Unexpected error getting task: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to retrieve task");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    /**
     * Create a new task
     * @param taskDto the task data
     * @return ResponseEntity with created task
     */
    @PostMapping
    public ResponseEntity<?> createTask(@Valid @RequestBody TaskDto taskDto) {
        try {
            Long userId = getCurrentUserId();
            logger.info("Creating new task for user ID: {}", userId);
            
            TaskDto createdTask = taskService.createTask(taskDto, userId);
            
            logger.info("Task created successfully with ID: {} for user ID: {}", createdTask.getId(), userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
            
        } catch (IllegalArgumentException e) {
            logger.error("Error creating task: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            logger.error("Unexpected error creating task: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to create task");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    /**
     * Update an existing task
     * @param id the task ID
     * @param taskDto the updated task data
     * @return ResponseEntity with updated task
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTask(@PathVariable Long id, @Valid @RequestBody TaskDto taskDto) {
        try {
            Long userId = getCurrentUserId();
            logger.info("Updating task ID: {} for user ID: {}", id, userId);
            
            TaskDto updatedTask = taskService.updateTask(id, taskDto, userId);
            
            logger.info("Task updated successfully with ID: {} for user ID: {}", id, userId);
            return ResponseEntity.ok(updatedTask);
            
        } catch (IllegalArgumentException e) {
            logger.error("Error updating task: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            logger.error("Unexpected error updating task: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update task");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    /**
     * Delete a task
     * @param id the task ID
     * @return ResponseEntity with success message
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable Long id) {
        try {
            Long userId = getCurrentUserId();
            logger.info("Deleting task ID: {} for user ID: {}", id, userId);
            
            taskService.deleteTask(id, userId);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Task deleted successfully");
            
            logger.info("Task deleted successfully with ID: {} for user ID: {}", id, userId);
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            logger.error("Error deleting task: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            logger.error("Unexpected error deleting task: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to delete task");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    /**
     * Get tasks by status
     * @param status the task status
     * @return ResponseEntity with list of tasks
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<?> getTasksByStatus(@PathVariable String status) {
        try {
            Long userId = getCurrentUserId();
            logger.debug("Getting tasks with status: {} for user ID: {}", status, userId);
            
            Task.TaskStatus taskStatus = Task.TaskStatus.valueOf(status.toUpperCase());
            List<TaskDto> tasks = taskService.getTasksByStatus(userId, taskStatus);
            
            Map<String, Object> response = new HashMap<>();
            response.put("tasks", tasks);
            response.put("count", tasks.size());
            response.put("status", status);
            
            logger.debug("Retrieved {} tasks with status: {} for user ID: {}", tasks.size(), status, userId);
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            logger.error("Error getting tasks by status: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Invalid status: " + status);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            logger.error("Unexpected error getting tasks by status: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to retrieve tasks by status");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    /**
     * Get task statistics for the authenticated user
     * @return ResponseEntity with task statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<?> getTaskStatistics() {
        try {
            Long userId = getCurrentUserId();
            logger.debug("Getting task statistics for user ID: {}", userId);
            
            Map<Task.TaskStatus, Long> statistics = taskService.getTaskStatistics(userId);
            
            logger.debug("Retrieved task statistics for user ID: {}", userId);
            return ResponseEntity.ok(statistics);
            
        } catch (Exception e) {
            logger.error("Error getting task statistics: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to retrieve task statistics");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    /**
     * Get the current authenticated user's ID
     * @return the user ID
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof com.tasky.entity.User) {
            com.tasky.entity.User user = (com.tasky.entity.User) authentication.getPrincipal();
            return user.getId();
        }
        throw new IllegalStateException("No authenticated user found");
    }
}
