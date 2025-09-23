import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { RegisterComponent } from './register.component';
import { AuthService } from '../services/auth.service';
import { UserRegistrationDto } from '../models/user.model';

describe('RegisterComponent', () => {
  let component: RegisterComponent;
  let fixture: ComponentFixture<RegisterComponent>;
  let authService: jasmine.SpyObj<AuthService>;
  let router: jasmine.SpyObj<Router>;

  beforeEach(async () => {
    const authServiceSpy = jasmine.createSpyObj('AuthService', ['register']);
    const routerSpy = jasmine.createSpyObj('Router', ['navigate']);

    await TestBed.configureTestingModule({
      declarations: [RegisterComponent],
      imports: [ReactiveFormsModule],
      providers: [
        { provide: AuthService, useValue: authServiceSpy },
        { provide: Router, useValue: routerSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(RegisterComponent);
    component = fixture.componentInstance;
    authService = TestBed.inject(AuthService) as jasmine.SpyObj<AuthService>;
    router = TestBed.inject(Router) as jasmine.SpyObj<Router>;
  });

  beforeEach(() => {
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize registration form with empty values', () => {
    expect(component.registerForm.get('username')?.value).toBe('');
    expect(component.registerForm.get('email')?.value).toBe('');
    expect(component.registerForm.get('password')?.value).toBe('');
    expect(component.registerForm.get('confirmPassword')?.value).toBe('');
  });

  it('should validate required fields', () => {
    const usernameControl = component.registerForm.get('username');
    const emailControl = component.registerForm.get('email');
    const passwordControl = component.registerForm.get('password');
    const confirmPasswordControl = component.registerForm.get('confirmPassword');

    expect(usernameControl?.hasError('required')).toBe(true);
    expect(emailControl?.hasError('required')).toBe(true);
    expect(passwordControl?.hasError('required')).toBe(true);
    expect(confirmPasswordControl?.hasError('required')).toBe(true);
    expect(component.registerForm.invalid).toBe(true);
  });

  it('should validate username minimum length', () => {
    const usernameControl = component.registerForm.get('username');
    
    usernameControl?.setValue('ab');
    expect(usernameControl?.hasError('minlength')).toBe(true);
    
    usernameControl?.setValue('validusername');
    expect(usernameControl?.hasError('minlength')).toBe(false);
  });

  it('should validate email format', () => {
    const emailControl = component.registerForm.get('email');
    
    emailControl?.setValue('invalid-email');
    expect(emailControl?.hasError('email')).toBe(true);
    
    emailControl?.setValue('valid@email.com');
    expect(emailControl?.hasError('email')).toBe(false);
  });

  it('should validate password minimum length', () => {
    const passwordControl = component.registerForm.get('password');
    
    passwordControl?.setValue('123');
    expect(passwordControl?.hasError('minlength')).toBe(true);
    
    passwordControl?.setValue('password123');
    expect(passwordControl?.hasError('minlength')).toBe(false);
  });

  it('should validate password confirmation match', () => {
    component.registerForm.patchValue({
      password: 'password123',
      confirmPassword: 'differentpassword'
    });

    expect(component.registerForm.hasError('passwordMismatch')).toBe(true);

    component.registerForm.patchValue({
      password: 'password123',
      confirmPassword: 'password123'
    });

    expect(component.registerForm.hasError('passwordMismatch')).toBe(false);
  });

  it('should call authService.register when form is valid', () => {
    const registrationDto: UserRegistrationDto = {
      username: 'newuser',
      email: 'newuser@example.com',
      password: 'password123'
    };

    const mockResponse = {
      message: 'User registered successfully',
      userId: 2,
      username: 'newuser',
      email: 'newuser@example.com'
    };

    authService.register.and.returnValue(of(mockResponse));

    component.registerForm.patchValue({
      username: 'newuser',
      email: 'newuser@example.com',
      password: 'password123',
      confirmPassword: 'password123'
    });

    component.onSubmit();

    expect(authService.register).toHaveBeenCalledWith(registrationDto);
    expect(router.navigate).toHaveBeenCalledWith(['/login']);
  });

  it('should not call authService.register when form is invalid', () => {
    component.registerForm.patchValue({
      username: '',
      email: '',
      password: '',
      confirmPassword: ''
    });

    component.onSubmit();

    expect(authService.register).not.toHaveBeenCalled();
  });

  it('should handle registration error for duplicate username', () => {
    const registrationDto: UserRegistrationDto = {
      username: 'existinguser',
      email: 'different@example.com',
      password: 'password123'
    };

    authService.register.and.returnValue(throwError(() => ({ 
      status: 400, 
      error: { message: 'Username is already taken!' } 
    })));

    component.registerForm.patchValue({
      username: 'existinguser',
      email: 'different@example.com',
      password: 'password123',
      confirmPassword: 'password123'
    });

    component.onSubmit();

    expect(component.errorMessage).toBe('Username is already taken!');
  });

  it('should handle registration error for duplicate email', () => {
    const registrationDto: UserRegistrationDto = {
      username: 'newuser',
      email: 'existing@example.com',
      password: 'password123'
    };

    authService.register.and.returnValue(throwError(() => ({ 
      status: 400, 
      error: { message: 'Email is already taken!' } 
    })));

    component.registerForm.patchValue({
      username: 'newuser',
      email: 'existing@example.com',
      password: 'password123',
      confirmPassword: 'password123'
    });

    component.onSubmit();

    expect(component.errorMessage).toBe('Email is already taken!');
  });

  it('should navigate to login page', () => {
    component.goToLogin();
    expect(router.navigate).toHaveBeenCalledWith(['/login']);
  });

  it('should clear error message when form values change', () => {
    component.errorMessage = 'Some error';
    
    component.registerForm.get('username')?.setValue('newuser');
    
    expect(component.errorMessage).toBe('');
  });

  it('should show loading state during registration', () => {
    const registrationDto: UserRegistrationDto = {
      username: 'newuser',
      email: 'newuser@example.com',
      password: 'password123'
    };

    const mockResponse = {
      message: 'User registered successfully',
      userId: 2,
      username: 'newuser',
      email: 'newuser@example.com'
    };

    authService.register.and.returnValue(of(mockResponse));

    component.registerForm.patchValue({
      username: 'newuser',
      email: 'newuser@example.com',
      password: 'password123',
      confirmPassword: 'password123'
    });

    component.onSubmit();

    expect(component.isLoading).toBe(false); // Should be false after completion
  });

  it('should disable submit button when form is invalid', () => {
    const submitButton = fixture.debugElement.nativeElement.querySelector('button[type="submit"]');
    expect(submitButton.disabled).toBe(true);
  });

  it('should enable submit button when form is valid', () => {
    component.registerForm.patchValue({
      username: 'newuser',
      email: 'newuser@example.com',
      password: 'password123',
      confirmPassword: 'password123'
    });
    fixture.detectChanges();

    const submitButton = fixture.debugElement.nativeElement.querySelector('button[type="submit"]');
    expect(submitButton.disabled).toBe(false);
  });

  it('should validate username pattern', () => {
    const usernameControl = component.registerForm.get('username');
    
    usernameControl?.setValue('user@name');
    expect(usernameControl?.hasError('pattern')).toBe(true);
    
    usernameControl?.setValue('valid_username');
    expect(usernameControl?.hasError('pattern')).toBe(false);
  });
});
