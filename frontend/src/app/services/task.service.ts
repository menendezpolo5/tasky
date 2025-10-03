import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { Task, TaskForm, TaskStatus, TaskStatistics } from '../models/task.model';
import { ErrorHandlerService } from './error-handler.service';
import { environment } from '../../environments/environment';

/**
 * Task service for handling task-related operations
 */
@Injectable({
  providedIn: 'root'
})
export class TaskService {
  private readonly API_URL = environment.apiUrl;

  constructor(
    private http: HttpClient,
    private errorHandler: ErrorHandlerService
  ) {}

  /**
   * Get all tasks for the current user
   * @returns Observable of tasks response
   */
  getAllTasks(): Observable<any> {
    return this.http.get(`${this.API_URL}/tasks`)
      .pipe(
        catchError(this.errorHandler.handleError.bind(this.errorHandler))
      );
  }

  /**
   * Get task by ID
   * @param id Task ID
   * @returns Observable of task
   */
  getTaskById(id: number): Observable<Task> {
    return this.http.get<Task>(`${this.API_URL}/tasks/${id}`)
      .pipe(
        catchError(this.errorHandler.handleError.bind(this.errorHandler))
      );
  }

  /**
   * Create a new task
   * @param taskData Task form data
   * @returns Observable of created task
   */
  createTask(taskData: Partial<Task>): Observable<Task> {
    return this.http.post<Task>(`${this.API_URL}/tasks`, taskData)
      .pipe(
        catchError(this.errorHandler.handleError.bind(this.errorHandler))
      );
  }

  /**
   * Update an existing task
   * @param id Task ID
   * @param taskData Updated task form data
   * @returns Observable of updated task
   */
  updateTask(id: number, taskData: Partial<Task>): Observable<Task> {
    return this.http.put<Task>(`${this.API_URL}/tasks/${id}`, taskData)
      .pipe(
        catchError(this.errorHandler.handleError.bind(this.errorHandler))
      );
  }

  /**
   * Delete a task
   * @param id Task ID
   * @returns Observable of deletion response
   */
  deleteTask(id: number): Observable<any> {
    return this.http.delete(`${this.API_URL}/tasks/${id}`)
      .pipe(
        catchError(this.errorHandler.handleError.bind(this.errorHandler))
      );
  }

  /**
   * Get tasks by status
   * @param status Task status
   * @returns Observable of tasks response
   */
  getTasksByStatus(status: TaskStatus): Observable<any> {
    return this.http.get(`${this.API_URL}/tasks/status/${status}`)
      .pipe(
        catchError(this.errorHandler.handleError.bind(this.errorHandler))
      );
  }

  /**
   * Get task statistics
   * @returns Observable of task statistics
   */
  getTaskStatistics(): Observable<TaskStatistics> {
    return this.http.get<TaskStatistics>(`${this.API_URL}/tasks/statistics`)
      .pipe(
        catchError(this.errorHandler.handleError.bind(this.errorHandler))
      );
  }

}
