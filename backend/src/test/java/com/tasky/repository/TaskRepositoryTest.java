package com.tasky.repository;

import com.tasky.entity.Task;
import com.tasky.entity.User;
import com.tasky.entity.Task.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static com.tasky.TestDataFactory.*;
import static org.assertj.core.api.Assertions.*;

/**
 * Integration tests for TaskRepository
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("TaskRepository Tests")
class TaskRepositoryTest {
    
    @Autowired
    private TestEntityManager entityManager;
    
    @Autowired
    private TaskRepository taskRepository;
    
    private User testUser;
    private Task testTask;
    
    @BeforeEach
    void setUp() {
        testUser = createUser();
        testUser.setId(null); // Let JPA generate the ID
        testUser = entityManager.persistAndFlush(testUser);
        
        testTask = createTask();
        testTask.setId(null); // Let JPA generate the ID
        testTask.setAssignedUser(testUser);
    }
    
    @Test
    @DisplayName("Should save task successfully")
    void shouldSaveTaskSuccessfully() {
        // When
        Task savedTask = taskRepository.save(testTask);
        
        // Then
        assertThat(savedTask).isNotNull();
        assertThat(savedTask.getId()).isNotNull();
        assertThat(savedTask.getTitle()).isEqualTo("Test Task");
        assertThat(savedTask.getDescription()).isEqualTo("This is a test task");
        assertThat(savedTask.getStatus()).isEqualTo(TaskStatus.PENDING);
        assertThat(savedTask.getAssignedUser()).isEqualTo(testUser);
    }
    
    @Test
    @DisplayName("Should find tasks by assigned user successfully")
    void shouldFindTasksByAssignedUserSuccessfully() {
        // Given
        Task savedTask = entityManager.persistAndFlush(testTask);
        
        // When
        List<Task> tasks = taskRepository.findByAssignedUser(testUser);
        
        // Then
        assertThat(tasks).hasSize(1);
        assertThat(tasks.get(0).getTitle()).isEqualTo("Test Task");
        assertThat(tasks.get(0).getAssignedUser()).isEqualTo(testUser);
    }
    
    @Test
    @DisplayName("Should find tasks by assigned user ordered by creation date descending")
    void shouldFindTasksByAssignedUserOrderedByCreationDateDescending() {
        // Given
        Task task1 = createTask(null, "First Task", "First description", TaskStatus.PENDING, testUser);
        Task task2 = createTask(null, "Second Task", "Second description", TaskStatus.IN_PROGRESS, testUser);
        Task task3 = createTask(null, "Third Task", "Third description", TaskStatus.COMPLETED, testUser);
        
        entityManager.persistAndFlush(task1);
        entityManager.persistAndFlush(task2);
        entityManager.persistAndFlush(task3);
        
        // When
        List<Task> tasks = taskRepository.findByAssignedUserOrderByCreatedAtDesc(testUser);
        
        // Then
        assertThat(tasks).hasSize(3);
        assertThat(tasks.get(0).getTitle()).isEqualTo("Third Task");
        assertThat(tasks.get(1).getTitle()).isEqualTo("Second Task");
        assertThat(tasks.get(2).getTitle()).isEqualTo("First Task");
    }
    
    @Test
    @DisplayName("Should find tasks by status for assigned user")
    void shouldFindTasksByStatusForAssignedUser() {
        // Given
        Task pendingTask = createTask(null, "Pending Task", "Pending description", TaskStatus.PENDING, testUser);
        Task inProgressTask = createTask(null, "In Progress Task", "In progress description", TaskStatus.IN_PROGRESS, testUser);
        Task completedTask = createTask(null, "Completed Task", "Completed description", TaskStatus.COMPLETED, testUser);
        
        entityManager.persistAndFlush(pendingTask);
        entityManager.persistAndFlush(inProgressTask);
        entityManager.persistAndFlush(completedTask);
        
        // When
        List<Task> pendingTasks = taskRepository.findByAssignedUserAndStatus(testUser, TaskStatus.PENDING);
        List<Task> inProgressTasks = taskRepository.findByAssignedUserAndStatus(testUser, TaskStatus.IN_PROGRESS);
        List<Task> completedTasks = taskRepository.findByAssignedUserAndStatus(testUser, TaskStatus.COMPLETED);
        
        // Then
        assertThat(pendingTasks).hasSize(1);
        assertThat(pendingTasks.get(0).getTitle()).isEqualTo("Pending Task");
        
        assertThat(inProgressTasks).hasSize(1);
        assertThat(inProgressTasks.get(0).getTitle()).isEqualTo("In Progress Task");
        
        assertThat(completedTasks).hasSize(1);
        assertThat(completedTasks.get(0).getTitle()).isEqualTo("Completed Task");
    }
    
    @Test
    @DisplayName("Should count tasks by status for assigned user")
    void shouldCountTasksByStatusForAssignedUser() {
        // Given
        Task pendingTask1 = createTask(null, "Pending Task 1", "Pending description 1", TaskStatus.PENDING, testUser);
        Task pendingTask2 = createTask(null, "Pending Task 2", "Pending description 2", TaskStatus.PENDING, testUser);
        Task inProgressTask = createTask(null, "In Progress Task", "In progress description", TaskStatus.IN_PROGRESS, testUser);
        Task completedTask = createTask(null, "Completed Task", "Completed description", TaskStatus.COMPLETED, testUser);
        
        entityManager.persistAndFlush(pendingTask1);
        entityManager.persistAndFlush(pendingTask2);
        entityManager.persistAndFlush(inProgressTask);
        entityManager.persistAndFlush(completedTask);
        
        // When
        long pendingCount = taskRepository.countByAssignedUserAndStatus(testUser, TaskStatus.PENDING);
        long inProgressCount = taskRepository.countByAssignedUserAndStatus(testUser, TaskStatus.IN_PROGRESS);
        long completedCount = taskRepository.countByAssignedUserAndStatus(testUser, TaskStatus.COMPLETED);
        long cancelledCount = taskRepository.countByAssignedUserAndStatus(testUser, TaskStatus.CANCELLED);
        
        // Then
        assertThat(pendingCount).isEqualTo(2);
        assertThat(inProgressCount).isEqualTo(1);
        assertThat(completedCount).isEqualTo(1);
        assertThat(cancelledCount).isEqualTo(0);
    }
    
    @Test
    @DisplayName("Should find tasks by user ID with custom query")
    void shouldFindTasksByUserIdWithCustomQuery() {
        // Given
        Task task1 = createTask(null, "Task 1", "Description 1", TaskStatus.PENDING, testUser);
        Task task2 = createTask(null, "Task 2", "Description 2", TaskStatus.IN_PROGRESS, testUser);
        
        entityManager.persistAndFlush(task1);
        entityManager.persistAndFlush(task2);
        
        // When
        List<Task> tasks = taskRepository.findByUserIdOrderByCreatedAtDesc(testUser.getId());
        
        // Then
        assertThat(tasks).hasSize(2);
        assertThat(tasks.get(0).getTitle()).isEqualTo("Task 2"); // Most recent first
        assertThat(tasks.get(1).getTitle()).isEqualTo("Task 1");
    }
    
    @Test
    @DisplayName("Should check if task exists by ID and assigned user ID")
    void shouldCheckIfTaskExistsByIdAndAssignedUserId() {
        // Given
        Task savedTask = entityManager.persistAndFlush(testTask);
        
        // When
        boolean exists = taskRepository.existsByIdAndAssignedUserId(savedTask.getId(), testUser.getId());
        boolean notExists = taskRepository.existsByIdAndAssignedUserId(savedTask.getId(), 999L);
        
        // Then
        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }
    
    @Test
    @DisplayName("Should return false when task does not exist")
    void shouldReturnFalseWhenTaskDoesNotExist() {
        // When
        boolean exists = taskRepository.existsByIdAndAssignedUserId(999L, testUser.getId());
        
        // Then
        assertThat(exists).isFalse();
    }
    
    @Test
    @DisplayName("Should find task by ID successfully")
    void shouldFindTaskByIdSuccessfully() {
        // Given
        Task savedTask = entityManager.persistAndFlush(testTask);
        Long taskId = savedTask.getId();
        
        // When
        Optional<Task> foundTask = taskRepository.findById(taskId);
        
        // Then
        assertThat(foundTask).isPresent();
        assertThat(foundTask.get().getId()).isEqualTo(taskId);
        assertThat(foundTask.get().getTitle()).isEqualTo("Test Task");
    }
    
    @Test
    @DisplayName("Should return empty when task not found by ID")
    void shouldReturnEmptyWhenTaskNotFoundById() {
        // When
        Optional<Task> foundTask = taskRepository.findById(999L);
        
        // Then
        assertThat(foundTask).isEmpty();
    }
    
    @Test
    @DisplayName("Should update task successfully")
    void shouldUpdateTaskSuccessfully() {
        // Given
        Task savedTask = entityManager.persistAndFlush(testTask);
        savedTask.setTitle("Updated Task");
        savedTask.setStatus(TaskStatus.IN_PROGRESS);
        
        // When
        Task updatedTask = taskRepository.save(savedTask);
        
        // Then
        assertThat(updatedTask.getTitle()).isEqualTo("Updated Task");
        assertThat(updatedTask.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
        assertThat(updatedTask.getAssignedUser()).isEqualTo(testUser);
    }
    
    @Test
    @DisplayName("Should delete task successfully")
    void shouldDeleteTaskSuccessfully() {
        // Given
        Task savedTask = entityManager.persistAndFlush(testTask);
        Long taskId = savedTask.getId();
        
        // When
        taskRepository.delete(savedTask);
        entityManager.flush();
        
        // Then
        Optional<Task> foundTask = taskRepository.findById(taskId);
        assertThat(foundTask).isEmpty();
    }
    
    @Test
    @DisplayName("Should handle cascade delete when user is deleted")
    void shouldHandleCascadeDeleteWhenUserIsDeleted() {
        // Given
        Task savedTask = entityManager.persistAndFlush(testTask);
        Long taskId = savedTask.getId();
        
        // When
        entityManager.remove(testUser);
        entityManager.flush();
        
        // Then
        Optional<Task> foundTask = taskRepository.findById(taskId);
        assertThat(foundTask).isEmpty();
    }
    
    @Test
    @DisplayName("Should return empty list when no tasks found for user")
    void shouldReturnEmptyListWhenNoTasksFoundForUser() {
        // When
        List<Task> tasks = taskRepository.findByAssignedUser(testUser);
        
        // Then
        assertThat(tasks).isEmpty();
    }
    
    @Test
    @DisplayName("Should return empty list when no tasks found for status")
    void shouldReturnEmptyListWhenNoTasksFoundForStatus() {
        // When
        List<Task> tasks = taskRepository.findByAssignedUserAndStatus(testUser, TaskStatus.CANCELLED);
        
        // Then
        assertThat(tasks).isEmpty();
    }
    
    @Test
    @DisplayName("Should return zero count when no tasks found for status")
    void shouldReturnZeroCountWhenNoTasksFoundForStatus() {
        // When
        long count = taskRepository.countByAssignedUserAndStatus(testUser, TaskStatus.CANCELLED);
        
        // Then
        assertThat(count).isEqualTo(0);
    }
}
