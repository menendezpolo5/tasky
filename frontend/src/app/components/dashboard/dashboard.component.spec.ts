import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of } from 'rxjs';
import { DashboardComponent } from './dashboard.component';
import { TaskService } from '../services/task.service';
import { AuthService } from '../services/auth.service';
import { Task, TaskStatus } from '../models/task.model';

describe('DashboardComponent', () => {
  let component: DashboardComponent;
  let fixture: ComponentFixture<DashboardComponent>;
  let taskService: jasmine.SpyObj<TaskService>;
  let authService: jasmine.SpyObj<AuthService>;
  let router: jasmine.SpyObj<Router>;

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
    },
    {
      id: 3,
      title: 'Test Task 3',
      description: 'Description 3',
      status: TaskStatus.COMPLETED,
      createdAt: new Date(),
      updatedAt: new Date(),
      assignedUserId: 1
    }
  ];

  const mockStatistics = {
    PENDING: 1,
    IN_PROGRESS: 1,
    COMPLETED: 1,
    CANCELLED: 0
  };

  beforeEach(async () => {
    const taskServiceSpy = jasmine.createSpyObj('TaskService', [
      'getAllTasks',
      'getTaskStatistics',
      'updateTask',
      'deleteTask'
    ]);
    const authServiceSpy = jasmine.createSpyObj('AuthService', ['logout', 'getCurrentUser']);
    const routerSpy = jasmine.createSpyObj('Router', ['navigate']);

    await TestBed.configureTestingModule({
      declarations: [DashboardComponent],
      providers: [
        { provide: TaskService, useValue: taskServiceSpy },
        { provide: AuthService, useValue: authServiceSpy },
        { provide: Router, useValue: routerSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(DashboardComponent);
    component = fixture.componentInstance;
    taskService = TestBed.inject(TaskService) as jasmine.SpyObj<TaskService>;
    authService = TestBed.inject(AuthService) as jasmine.SpyObj<AuthService>;
    router = TestBed.inject(Router) as jasmine.SpyObj<Router>;
  });

  beforeEach(() => {
    taskService.getAllTasks.and.returnValue(of({ tasks: mockTasks, count: 3 }));
    taskService.getTaskStatistics.and.returnValue(of(mockStatistics));
    authService.getCurrentUser.and.returnValue({
      id: 1,
      username: 'testuser',
      email: 'test@example.com'
    });
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load tasks and statistics on init', () => {
    component.ngOnInit();

    expect(taskService.getAllTasks).toHaveBeenCalled();
    expect(taskService.getTaskStatistics).toHaveBeenCalled();
    expect(component.tasks).toEqual(mockTasks);
    expect(component.statistics).toEqual(mockStatistics);
  });

  it('should display current user information', () => {
    component.ngOnInit();
    expect(component.currentUser).toEqual({
      id: 1,
      username: 'testuser',
      email: 'test@example.com'
    });
  });

  it('should filter tasks by status', () => {
    component.tasks = mockTasks;
    component.selectedStatus = TaskStatus.PENDING;

    component.filterTasks();

    expect(component.filteredTasks.length).toBe(1);
    expect(component.filteredTasks[0].status).toBe(TaskStatus.PENDING);
  });

  it('should show all tasks when no status filter is selected', () => {
    component.tasks = mockTasks;
    component.selectedStatus = '';

    component.filterTasks();

    expect(component.filteredTasks.length).toBe(3);
    expect(component.filteredTasks).toEqual(mockTasks);
  });

  it('should search tasks by title', () => {
    component.tasks = mockTasks;
    component.searchTerm = 'Task 1';

    component.searchTasks();

    expect(component.filteredTasks.length).toBe(1);
    expect(component.filteredTasks[0].title).toBe('Test Task 1');
  });

  it('should show all tasks when search term is empty', () => {
    component.tasks = mockTasks;
    component.searchTerm = '';

    component.searchTasks();

    expect(component.filteredTasks.length).toBe(3);
    expect(component.filteredTasks).toEqual(mockTasks);
  });

  it('should update task status', () => {
    const updatedTask = { ...mockTasks[0], status: TaskStatus.IN_PROGRESS };
    taskService.updateTask.and.returnValue(of(updatedTask));

    component.updateTaskStatus(mockTasks[0].id, TaskStatus.IN_PROGRESS);

    expect(taskService.updateTask).toHaveBeenCalledWith(mockTasks[0].id, { status: TaskStatus.IN_PROGRESS });
    expect(component.tasks[0].status).toBe(TaskStatus.IN_PROGRESS);
  });

  it('should delete task', () => {
    const taskToDelete = mockTasks[0];
    taskService.deleteTask.and.returnValue(of({ message: 'Task deleted successfully' }));

    component.deleteTask(taskToDelete.id);

    expect(taskService.deleteTask).toHaveBeenCalledWith(taskToDelete.id);
    expect(component.tasks.length).toBe(2);
    expect(component.tasks.find(t => t.id === taskToDelete.id)).toBeUndefined();
  });

  it('should refresh tasks after delete', () => {
    const taskToDelete = mockTasks[0];
    taskService.deleteTask.and.returnValue(of({ message: 'Task deleted successfully' }));
    taskService.getAllTasks.and.returnValue(of({ tasks: mockTasks.slice(1), count: 2 }));

    component.deleteTask(taskToDelete.id);

    expect(taskService.getAllTasks).toHaveBeenCalled();
  });

  it('should refresh statistics after status update', () => {
    const updatedTask = { ...mockTasks[0], status: TaskStatus.IN_PROGRESS };
    taskService.updateTask.and.returnValue(of(updatedTask));
    const updatedStats = { ...mockStatistics, PENDING: 0, IN_PROGRESS: 2 };
    taskService.getTaskStatistics.and.returnValue(of(updatedStats));

    component.updateTaskStatus(mockTasks[0].id, TaskStatus.IN_PROGRESS);

    expect(taskService.getTaskStatistics).toHaveBeenCalled();
    expect(component.statistics).toEqual(updatedStats);
  });

  it('should logout user', () => {
    component.logout();

    expect(authService.logout).toHaveBeenCalled();
    expect(router.navigate).toHaveBeenCalledWith(['/login']);
  });

  it('should navigate to add task page', () => {
    component.addTask();

    expect(router.navigate).toHaveBeenCalledWith(['/tasks/add']);
  });

  it('should navigate to edit task page', () => {
    component.editTask(mockTasks[0].id);

    expect(router.navigate).toHaveBeenCalledWith(['/tasks/edit', mockTasks[0].id]);
  });

  it('should get status badge class', () => {
    expect(component.getStatusBadgeClass(TaskStatus.PENDING)).toBe('badge-warning');
    expect(component.getStatusBadgeClass(TaskStatus.IN_PROGRESS)).toBe('badge-info');
    expect(component.getStatusBadgeClass(TaskStatus.COMPLETED)).toBe('badge-success');
    expect(component.getStatusBadgeClass(TaskStatus.CANCELLED)).toBe('badge-danger');
  });

  it('should get status display text', () => {
    expect(component.getStatusDisplayText(TaskStatus.PENDING)).toBe('Pending');
    expect(component.getStatusDisplayText(TaskStatus.IN_PROGRESS)).toBe('In Progress');
    expect(component.getStatusDisplayText(TaskStatus.COMPLETED)).toBe('Completed');
    expect(component.getStatusDisplayText(TaskStatus.CANCELLED)).toBe('Cancelled');
  });

  it('should handle empty task list', () => {
    taskService.getAllTasks.and.returnValue(of({ tasks: [], count: 0 }));

    component.ngOnInit();

    expect(component.tasks).toEqual([]);
    expect(component.filteredTasks).toEqual([]);
  });

  it('should combine search and status filter', () => {
    component.tasks = mockTasks;
    component.searchTerm = 'Task 1';
    component.selectedStatus = TaskStatus.PENDING;

    component.filterTasks();
    component.searchTasks();

    expect(component.filteredTasks.length).toBe(1);
    expect(component.filteredTasks[0].title).toBe('Test Task 1');
    expect(component.filteredTasks[0].status).toBe(TaskStatus.PENDING);
  });
});
