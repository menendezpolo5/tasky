package com.tasky.repository;

import com.tasky.entity.Task;
import com.tasky.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Task entity operations
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    
    /**
     * Find all tasks assigned to a specific user
     * @param user the user to find tasks for
     * @return list of tasks assigned to the user
     */
    List<Task> findByAssignedUser(User user);
    
    /**
     * Find all tasks assigned to a specific user ordered by creation date descending
     * @param user the user to find tasks for
     * @return list of tasks assigned to the user ordered by creation date
     */
    List<Task> findByAssignedUserOrderByCreatedAtDesc(User user);
    
    /**
     * Find tasks by status for a specific user
     * @param user the user to find tasks for
     * @param status the task status to filter by
     * @return list of tasks with the specified status for the user
     */
    List<Task> findByAssignedUserAndStatus(User user, Task.TaskStatus status);
    
    /**
     * Count tasks by status for a specific user
     * @param user the user to count tasks for
     * @param status the task status to count
     * @return number of tasks with the specified status for the user
     */
    long countByAssignedUserAndStatus(User user, Task.TaskStatus status);
    
    /**
     * Find tasks by user ID with custom query
     * @param userId the user ID to find tasks for
     * @return list of tasks assigned to the user
     */
    @Query("SELECT t FROM Task t WHERE t.assignedUser.id = :userId ORDER BY t.createdAt DESC")
    List<Task> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);
    
    /**
     * Check if a task belongs to a specific user
     * @param taskId the task ID to check
     * @param userId the user ID to verify ownership
     * @return true if the task belongs to the user, false otherwise
     */
    @Query("SELECT COUNT(t) > 0 FROM Task t WHERE t.id = :taskId AND t.assignedUser.id = :userId")
    boolean existsByIdAndAssignedUserId(@Param("taskId") Long taskId, @Param("userId") Long userId);
}
