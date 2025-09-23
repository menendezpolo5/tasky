package com.tasky;

import com.tasky.dto.TaskDto;
import com.tasky.dto.UserLoginDto;
import com.tasky.dto.UserRegistrationDto;
import com.tasky.entity.Task;
import com.tasky.entity.User;
import com.tasky.entity.Task.TaskStatus;

import java.time.LocalDateTime;

/**
 * Factory class for creating test data
 */
public class TestDataFactory {
    
    /**
     * Create a test user registration DTO
     * @return UserRegistrationDto with test data
     */
    public static UserRegistrationDto createUserRegistrationDto() {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setUsername("testuser");
        dto.setEmail("test@example.com");
        dto.setPassword("password123");
        return dto;
    }
    
    /**
     * Create a test user registration DTO with custom data
     * @param username the username
     * @param email the email
     * @param password the password
     * @return UserRegistrationDto with custom data
     */
    public static UserRegistrationDto createUserRegistrationDto(String username, String email, String password) {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setUsername(username);
        dto.setEmail(email);
        dto.setPassword(password);
        return dto;
    }
    
    /**
     * Create a test user login DTO
     * @return UserLoginDto with test data
     */
    public static UserLoginDto createUserLoginDto() {
        UserLoginDto dto = new UserLoginDto();
        dto.setUsernameOrEmail("testuser");
        dto.setPassword("password123");
        return dto;
    }
    
    /**
     * Create a test user login DTO with custom data
     * @param usernameOrEmail the username or email
     * @param password the password
     * @return UserLoginDto with custom data
     */
    public static UserLoginDto createUserLoginDto(String usernameOrEmail, String password) {
        UserLoginDto dto = new UserLoginDto();
        dto.setUsernameOrEmail(usernameOrEmail);
        dto.setPassword(password);
        return dto;
    }
    
    /**
     * Create a test user entity
     * @return User entity with test data
     */
    public static User createUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword("$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi");
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        return user;
    }
    
    /**
     * Create a test user entity with custom data
     * @param id the user ID
     * @param username the username
     * @param email the email
     * @return User entity with custom data
     */
    public static User createUser(Long id, String username, String email) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword("$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi");
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        return user;
    }
    
    /**
     * Create a test task DTO
     * @return TaskDto with test data
     */
    public static TaskDto createTaskDto() {
        TaskDto dto = new TaskDto();
        dto.setTitle("Test Task");
        dto.setDescription("This is a test task");
        dto.setStatus(TaskStatus.PENDING);
        dto.setAssignedUserId(1L);
        return dto;
    }
    
    /**
     * Create a test task DTO with custom data
     * @param title the task title
     * @param description the task description
     * @param status the task status
     * @param assignedUserId the assigned user ID
     * @return TaskDto with custom data
     */
    public static TaskDto createTaskDto(String title, String description, TaskStatus status, Long assignedUserId) {
        TaskDto dto = new TaskDto();
        dto.setTitle(title);
        dto.setDescription(description);
        dto.setStatus(status);
        dto.setAssignedUserId(assignedUserId);
        return dto;
    }
    
    /**
     * Create a test task entity
     * @return Task entity with test data
     */
    public static Task createTask() {
        Task task = new Task();
        task.setId(1L);
        task.setTitle("Test Task");
        task.setDescription("This is a test task");
        task.setStatus(TaskStatus.PENDING);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        task.setAssignedUser(createUser());
        return task;
    }
    
    /**
     * Create a test task entity with custom data
     * @param id the task ID
     * @param title the task title
     * @param description the task description
     * @param status the task status
     * @param assignedUser the assigned user
     * @return Task entity with custom data
     */
    public static Task createTask(Long id, String title, String description, TaskStatus status, User assignedUser) {
        Task task = new Task();
        task.setId(id);
        task.setTitle(title);
        task.setDescription(description);
        task.setStatus(status);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        task.setAssignedUser(assignedUser);
        return task;
    }
}
