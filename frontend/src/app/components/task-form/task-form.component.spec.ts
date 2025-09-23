import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { of, throwError } from 'rxjs';
import { TaskFormComponent } from './task-form.component';
import { TaskService } from '../services/task.service';
import { Task, TaskStatus } from '../models/task.model';

describe('TaskFormComponent', () => {
  let component: TaskFormComponent;
  let fixture: ComponentFixture<TaskFormComponent>;
  let taskService: jasmine.SpyObj<TaskService>;
  let router: jasmine.SpyObj<Router>;
  let activatedRoute: any;

  const mockTask: Task = {
    id: 1,
    title: 'Test Task',
    description: 'Test Description',
    status: TaskStatus.PENDING,
    createdAt: new Date(),
    updatedAt: new Date(),
    assignedUserId: 1
  };

  beforeEach(async () => {
    const taskServiceSpy = jasmine.createSpyObj('TaskService', ['createTask', 'updateTask', 'getTaskById']);
    const routerSpy = jasmine.createSpyObj('Router', ['navigate']);
    const activatedRouteSpy = {
      params: of({ id: '1' }),
      snapshot: { params: { id: '1' } }
    };

    await TestBed.configureTestingModule({
      declarations: [TaskFormComponent],
      imports: [ReactiveFormsModule],
      providers: [
        { provide: TaskService, useValue: taskServiceSpy },
        { provide: Router, useValue: routerSpy },
        { provide: ActivatedRoute, useValue: activatedRouteSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(TaskFormComponent);
    component = fixture.componentInstance;
    taskService = TestBed.inject(TaskService) as jasmine.SpyObj<TaskService>;
    router = TestBed.inject(Router) as jasmine.SpyObj<Router>;
    activatedRoute = TestBed.inject(ActivatedRoute);
  });

  beforeEach(() => {
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize form with empty values for new task', () => {
    component.isEditMode = false;
    component.ngOnInit();

    expect(component.taskForm.get('title')?.value).toBe('');
    expect(component.taskForm.get('description')?.value).toBe('');
    expect(component.taskForm.get('status')?.value).toBe(TaskStatus.PENDING);
  });

  it('should load task data for edit mode', () => {
    component.isEditMode = true;
    component.taskId = 1;
    taskService.getTaskById.and.returnValue(of(mockTask));

    component.ngOnInit();

    expect(taskService.getTaskById).toHaveBeenCalledWith(1);
    expect(component.taskForm.get('title')?.value).toBe(mockTask.title);
    expect(component.taskForm.get('description')?.value).toBe(mockTask.description);
    expect(component.taskForm.get('status')?.value).toBe(mockTask.status);
  });

  it('should validate required title field', () => {
    const titleControl = component.taskForm.get('title');
    
    expect(titleControl?.hasError('required')).toBe(true);
    
    titleControl?.setValue('Test Title');
    expect(titleControl?.hasError('required')).toBe(false);
  });

  it('should validate title minimum length', () => {
    const titleControl = component.taskForm.get('title');
    
    titleControl?.setValue('ab');
    expect(titleControl?.hasError('minlength')).toBe(true);
    
    titleControl?.setValue('Valid Title');
    expect(titleControl?.hasError('minlength')).toBe(false);
  });

  it('should validate title maximum length', () => {
    const titleControl = component.taskForm.get('title');
    
    titleControl?.setValue('a'.repeat(201));
    expect(titleControl?.hasError('maxlength')).toBe(true);
    
    titleControl?.setValue('Valid Title');
    expect(titleControl?.hasError('maxlength')).toBe(false);
  });

  it('should validate description maximum length', () => {
    const descriptionControl = component.taskForm.get('description');
    
    descriptionControl?.setValue('a'.repeat(1001));
    expect(descriptionControl?.hasError('maxlength')).toBe(true);
    
    descriptionControl?.setValue('Valid Description');
    expect(descriptionControl?.hasError('maxlength')).toBe(false);
  });

  it('should create task when form is valid and in create mode', () => {
    const newTask: Partial<Task> = {
      title: 'New Task',
      description: 'New Description',
      status: TaskStatus.PENDING,
      assignedUserId: 1
    };

    const createdTask: Task = {
      id: 2,
      title: 'New Task',
      description: 'New Description',
      status: TaskStatus.PENDING,
      createdAt: new Date(),
      updatedAt: new Date(),
      assignedUserId: 1
    };

    component.isEditMode = false;
    taskService.createTask.and.returnValue(of(createdTask));

    component.taskForm.patchValue(newTask);
    component.onSubmit();

    expect(taskService.createTask).toHaveBeenCalledWith(newTask);
    expect(router.navigate).toHaveBeenCalledWith(['/dashboard']);
  });

  it('should update task when form is valid and in edit mode', () => {
    const updatedTask: Partial<Task> = {
      title: 'Updated Task',
      description: 'Updated Description',
      status: TaskStatus.IN_PROGRESS,
      assignedUserId: 1
    };

    const savedTask: Task = {
      id: 1,
      title: 'Updated Task',
      description: 'Updated Description',
      status: TaskStatus.IN_PROGRESS,
      createdAt: new Date(),
      updatedAt: new Date(),
      assignedUserId: 1
    };

    component.isEditMode = true;
    component.taskId = 1;
    taskService.updateTask.and.returnValue(of(savedTask));

    component.taskForm.patchValue(updatedTask);
    component.onSubmit();

    expect(taskService.updateTask).toHaveBeenCalledWith(1, updatedTask);
    expect(router.navigate).toHaveBeenCalledWith(['/dashboard']);
  });

  it('should not submit when form is invalid', () => {
    component.taskForm.patchValue({
      title: '',
      description: '',
      status: TaskStatus.PENDING
    });

    component.onSubmit();

    expect(taskService.createTask).not.toHaveBeenCalled();
    expect(taskService.updateTask).not.toHaveBeenCalled();
  });

  it('should handle create task error', () => {
    const newTask: Partial<Task> = {
      title: 'New Task',
      description: 'New Description',
      status: TaskStatus.PENDING,
      assignedUserId: 1
    };

    taskService.createTask.and.returnValue(throwError(() => ({ 
      status: 400, 
      error: { message: 'Validation failed' } 
    })));

    component.isEditMode = false;
    component.taskForm.patchValue(newTask);
    component.onSubmit();

    expect(component.errorMessage).toBe('Validation failed');
  });

  it('should handle update task error', () => {
    const updatedTask: Partial<Task> = {
      title: 'Updated Task',
      description: 'Updated Description',
      status: TaskStatus.IN_PROGRESS,
      assignedUserId: 1
    };

    taskService.updateTask.and.returnValue(throwError(() => ({ 
      status: 404, 
      error: { message: 'Task not found' } 
    })));

    component.isEditMode = true;
    component.taskId = 1;
    component.taskForm.patchValue(updatedTask);
    component.onSubmit();

    expect(component.errorMessage).toBe('Task not found');
  });

  it('should cancel and navigate back to dashboard', () => {
    component.cancel();

    expect(router.navigate).toHaveBeenCalledWith(['/dashboard']);
  });

  it('should clear error message when form values change', () => {
    component.errorMessage = 'Some error';
    
    component.taskForm.get('title')?.setValue('New Title');
    
    expect(component.errorMessage).toBe('');
  });

  it('should show loading state during submit', () => {
    const newTask: Partial<Task> = {
      title: 'New Task',
      description: 'New Description',
      status: TaskStatus.PENDING,
      assignedUserId: 1
    };

    const createdTask: Task = {
      id: 2,
      title: 'New Task',
      description: 'New Description',
      status: TaskStatus.PENDING,
      createdAt: new Date(),
      updatedAt: new Date(),
      assignedUserId: 1
    };

    component.isEditMode = false;
    taskService.createTask.and.returnValue(of(createdTask));

    component.taskForm.patchValue(newTask);
    component.onSubmit();

    expect(component.isLoading).toBe(false); // Should be false after completion
  });

  it('should disable submit button when form is invalid', () => {
    const submitButton = fixture.debugElement.nativeElement.querySelector('button[type="submit"]');
    expect(submitButton.disabled).toBe(true);
  });

  it('should enable submit button when form is valid', () => {
    component.taskForm.patchValue({
      title: 'Valid Title',
      description: 'Valid Description',
      status: TaskStatus.PENDING
    });
    fixture.detectChanges();

    const submitButton = fixture.debugElement.nativeElement.querySelector('button[type="submit"]');
    expect(submitButton.disabled).toBe(false);
  });

  it('should handle task not found error in edit mode', () => {
    component.isEditMode = true;
    component.taskId = 999;
    taskService.getTaskById.and.returnValue(throwError(() => ({ 
      status: 404, 
      error: { message: 'Task not found' } 
    })));

    component.ngOnInit();

    expect(component.errorMessage).toBe('Task not found');
    expect(router.navigate).toHaveBeenCalledWith(['/dashboard']);
  });

  it('should get form title based on mode', () => {
    component.isEditMode = false;
    expect(component.getFormTitle()).toBe('Create New Task');

    component.isEditMode = true;
    expect(component.getFormTitle()).toBe('Edit Task');
  });

  it('should get submit button text based on mode', () => {
    component.isEditMode = false;
    expect(component.getSubmitButtonText()).toBe('Create Task');

    component.isEditMode = true;
    expect(component.getSubmitButtonText()).toBe('Update Task');
  });
});
