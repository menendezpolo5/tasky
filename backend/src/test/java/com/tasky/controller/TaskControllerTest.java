package com.tasky.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tasky.dto.TaskDto;
import com.tasky.entity.Task;
import com.tasky.entity.User;
import com.tasky.entity.Task.TaskStatus;
import com.tasky.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.tasky.TestDataFactory.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for TaskController
 */
@WebMvcTest(TaskController.class)
@DisplayName("TaskController Tests")
class TaskControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private TaskService taskService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private User testUser;
    private Task testTask;
    private TaskDto testTaskDto;
    
    @BeforeEach
    void setUp() {
        testUser = createUser();
        testTask = createTask();
        testTaskDto = createTaskDto();
        
        // Mock security context
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(testUser);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }
    
    @Test
    @WithMockUser
    @DisplayName("Should get all tasks successfully")
    void shouldGetAllTasksSuccessfully() throws Exception {
        // Given
        List<TaskDto> tasks = Arrays.asList(testTaskDto);
        Map<String, Object> response = new HashMap<>();
        response.put("tasks", tasks);
        response.put("count", 1);
        
        when(taskService.getAllTasksByUserId(1L)).thenReturn(tasks);
        
        // When & Then
        mockMvc.perform(get("/tasks")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks").isArray())
                .andExpect(jsonPath("$.tasks[0].title").value("Test Task"))
                .andExpect(jsonPath("$.count").value(1));
        
        verify(taskService).getAllTasksByUserId(1L);
    }
    
    @Test
    @WithMockUser
    @DisplayName("Should return internal server error when getting tasks fails")
    void shouldReturnInternalServerErrorWhenGettingTasksFails() throws Exception {
        // Given
        when(taskService.getAllTasksByUserId(1L))
                .thenThrow(new RuntimeException("Database connection failed"));
        
        // When & Then
        mockMvc.perform(get("/tasks")
                .with(csrf()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Failed to retrieve tasks"));
        
        verify(taskService).getAllTasksByUserId(1L);
    }
    
    @Test
    @WithMockUser
    @DisplayName("Should get task by ID successfully")
    void shouldGetTaskByIdSuccessfully() throws Exception {
        // Given
        when(taskService.getTaskByIdAndUserId(1L, 1L)).thenReturn(testTaskDto);
        
        // When & Then
        mockMvc.perform(get("/tasks/1")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Task"))
                .andExpect(jsonPath("$.status").value("PENDING"));
        
        verify(taskService).getTaskByIdAndUserId(1L, 1L);
    }
    
    @Test
    @WithMockUser
    @DisplayName("Should return not found when task does not exist")
    void shouldReturnNotFoundWhenTaskDoesNotExist() throws Exception {
        // Given
        when(taskService.getTaskByIdAndUserId(1L, 1L))
                .thenThrow(new IllegalArgumentException("Task not found with ID: 1"));
        
        // When & Then
        mockMvc.perform(get("/tasks/1")
                .with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Task not found with ID: 1"));
        
        verify(taskService).getTaskByIdAndUserId(1L, 1L);
    }
    
    @Test
    @WithMockUser
    @DisplayName("Should create task successfully")
    void shouldCreateTaskSuccessfully() throws Exception {
        // Given
        when(taskService.createTask(any(TaskDto.class), eq(1L))).thenReturn(testTaskDto);
        
        // When & Then
        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testTaskDto))
                .with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Test Task"))
                .andExpect(jsonPath("$.status").value("PENDING"));
        
        verify(taskService).createTask(any(TaskDto.class), eq(1L));
    }
    
    @Test
    @WithMockUser
    @DisplayName("Should return bad request when creating task with invalid data")
    void shouldReturnBadRequestWhenCreatingTaskWithInvalidData() throws Exception {
        // Given
        TaskDto invalidDto = new TaskDto();
        invalidDto.setTitle(""); // Invalid: empty title
        invalidDto.setStatus(TaskStatus.PENDING);
        invalidDto.setAssignedUserId(1L);
        
        // When & Then
        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDto))
                .with(csrf()))
                .andExpect(status().isBadRequest());
        
        verify(taskService, never()).createTask(any(TaskDto.class), anyLong());
    }
    
    @Test
    @WithMockUser
    @DisplayName("Should return bad request when user not found for task creation")
    void shouldReturnBadRequestWhenUserNotFoundForTaskCreation() throws Exception {
        // Given
        when(taskService.createTask(any(TaskDto.class), eq(1L)))
                .thenThrow(new IllegalArgumentException("User not found with ID: 1"));
        
        // When & Then
        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testTaskDto))
                .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("User not found with ID: 1"));
        
        verify(taskService).createTask(any(TaskDto.class), eq(1L));
    }
    
    @Test
    @WithMockUser
    @DisplayName("Should update task successfully")
    void shouldUpdateTaskSuccessfully() throws Exception {
        // Given
        TaskDto updateDto = createTaskDto("Updated Task", "Updated Description", TaskStatus.IN_PROGRESS, 1L);
        when(taskService.updateTask(1L, any(TaskDto.class), eq(1L))).thenReturn(updateDto);
        
        // When & Then
        mockMvc.perform(put("/tasks/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto))
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Task"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        
        verify(taskService).updateTask(1L, any(TaskDto.class), eq(1L));
    }
    
    @Test
    @WithMockUser
    @DisplayName("Should return bad request when updating task that does not belong to user")
    void shouldReturnBadRequestWhenUpdatingTaskThatDoesNotBelongToUser() throws Exception {
        // Given
        when(taskService.updateTask(1L, any(TaskDto.class), eq(1L)))
                .thenThrow(new IllegalArgumentException("Task does not belong to user with ID: 1"));
        
        // When & Then
        mockMvc.perform(put("/tasks/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testTaskDto))
                .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Task does not belong to user with ID: 1"));
        
        verify(taskService).updateTask(1L, any(TaskDto.class), eq(1L));
    }
    
    @Test
    @WithMockUser
    @DisplayName("Should delete task successfully")
    void shouldDeleteTaskSuccessfully() throws Exception {
        // Given
        Map<String, String> response = new HashMap<>();
        response.put("message", "Task deleted successfully");
        
        // When & Then
        mockMvc.perform(delete("/tasks/1")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Task deleted successfully"));
        
        verify(taskService).deleteTask(1L, 1L);
    }
    
    @Test
    @WithMockUser
    @DisplayName("Should return not found when deleting non-existent task")
    void shouldReturnNotFoundWhenDeletingNonExistentTask() throws Exception {
        // Given
        doThrow(new IllegalArgumentException("Task not found with ID: 1"))
                .when(taskService).deleteTask(1L, 1L);
        
        // When & Then
        mockMvc.perform(delete("/tasks/1")
                .with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Task not found with ID: 1"));
        
        verify(taskService).deleteTask(1L, 1L);
    }
    
    @Test
    @WithMockUser
    @DisplayName("Should get tasks by status successfully")
    void shouldGetTasksByStatusSuccessfully() throws Exception {
        // Given
        List<TaskDto> tasks = Arrays.asList(testTaskDto);
        Map<String, Object> response = new HashMap<>();
        response.put("tasks", tasks);
        response.put("count", 1);
        response.put("status", "PENDING");
        
        when(taskService.getTasksByStatus(1L, TaskStatus.PENDING)).thenReturn(tasks);
        
        // When & Then
        mockMvc.perform(get("/tasks/status/PENDING")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks").isArray())
                .andExpect(jsonPath("$.tasks[0].status").value("PENDING"))
                .andExpect(jsonPath("$.count").value(1));
        
        verify(taskService).getTasksByStatus(1L, TaskStatus.PENDING);
    }
    
    @Test
    @WithMockUser
    @DisplayName("Should return bad request for invalid status")
    void shouldReturnBadRequestForInvalidStatus() throws Exception {
        // Given
        when(taskService.getTasksByStatus(1L, null))
                .thenThrow(new IllegalArgumentException("Invalid status: INVALID"));
        
        // When & Then
        mockMvc.perform(get("/tasks/status/INVALID")
                .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid status: INVALID"));
        
        verify(taskService).getTasksByStatus(1L, null);
    }
    
    @Test
    @WithMockUser
    @DisplayName("Should get task statistics successfully")
    void shouldGetTaskStatisticsSuccessfully() throws Exception {
        // Given
        Map<TaskStatus, Long> statistics = new HashMap<>();
        statistics.put(TaskStatus.PENDING, 2L);
        statistics.put(TaskStatus.IN_PROGRESS, 1L);
        statistics.put(TaskStatus.COMPLETED, 3L);
        statistics.put(TaskStatus.CANCELLED, 0L);
        
        when(taskService.getTaskStatistics(1L)).thenReturn(statistics);
        
        // When & Then
        mockMvc.perform(get("/tasks/statistics")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.PENDING").value(2))
                .andExpect(jsonPath("$.IN_PROGRESS").value(1))
                .andExpect(jsonPath("$.COMPLETED").value(3))
                .andExpect(jsonPath("$.CANCELLED").value(0));
        
        verify(taskService).getTaskStatistics(1L);
    }
    
    @Test
    @WithMockUser
    @DisplayName("Should return internal server error when getting statistics fails")
    void shouldReturnInternalServerErrorWhenGettingStatisticsFails() throws Exception {
        // Given
        when(taskService.getTaskStatistics(1L))
                .thenThrow(new RuntimeException("Database connection failed"));
        
        // When & Then
        mockMvc.perform(get("/tasks/statistics")
                .with(csrf()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Failed to retrieve task statistics"));
        
        verify(taskService).getTaskStatistics(1L);
    }
}
