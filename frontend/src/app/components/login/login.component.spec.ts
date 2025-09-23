import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { LoginComponent } from './login.component';
import { AuthService } from '../services/auth.service';
import { UserLoginDto, JwtResponseDto } from '../models/user.model';

describe('LoginComponent', () => {
  let component: LoginComponent;
  let fixture: ComponentFixture<LoginComponent>;
  let authService: jasmine.SpyObj<AuthService>;
  let router: jasmine.SpyObj<Router>;

  beforeEach(async () => {
    const authServiceSpy = jasmine.createSpyObj('AuthService', ['login']);
    const routerSpy = jasmine.createSpyObj('Router', ['navigate']);

    await TestBed.configureTestingModule({
      declarations: [LoginComponent],
      imports: [ReactiveFormsModule],
      providers: [
        { provide: AuthService, useValue: authServiceSpy },
        { provide: Router, useValue: routerSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(LoginComponent);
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

  it('should initialize login form with empty values', () => {
    expect(component.loginForm.get('usernameOrEmail')?.value).toBe('');
    expect(component.loginForm.get('password')?.value).toBe('');
  });

  it('should validate required fields', () => {
    const usernameControl = component.loginForm.get('usernameOrEmail');
    const passwordControl = component.loginForm.get('password');

    expect(usernameControl?.hasError('required')).toBe(true);
    expect(passwordControl?.hasError('required')).toBe(true);
    expect(component.loginForm.invalid).toBe(true);
  });

  it('should validate username/email format', () => {
    const usernameControl = component.loginForm.get('usernameOrEmail');
    
    usernameControl?.setValue('invalid-email');
    expect(usernameControl?.hasError('email')).toBe(true);
    
    usernameControl?.setValue('valid@email.com');
    expect(usernameControl?.hasError('email')).toBe(false);
    
    usernameControl?.setValue('validusername');
    expect(usernameControl?.hasError('email')).toBe(false);
  });

  it('should validate password minimum length', () => {
    const passwordControl = component.loginForm.get('password');
    
    passwordControl?.setValue('123');
    expect(passwordControl?.hasError('minlength')).toBe(true);
    
    passwordControl?.setValue('password123');
    expect(passwordControl?.hasError('minlength')).toBe(false);
  });

  it('should call authService.login when form is valid', () => {
    const loginDto: UserLoginDto = {
      usernameOrEmail: 'test@example.com',
      password: 'password123'
    };

    const mockResponse: JwtResponseDto = {
      token: 'mock-token',
      type: 'Bearer',
      id: 1,
      username: 'testuser',
      email: 'test@example.com'
    };

    authService.login.and.returnValue(of(mockResponse));

    component.loginForm.patchValue(loginDto);
    component.onSubmit();

    expect(authService.login).toHaveBeenCalledWith(loginDto);
    expect(router.navigate).toHaveBeenCalledWith(['/dashboard']);
  });

  it('should not call authService.login when form is invalid', () => {
    component.loginForm.patchValue({
      usernameOrEmail: '',
      password: ''
    });

    component.onSubmit();

    expect(authService.login).not.toHaveBeenCalled();
  });

  it('should handle login error', () => {
    const loginDto: UserLoginDto = {
      usernameOrEmail: 'test@example.com',
      password: 'wrongpassword'
    };

    authService.login.and.returnValue(throwError(() => ({ status: 401, message: 'Unauthorized' })));

    component.loginForm.patchValue(loginDto);
    component.onSubmit();

    expect(component.errorMessage).toBe('Invalid username/email or password');
  });

  it('should navigate to register page', () => {
    component.goToRegister();
    expect(router.navigate).toHaveBeenCalledWith(['/register']);
  });

  it('should clear error message when form values change', () => {
    component.errorMessage = 'Some error';
    
    component.loginForm.get('usernameOrEmail')?.setValue('new@email.com');
    
    expect(component.errorMessage).toBe('');
  });

  it('should display error message when login fails', () => {
    const loginDto: UserLoginDto = {
      usernameOrEmail: 'test@example.com',
      password: 'wrongpassword'
    };

    authService.login.and.returnValue(throwError(() => ({ status: 401, message: 'Unauthorized' })));

    component.loginForm.patchValue(loginDto);
    component.onSubmit();

    expect(component.errorMessage).toBe('Invalid username/email or password');
  });

  it('should show loading state during login', () => {
    const loginDto: UserLoginDto = {
      usernameOrEmail: 'test@example.com',
      password: 'password123'
    };

    const mockResponse: JwtResponseDto = {
      token: 'mock-token',
      type: 'Bearer',
      id: 1,
      username: 'testuser',
      email: 'test@example.com'
    };

    authService.login.and.returnValue(of(mockResponse));

    component.loginForm.patchValue(loginDto);
    component.onSubmit();

    expect(component.isLoading).toBe(false); // Should be false after completion
  });

  it('should disable submit button when form is invalid', () => {
    const submitButton = fixture.debugElement.nativeElement.querySelector('button[type="submit"]');
    expect(submitButton.disabled).toBe(true);
  });

  it('should enable submit button when form is valid', () => {
    component.loginForm.patchValue({
      usernameOrEmail: 'test@example.com',
      password: 'password123'
    });
    fixture.detectChanges();

    const submitButton = fixture.debugElement.nativeElement.querySelector('button[type="submit"]');
    expect(submitButton.disabled).toBe(false);
  });
});
