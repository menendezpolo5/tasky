import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { TaskService } from './task.service';
import { Task, TaskStatus } from '../models/task.model';

describe('TaskService', () => {
  let service: TaskService;
  let httpMock: HttpTestingController;
  const apiUrl = 'http://localhost:8080/api';

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [TaskService]
    });
    service = TestBed.inject(TaskService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  describe('getAllTasks', () => {
    it('should get all tasks successfully', () => {
      const mockTasks: Task[] = [
        {
          id: 1,
          title: 'Test Task 1',
          description: 'Description 1',
          status: TaskStatus.PENDING,
          createdAt: new Date(),
          updatedAt: new Date(),
          assignedUserId: 1
        },
        {
          id: 2,
          title: 'Test Task 2',
          description: 'Description 2',
          status: TaskStatus.IN_PROGRESS,
          createdAt: new Date(),
          updatedAt: new Date(),
          assignedUserId: 1
        }
      ];

      const mockResponse = {
        tasks: mockTasks,
        count: 2
      };

      service.getAllTasks().subscribe(response => {
        expect(response).toEqual(mockResponse);
        expect(response.tasks.length).toBe(2);
      });

      const req = httpMock.expectOne(`${apiUrl}/tasks`);
      expect(req.request.method).toBe('GET');
      req.flush(mockResponse);
    });

    it('should handle error when getting tasks', () => {
      service.getAllTasks().subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.status).toBe(500);
        }
      });

      const req = httpMock.expectOne(`${apiUrl}/tasks`);
      req.flush('Internal Server Error', { status: 500, statusText: 'Internal Server Error' });
    });
  });

  describe('getTaskById', () => {
    it('should get task by ID successfully', () => {
      const mockTask: Task = {
        id: 1,
        title: 'Test Task',
        description: 'Test Description',
        status: TaskStatus.PENDING,
        createdAt: new Date(),
        updatedAt: new Date(),
        assignedUserId: 1
      };

      service.getTaskById(1).subscribe(task => {
        expect(task).toEqual(mockTask);
      });

      const req = httpMock.expectOne(`${apiUrl}/tasks/1`);
      expect(req.request.method).toBe('GET');
      req.flush(mockTask);
    });

    it('should handle error when task not found', () => {
      service.getTaskById(999).subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.status).toBe(404);
        }
      });

      const req = httpMock.expectOne(`${apiUrl}/tasks/999`);
      req.flush('Task not found', { status: 404, statusText: 'Not Found' });
    });
  });

  describe('createTask', () => {
    it('should create task successfully', () => {
      const newTask: Partial<Task> = {
        title: 'New Task',
        description: 'New Description',
        status: TaskStatus.PENDING,
        assignedUserId: 1
      };

      const mockResponse: Task = {
        id: 3,
        title: 'New Task',
        description: 'New Description',
        status: TaskStatus.PENDING,
        createdAt: new Date(),
        updatedAt: new Date(),
        assignedUserId: 1
      };

      service.createTask(newTask).subscribe(task => {
        expect(task).toEqual(mockResponse);
      });

      const req = httpMock.expectOne(`${apiUrl}/tasks`);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(newTask);
      req.flush(mockResponse);
    });

    it('should handle error when creating task', () => {
      const invalidTask: Partial<Task> = {
        title: '', // Invalid: empty title
        description: 'Description',
        status: TaskStatus.PENDING,
        assignedUserId: 1
      };

      service.createTask(invalidTask).subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.status).toBe(400);
        }
      });

      const req = httpMock.expectOne(`${apiUrl}/tasks`);
      req.flush('Bad Request', { status: 400, statusText: 'Bad Request' });
    });
  });

  describe('updateTask', () => {
    it('should update task successfully', () => {
      const updatedTask: Partial<Task> = {
        id: 1,
        title: 'Updated Task',
        description: 'Updated Description',
        status: TaskStatus.IN_PROGRESS,
        assignedUserId: 1
      };

      const mockResponse: Task = {
        id: 1,
        title: 'Updated Task',
        description: 'Updated Description',
        status: TaskStatus.IN_PROGRESS,
        createdAt: new Date(),
        updatedAt: new Date(),
        assignedUserId: 1
      };

      service.updateTask(1, updatedTask).subscribe(task => {
        expect(task).toEqual(mockResponse);
      });

      const req = httpMock.expectOne(`${apiUrl}/tasks/1`);
      expect(req.request.method).toBe('PUT');
      expect(req.request.body).toEqual(updatedTask);
      req.flush(mockResponse);
    });

    it('should handle error when updating task', () => {
      const updatedTask: Partial<Task> = {
        id: 999,
        title: 'Updated Task',
        description: 'Updated Description',
        status: TaskStatus.IN_PROGRESS,
        assignedUserId: 1
      };

      service.updateTask(999, updatedTask).subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.status).toBe(404);
        }
      });

      const req = httpMock.expectOne(`${apiUrl}/tasks/999`);
      req.flush('Task not found', { status: 404, statusText: 'Not Found' });
    });
  });

  describe('deleteTask', () => {
    it('should delete task successfully', () => {
      const mockResponse = {
        message: 'Task deleted successfully'
      };

      service.deleteTask(1).subscribe(response => {
        expect(response).toEqual(mockResponse);
      });

      const req = httpMock.expectOne(`${apiUrl}/tasks/1`);
      expect(req.request.method).toBe('DELETE');
      req.flush(mockResponse);
    });

    it('should handle error when deleting task', () => {
      service.deleteTask(999).subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.status).toBe(404);
        }
      });

      const req = httpMock.expectOne(`${apiUrl}/tasks/999`);
      req.flush('Task not found', { status: 404, statusText: 'Not Found' });
    });
  });

  describe('getTasksByStatus', () => {
    it('should get tasks by status successfully', () => {
      const mockTasks: Task[] = [
        {
          id: 1,
          title: 'Pending Task',
          description: 'Description',
          status: TaskStatus.PENDING,
          createdAt: new Date(),
          updatedAt: new Date(),
          assignedUserId: 1
        }
      ];

      const mockResponse = {
        tasks: mockTasks,
        count: 1,
        status: 'PENDING'
      };

      service.getTasksByStatus(TaskStatus.PENDING).subscribe(response => {
        expect(response).toEqual(mockResponse);
        expect(response.tasks.length).toBe(1);
        expect(response.tasks[0].status).toBe(TaskStatus.PENDING);
      });

      const req = httpMock.expectOne(`${apiUrl}/tasks/status/PENDING`);
      expect(req.request.method).toBe('GET');
      req.flush(mockResponse);
    });

    it('should handle error when getting tasks by status', () => {
      service.getTasksByStatus(TaskStatus.PENDING).subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.status).toBe(500);
        }
      });

      const req = httpMock.expectOne(`${apiUrl}/tasks/status/PENDING`);
      req.flush('Internal Server Error', { status: 500, statusText: 'Internal Server Error' });
    });
  });

  describe('getTaskStatistics', () => {
    it('should get task statistics successfully', () => {
      const mockResponse = {
        PENDING: 2,
        IN_PROGRESS: 1,
        COMPLETED: 3,
        CANCELLED: 0
      };

      service.getTaskStatistics().subscribe(stats => {
        expect(stats).toEqual(mockResponse);
        expect(stats.PENDING).toBe(2);
        expect(stats.IN_PROGRESS).toBe(1);
        expect(stats.COMPLETED).toBe(3);
        expect(stats.CANCELLED).toBe(0);
      });

      const req = httpMock.expectOne(`${apiUrl}/tasks/statistics`);
      expect(req.request.method).toBe('GET');
      req.flush(mockResponse);
    });

    it('should handle error when getting statistics', () => {
      service.getTaskStatistics().subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.status).toBe(500);
        }
      });

      const req = httpMock.expectOne(`${apiUrl}/tasks/statistics`);
      req.flush('Internal Server Error', { status: 500, statusText: 'Internal Server Error' });
    });
  });
});
