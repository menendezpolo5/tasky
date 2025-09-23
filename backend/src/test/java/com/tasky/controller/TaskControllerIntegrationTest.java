package com.tasky.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tasky.dto.TaskDto;
import com.tasky.dto.UserLoginDto;
import com.tasky.entity.Task;
import com.tasky.entity.User;
import com.tasky.entity.Task.TaskStatus;
import com.tasky.repository.TaskRepository;
import com.tasky.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.tasky.TestDataFactory.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for TaskController with real database
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("TaskController Integration Tests")
class TaskControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TaskRepository taskRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private User testUser;
    private Task testTask;
    private TaskDto testTaskDto;
    private String authToken;
    
    @BeforeEach
    void setUp() throws Exception {
        // Clear database before each test
        taskRepository.deleteAll();
        userRepository.deleteAll();
        
        // Create test user
        testUser = createUser();
        testUser.setPassword(passwordEncoder.encode("password123"));
        testUser = userRepository.save(testUser);
        
        // Create test task
        testTask = createTask();
        testTask.setAssignedUser(testUser);
        testTask = taskRepository.save(testTask);
        
        testTaskDto = createTaskDto();
        
        // Get authentication token
        authToken = getAuthToken();
    }
    
    private String getAuthToken() throws Exception {
        UserLoginDto loginDto = createUserLoginDto();
        
        MvcResult result = mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginDto)))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        return objectMapper.readTree(response).get("token").asText();
    }
    
    @Test
    @DisplayName("Should get all tasks successfully")
    void shouldGetAllTasksSuccessfully() throws Exception {
        // When & Then
        mockMvc.perform(get("/tasks")
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks").isArray())
                .andExpect(jsonPath("$.tasks[0].title").value("Test Task"))
                .andExpect(jsonPath("$.tasks[0].status").value("PENDING"))
                .andExpect(jsonPath("$.count").value(1));
    }
    
    @Test
    @DisplayName("Should get task by ID successfully")
    void shouldGetTaskByIdSuccessfully() throws Exception {
        // When & Then
        mockMvc.perform(get("/tasks/" + testTask.getId())
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Task"))
                .andExpect(jsonPath("$.description").value("This is a test task"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.assignedUserId").value(testUser.getId()));
    }
    
    @Test
    @DisplayName("Should return not found for non-existent task")
    void shouldReturnNotFoundForNonExistentTask() throws Exception {
        // When & Then
        mockMvc.perform(get("/tasks/999")
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Task not found with ID: 999"));
    }
    
    @Test
    @DisplayName("Should create task successfully")
    void shouldCreateTaskSuccessfully() throws Exception {
        // Given
        TaskDto newTaskDto = createTaskDto("New Task", "New task description", TaskStatus.IN_PROGRESS, testUser.getId());
        
        // When & Then
        mockMvc.perform(post("/tasks")
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newTaskDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("New Task"))
                .andExpect(jsonPath("$.description").value("New task description"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.assignedUserId").value(testUser.getId()));
        
        // Verify task was saved to database
        List<Task> tasks = taskRepository.findByAssignedUser(testUser);
        assertThat(tasks).hasSize(2);
        assertThat(tasks.stream().anyMatch(t -> t.getTitle().equals("New Task"))).isTrue();
    }
    
    @Test
    @DisplayName("Should return bad request for invalid task data")
    void shouldReturnBadRequestForInvalidTaskData() throws Exception {
        // Given
        TaskDto invalidDto = new TaskDto();
        invalidDto.setTitle(""); // Invalid: empty title
        invalidDto.setStatus(TaskStatus.PENDING);
        invalidDto.setAssignedUserId(testUser.getId());
        
        // When & Then
        mockMvc.perform(post("/tasks")
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());
        
        // Verify no new task was created
        assertThat(taskRepository.findByAssignedUser(testUser)).hasSize(1);
    }
    
    @Test
    @DisplayName("Should update task successfully")
    void shouldUpdateTaskSuccessfully() throws Exception {
        // Given
        TaskDto updateDto = createTaskDto("Updated Task", "Updated description", TaskStatus.IN_PROGRESS, testUser.getId());
        
        // When & Then
        mockMvc.perform(put("/tasks/" + testTask.getId())
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Task"))
                .andExpect(jsonPath("$.description").value("Updated description"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        
        // Verify task was updated in database
        Task updatedTask = taskRepository.findById(testTask.getId()).orElseThrow();
        assertThat(updatedTask.getTitle()).isEqualTo("Updated Task");
        assertThat(updatedTask.getDescription()).isEqualTo("Updated description");
        assertThat(updatedTask.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
    }
    
    @Test
    @DisplayName("Should return bad request when updating non-existent task")
    void shouldReturnBadRequestWhenUpdatingNonExistentTask() throws Exception {
        // Given
        TaskDto updateDto = createTaskDto("Updated Task", "Updated description", TaskStatus.IN_PROGRESS, testUser.getId());
        
        // When & Then
        mockMvc.perform(put("/tasks/999")
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Task not found with ID: 999"));
    }
    
    @Test
    @DisplayName("Should delete task successfully")
    void shouldDeleteTaskSuccessfully() throws Exception {
        // When & Then
        mockMvc.perform(delete("/tasks/" + testTask.getId())
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Task deleted successfully"));
        
        // Verify task was deleted from database
        assertThat(taskRepository.findById(testTask.getId())).isEmpty();
    }
    
    @Test
    @DisplayName("Should return not found when deleting non-existent task")
    void shouldReturnNotFoundWhenDeletingNonExistentTask() throws Exception {
        // When & Then
        mockMvc.perform(delete("/tasks/999")
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Task not found with ID: 999"));
    }
    
    @Test
    @DisplayName("Should get tasks by status successfully")
    void shouldGetTasksByStatusSuccessfully() throws Exception {
        // Given
        Task completedTask = createTask(null, "Completed Task", "Completed description", TaskStatus.COMPLETED, testUser);
        taskRepository.save(completedTask);
        
        // When & Then
        mockMvc.perform(get("/tasks/status/PENDING")
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks").isArray())
                .andExpect(jsonPath("$.tasks[0].status").value("PENDING"))
                .andExpect(jsonPath("$.count").value(1));
        
        mockMvc.perform(get("/tasks/status/COMPLETED")
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks").isArray())
                .andExpect(jsonPath("$.tasks[0].status").value("COMPLETED"))
                .andExpect(jsonPath("$.count").value(1));
    }
    
    @Test
    @DisplayName("Should return bad request for invalid status")
    void shouldReturnBadRequestForInvalidStatus() throws Exception {
        // When & Then
        mockMvc.perform(get("/tasks/status/INVALID")
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid status: INVALID"));
    }
    
    @Test
    @DisplayName("Should get task statistics successfully")
    void shouldGetTaskStatisticsSuccessfully() throws Exception {
        // Given
        Task completedTask = createTask(null, "Completed Task", "Completed description", TaskStatus.COMPLETED, testUser);
        Task inProgressTask = createTask(null, "In Progress Task", "In progress description", TaskStatus.IN_PROGRESS, testUser);
        taskRepository.save(completedTask);
        taskRepository.save(inProgressTask);
        
        // When & Then
        mockMvc.perform(get("/tasks/statistics")
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.PENDING").value(1))
                .andExpect(jsonPath("$.IN_PROGRESS").value(1))
                .andExpect(jsonPath("$.COMPLETED").value(1))
                .andExpect(jsonPath("$.CANCELLED").value(0));
    }
    
    @Test
    @DisplayName("Should return unauthorized without authentication token")
    void shouldReturnUnauthorizedWithoutAuthenticationToken() throws Exception {
        // When & Then
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isUnauthorized());
        
        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testTaskDto)))
                .andExpect(status().isUnauthorized());
        
        mockMvc.perform(put("/tasks/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testTaskDto)))
                .andExpect(status().isUnauthorized());
        
        mockMvc.perform(delete("/tasks/1"))
                .andExpect(status().isUnauthorized());
    }
    
    @Test
    @DisplayName("Should return unauthorized with invalid authentication token")
    void shouldReturnUnauthorizedWithInvalidAuthenticationToken() throws Exception {
        // When & Then
        mockMvc.perform(get("/tasks")
                .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());
    }
    
    @Test
    @DisplayName("Should handle task ownership correctly")
    void shouldHandleTaskOwnershipCorrectly() throws Exception {
        // Given
        User otherUser = createUser(2L, "otheruser", "other@example.com");
        otherUser.setPassword(passwordEncoder.encode("password123"));
        otherUser = userRepository.save(otherUser);
        
        Task otherUserTask = createTask(null, "Other User Task", "Other user description", TaskStatus.PENDING, otherUser);
        otherUserTask = taskRepository.save(otherUserTask);
        
        // When & Then - Should not be able to access other user's task
        mockMvc.perform(get("/tasks/" + otherUserTask.getId())
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Task not found with ID: " + otherUserTask.getId()));
        
        // Should not be able to update other user's task
        TaskDto updateDto = createTaskDto("Updated Task", "Updated description", TaskStatus.IN_PROGRESS, testUser.getId());
        mockMvc.perform(put("/tasks/" + otherUserTask.getId())
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Task does not belong to user with ID: " + testUser.getId()));
        
        // Should not be able to delete other user's task
        mockMvc.perform(delete("/tasks/" + otherUserTask.getId())
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Task not found with ID: " + otherUserTask.getId()));
    }
    
    @Test
    @DisplayName("Should handle multiple tasks for same user")
    void shouldHandleMultipleTasksForSameUser() throws Exception {
        // Given
        Task task2 = createTask(null, "Task 2", "Description 2", TaskStatus.IN_PROGRESS, testUser);
        Task task3 = createTask(null, "Task 3", "Description 3", TaskStatus.COMPLETED, testUser);
        taskRepository.save(task2);
        taskRepository.save(task3);
        
        // When & Then
        mockMvc.perform(get("/tasks")
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks").isArray())
                .andExpect(jsonPath("$.count").value(3));
        
        // Verify statistics
        mockMvc.perform(get("/tasks/statistics")
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.PENDING").value(1))
                .andExpect(jsonPath("$.IN_PROGRESS").value(1))
                .andExpect(jsonPath("$.COMPLETED").value(1))
                .andExpect(jsonPath("$.CANCELLED").value(0));
    }
}
