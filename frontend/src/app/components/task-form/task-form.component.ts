import { Component, Inject, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { TaskService } from '../../services/task.service';
import { Task, TaskForm, TaskStatus } from '../../models/task.model';

/**
 * Task form component for creating and editing tasks
 */
@Component({
  selector: 'app-task-form',
  templateUrl: './task-form.component.html',
  styleUrls: ['./task-form.component.scss']
})
export class TaskFormComponent implements OnInit {
  taskForm: FormGroup;
  isEditMode = false;
  isLoading = false;
  taskStatuses = Object.values(TaskStatus);

  constructor(
    private formBuilder: FormBuilder,
    private taskService: TaskService,
    private dialogRef: MatDialogRef<TaskFormComponent>,
    private snackBar: MatSnackBar,
    @Inject(MAT_DIALOG_DATA) public data: { mode: 'create' | 'edit', task?: Task }
  ) {
    this.isEditMode = data.mode === 'edit';
    this.taskForm = this.formBuilder.group({
      title: ['', [Validators.required, Validators.maxLength(200)]],
      description: ['', [Validators.maxLength(1000)]],
      status: [TaskStatus.PENDING, [Validators.required]]
    });
  }

  ngOnInit(): void {
    if (this.isEditMode && this.data.task) {
      this.populateForm(this.data.task);
    }
  }

  /**
   * Populate form with existing task data
   * @param task Task data
   */
  private populateForm(task: Task): void {
    this.taskForm.patchValue({
      title: task.title,
      description: task.description,
      status: task.status
    });
  }

  /**
   * Handle form submission
   */
  onSubmit(): void {
    if (this.taskForm.valid) {
      this.isLoading = true;
      
      const taskData: TaskForm = {
        title: this.taskForm.value.title,
        description: this.taskForm.value.description,
        status: this.taskForm.value.status
      };

      if (this.isEditMode && this.data.task) {
        this.updateTask(this.data.task.id, taskData);
      } else {
        this.createTask(taskData);
      }
    } else {
      this.markFormGroupTouched();
    }
  }

  /**
   * Create a new task
   * @param taskData Task form data
   */
  private createTask(taskData: TaskForm): void {
    this.taskService.createTask(taskData).subscribe({
      next: (task) => {
        this.isLoading = false;
        this.snackBar.open('Task created successfully!', 'Close', {
          duration: 3000,
          horizontalPosition: 'end',
          verticalPosition: 'top'
        });
        this.dialogRef.close(true);
      },
      error: (error) => {
        this.isLoading = false;
        this.snackBar.open(error.message || 'Failed to create task', 'Close', {
          duration: 5000,
          horizontalPosition: 'end',
          verticalPosition: 'top'
        });
      }
    });
  }

  /**
   * Update an existing task
   * @param taskId Task ID
   * @param taskData Updated task form data
   */
  private updateTask(taskId: number, taskData: TaskForm): void {
    this.taskService.updateTask(taskId, taskData).subscribe({
      next: (task) => {
        this.isLoading = false;
        this.snackBar.open('Task updated successfully!', 'Close', {
          duration: 3000,
          horizontalPosition: 'end',
          verticalPosition: 'top'
        });
        this.dialogRef.close(true);
      },
      error: (error) => {
        this.isLoading = false;
        this.snackBar.open(error.message || 'Failed to update task', 'Close', {
          duration: 5000,
          horizontalPosition: 'end',
          verticalPosition: 'top'
        });
      }
    });
  }

  /**
   * Close the dialog
   */
  onCancel(): void {
    this.dialogRef.close(false);
  }

  /**
   * Mark all form fields as touched to show validation errors
   */
  private markFormGroupTouched(): void {
    Object.keys(this.taskForm.controls).forEach(key => {
      const control = this.taskForm.get(key);
      control?.markAsTouched();
    });
  }

  /**
   * Get error message for form field
   * @param fieldName Field name
   * @returns Error message or null
   */
  getFieldError(fieldName: string): string | null {
    const control = this.taskForm.get(fieldName);
    if (control && control.touched && control.errors) {
      if (control.errors['required']) {
        return `${fieldName} is required`;
      }
      if (control.errors['maxlength']) {
        return `${fieldName} must not exceed ${control.errors['maxlength'].requiredLength} characters`;
      }
    }
    return null;
  }

  /**
   * Get status display name
   * @param status Task status
   * @returns Display name
   */
  getStatusDisplayName(status: TaskStatus): string {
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
