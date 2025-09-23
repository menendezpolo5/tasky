import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { TaskService } from '../../services/task.service';
import { AuthService } from '../../services/auth.service';
import { Task, TaskStatus } from '../../models/task.model';
import { User } from '../../models/user.model';

/**
 * Dashboard component for displaying user tasks and statistics
 */
@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements OnInit {
  tasks: Task[] = [];
  filteredTasks: Task[] = [];
  statistics: any = {};
  currentUser: User | null = null;
  selectedStatus: string = '';
  searchTerm: string = '';

  constructor(
    private taskService: TaskService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadTasks();
    this.loadStatistics();
    this.currentUser = this.authService.getCurrentUser();
  }

  /**
   * Load all tasks
   */
  loadTasks(): void {
    this.taskService.getAllTasks().subscribe({
      next: (response) => {
        this.tasks = response.tasks || [];
        this.filteredTasks = [...this.tasks];
      },
      error: (error) => {
        console.error('Error loading tasks:', error);
      }
    });
  }

  /**
   * Load task statistics
   */
  loadStatistics(): void {
    this.taskService.getTaskStatistics().subscribe({
      next: (stats) => {
        this.statistics = stats;
      },
      error: (error) => {
        console.error('Error loading statistics:', error);
      }
    });
  }

  /**
   * Filter tasks by status
   */
  filterTasks(): void {
    if (!this.selectedStatus) {
      this.filteredTasks = [...this.tasks];
    } else {
      this.filteredTasks = this.tasks.filter(task => task.status === this.selectedStatus);
    }
    this.searchTasks();
  }

  /**
   * Search tasks by title
   */
  searchTasks(): void {
    if (!this.searchTerm) {
      this.filterTasks();
    } else {
      this.filteredTasks = this.filteredTasks.filter(task =>
        task.title.toLowerCase().includes(this.searchTerm.toLowerCase())
      );
    }
  }

  /**
   * Update task status
   */
  updateTaskStatus(taskId: number, newStatus: TaskStatus): void {
    this.taskService.updateTask(taskId, { status: newStatus }).subscribe({
      next: (updatedTask) => {
        const index = this.tasks.findIndex(task => task.id === taskId);
        if (index !== -1) {
          this.tasks[index] = updatedTask;
          this.filterTasks();
          this.loadStatistics();
        }
      },
      error: (error) => {
        console.error('Error updating task status:', error);
      }
    });
  }

  /**
   * Delete task
   */
  deleteTask(taskId: number): void {
    if (confirm('Are you sure you want to delete this task?')) {
      this.taskService.deleteTask(taskId).subscribe({
        next: () => {
          this.tasks = this.tasks.filter(task => task.id !== taskId);
          this.filterTasks();
          this.loadStatistics();
        },
        error: (error) => {
          console.error('Error deleting task:', error);
        }
      });
    }
  }

  /**
   * Logout user
   */
  logout(): void {
    this.authService.logout();
  }

  /**
   * Navigate to add task page
   */
  addTask(): void {
    this.router.navigate(['/tasks/add']);
  }

  /**
   * Navigate to edit task page
   */
  editTask(taskId: number): void {
    this.router.navigate(['/tasks/edit', taskId]);
  }

  /**
   * Get status badge CSS class
   */
  getStatusBadgeClass(status: TaskStatus): string {
    switch (status) {
      case TaskStatus.PENDING:
        return 'badge-warning';
      case TaskStatus.IN_PROGRESS:
        return 'badge-info';
      case TaskStatus.COMPLETED:
        return 'badge-success';
      case TaskStatus.CANCELLED:
        return 'badge-danger';
      default:
        return 'badge-secondary';
    }
  }

  /**
   * Get status display text
   */
  getStatusDisplayText(status: TaskStatus): string {
    switch (status) {
      case TaskStatus.PENDING:
        return 'Pending';
      case TaskStatus.IN_PROGRESS:
        return 'In Progress';
      case TaskStatus.COMPLETED:
        return 'Completed';
      case TaskStatus.CANCELLED:
        return 'Cancelled';
      default:
        return status;
    }
  }
}