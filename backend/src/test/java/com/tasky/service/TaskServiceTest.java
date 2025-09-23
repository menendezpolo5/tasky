package com.tasky.service;

import com.tasky.dto.TaskDto;
import com.tasky.entity.Task;
import com.tasky.entity.User;
import com.tasky.entity.Task.TaskStatus;
import com.tasky.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.tasky.TestDataFactory.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TaskService
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TaskService Tests")
class TaskServiceTest {
    
    @Mock
    private TaskRepository taskRepository;
    
    @Mock
    private UserService userService;
    
    @InjectMocks
    private TaskService taskService;
    
    private User testUser;
    private Task testTask;
    private TaskDto testTaskDto;
    
    @BeforeEach
    void setUp() {
        testUser = createUser();
        testTask = createTask();
        testTaskDto = createTaskDto();
    }
    
    @Test
    @DisplayName("Should create task successfully")
    void shouldCreateTaskSuccessfully() {
        // Given
        when(userService.findById(1L)).thenReturn(Optional.of(testUser));
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);
        
        // When
        var result = taskService.createTask(testTaskDto, 1L);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Test Task");
        assertThat(result.getStatus()).isEqualTo(TaskStatus.PENDING);
        assertThat(result.getAssignedUserId()).isEqualTo(1L);
        verify(userService).findById(1L);
        verify(taskRepository).save(any(Task.class));
    }
    
    @Test
    @DisplayName("Should throw exception when user not found for task creation")
    void shouldThrowExceptionWhenUserNotFoundForTaskCreation() {
        // Given
        when(userService.findById(1L)).thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> taskService.createTask(testTaskDto, 1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("User not found with ID: 1");
        
        verify(userService).findById(1L);
        verify(taskRepository, never()).save(any(Task.class));
    }
    
    @Test
    @DisplayName("Should get all tasks by user ID successfully")
    void shouldGetAllTasksByUserIdSuccessfully() {
        // Given
        List<Task> tasks = Arrays.asList(testTask);
        when(userService.findById(1L)).thenReturn(Optional.of(testUser));
        when(taskRepository.findByAssignedUserOrderByCreatedAtDesc(testUser)).thenReturn(tasks);
        
        // When
        var result = taskService.getAllTasksByUserId(1L);
        
        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Test Task");
        verify(userService).findById(1L);
        verify(taskRepository).findByAssignedUserOrderByCreatedAtDesc(testUser);
    }
    
    @Test
    @DisplayName("Should throw exception when user not found for getting tasks")
    void shouldThrowExceptionWhenUserNotFoundForGettingTasks() {
        // Given
        when(userService.findById(1L)).thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> taskService.getAllTasksByUserId(1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("User not found with ID: 1");
        
        verify(userService).findById(1L);
        verify(taskRepository, never()).findByAssignedUserOrderByCreatedAtDesc(any(User.class));
    }
    
    @Test
    @DisplayName("Should get task by ID and user ID successfully")
    void shouldGetTaskByIdAndUserIdSuccessfully() {
        // Given
        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));
        
        // When
        var result = taskService.getTaskByIdAndUserId(1L, 1L);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Test Task");
        assertThat(result.getAssignedUserId()).isEqualTo(1L);
        verify(taskRepository).findById(1L);
    }
    
    @Test
    @DisplayName("Should throw exception when task not found")
    void shouldThrowExceptionWhenTaskNotFound() {
        // Given
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> taskService.getTaskByIdAndUserId(1L, 1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Task not found with ID: 1");
        
        verify(taskRepository).findById(1L);
    }
    
    @Test
    @DisplayName("Should throw exception when task does not belong to user")
    void shouldThrowExceptionWhenTaskDoesNotBelongToUser() {
        // Given
        User otherUser = createUser(2L, "otheruser", "other@example.com");
        Task otherUserTask = createTask(1L, "Other Task", "Description", TaskStatus.PENDING, otherUser);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(otherUserTask));
        
        // When & Then
        assertThatThrownBy(() -> taskService.getTaskByIdAndUserId(1L, 1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Task does not belong to user with ID: 1");
        
        verify(taskRepository).findById(1L);
    }
    
    @Test
    @DisplayName("Should update task successfully")
    void shouldUpdateTaskSuccessfully() {
        // Given
        TaskDto updateDto = createTaskDto("Updated Task", "Updated Description", TaskStatus.IN_PROGRESS, 1L);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);
        
        // When
        var result = taskService.updateTask(1L, updateDto, 1L);
        
        // Then
        assertThat(result).isNotNull();
        verify(taskRepository).findById(1L);
        verify(taskRepository).save(any(Task.class));
    }
    
    @Test
    @DisplayName("Should throw exception when updating task that does not belong to user")
    void shouldThrowExceptionWhenUpdatingTaskThatDoesNotBelongToUser() {
        // Given
        User otherUser = createUser(2L, "otheruser", "other@example.com");
        Task otherUserTask = createTask(1L, "Other Task", "Description", TaskStatus.PENDING, otherUser);
        TaskDto updateDto = createTaskDto("Updated Task", "Updated Description", TaskStatus.IN_PROGRESS, 1L);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(otherUserTask));
        
        // When & Then
        assertThatThrownBy(() -> taskService.updateTask(1L, updateDto, 1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Task does not belong to user with ID: 1");
        
        verify(taskRepository).findById(1L);
        verify(taskRepository, never()).save(any(Task.class));
    }
    
    @Test
    @DisplayName("Should delete task successfully")
    void shouldDeleteTaskSuccessfully() {
        // Given
        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));
        
        // When
        taskService.deleteTask(1L, 1L);
        
        // Then
        verify(taskRepository).findById(1L);
        verify(taskRepository).delete(testTask);
    }
    
    @Test
    @DisplayName("Should throw exception when deleting task that does not belong to user")
    void shouldThrowExceptionWhenDeletingTaskThatDoesNotBelongToUser() {
        // Given
        User otherUser = createUser(2L, "otheruser", "other@example.com");
        Task otherUserTask = createTask(1L, "Other Task", "Description", TaskStatus.PENDING, otherUser);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(otherUserTask));
        
        // When & Then
        assertThatThrownBy(() -> taskService.deleteTask(1L, 1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Task does not belong to user with ID: 1");
        
        verify(taskRepository).findById(1L);
        verify(taskRepository, never()).delete(any(Task.class));
    }
    
    @Test
    @DisplayName("Should get tasks by status successfully")
    void shouldGetTasksByStatusSuccessfully() {
        // Given
        List<Task> tasks = Arrays.asList(testTask);
        when(userService.findById(1L)).thenReturn(Optional.of(testUser));
        when(taskRepository.findByAssignedUserAndStatus(testUser, TaskStatus.PENDING)).thenReturn(tasks);
        
        // When
        var result = taskService.getTasksByStatus(1L, TaskStatus.PENDING);
        
        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus()).isEqualTo(TaskStatus.PENDING);
        verify(userService).findById(1L);
        verify(taskRepository).findByAssignedUserAndStatus(testUser, TaskStatus.PENDING);
    }
    
    @Test
    @DisplayName("Should get task statistics successfully")
    void shouldGetTaskStatisticsSuccessfully() {
        // Given
        when(userService.findById(1L)).thenReturn(Optional.of(testUser));
        when(taskRepository.countByAssignedUserAndStatus(testUser, TaskStatus.PENDING)).thenReturn(2L);
        when(taskRepository.countByAssignedUserAndStatus(testUser, TaskStatus.IN_PROGRESS)).thenReturn(1L);
        when(taskRepository.countByAssignedUserAndStatus(testUser, TaskStatus.COMPLETED)).thenReturn(3L);
        when(taskRepository.countByAssignedUserAndStatus(testUser, TaskStatus.CANCELLED)).thenReturn(0L);
        
        // When
        var result = taskService.getTaskStatistics(1L);
        
        // Then
        assertThat(result).hasSize(4);
        assertThat(result.get(TaskStatus.PENDING)).isEqualTo(2L);
        assertThat(result.get(TaskStatus.IN_PROGRESS)).isEqualTo(1L);
        assertThat(result.get(TaskStatus.COMPLETED)).isEqualTo(3L);
        assertThat(result.get(TaskStatus.CANCELLED)).isEqualTo(0L);
        verify(userService).findById(1L);
        verify(taskRepository, times(4)).countByAssignedUserAndStatus(any(User.class), any(TaskStatus.class));
    }
}
