import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { AuthService } from './auth.service';
import { UserLoginDto, UserRegistrationDto, JwtResponseDto } from '../models/user.model';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;
  const apiUrl = 'http://localhost:8080/api';

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [AuthService]
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  describe('login', () => {
    it('should login user successfully', () => {
      const loginDto: UserLoginDto = {
        usernameOrEmail: 'testuser',
        password: 'password123'
      };

      const mockResponse: JwtResponseDto = {
        token: 'mock-jwt-token',
        type: 'Bearer',
        id: 1,
        username: 'testuser',
        email: 'test@example.com'
      };

      service.login(loginDto).subscribe(response => {
        expect(response).toEqual(mockResponse);
        expect(service.isLoggedIn()).toBe(true);
        expect(service.getToken()).toBe('mock-jwt-token');
      });

      const req = httpMock.expectOne(`${apiUrl}/auth/login`);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(loginDto);
      req.flush(mockResponse);
    });

    it('should handle login error', () => {
      const loginDto: UserLoginDto = {
        usernameOrEmail: 'invaliduser',
        password: 'wrongpassword'
      };

      service.login(loginDto).subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.status).toBe(401);
          expect(service.isLoggedIn()).toBe(false);
        }
      });

      const req = httpMock.expectOne(`${apiUrl}/auth/login`);
      req.flush('Unauthorized', { status: 401, statusText: 'Unauthorized' });
    });
  });

  describe('register', () => {
    it('should register user successfully', () => {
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

      service.register(registrationDto).subscribe(response => {
        expect(response).toEqual(mockResponse);
      });

      const req = httpMock.expectOne(`${apiUrl}/auth/register`);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(registrationDto);
      req.flush(mockResponse);
    });

    it('should handle registration error for duplicate username', () => {
      const registrationDto: UserRegistrationDto = {
        username: 'existinguser',
        email: 'different@example.com',
        password: 'password123'
      };

      service.register(registrationDto).subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.status).toBe(400);
        }
      });

      const req = httpMock.expectOne(`${apiUrl}/auth/register`);
      req.flush('Username is already taken!', { status: 400, statusText: 'Bad Request' });
    });
  });

  describe('validateToken', () => {
    it('should validate token successfully', () => {
      const mockResponse = {
        valid: true,
        username: 'testuser',
        email: 'test@example.com',
        userId: 1
      };

      service.validateToken('mock-token').subscribe(response => {
        expect(response).toEqual(mockResponse);
      });

      const req = httpMock.expectOne(`${apiUrl}/auth/validate`);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual({ token: 'mock-token' });
      req.flush(mockResponse);
    });

    it('should handle invalid token', () => {
      service.validateToken('invalid-token').subscribe(response => {
        expect(response.valid).toBe(false);
      });

      const req = httpMock.expectOne(`${apiUrl}/auth/validate`);
      req.flush({ valid: false, error: 'Invalid token' });
    });
  });

  describe('logout', () => {
    it('should logout user and clear token', () => {
      // First set a token
      localStorage.setItem('token', 'mock-token');
      expect(service.isLoggedIn()).toBe(true);

      service.logout();
      expect(service.isLoggedIn()).toBe(false);
      expect(service.getToken()).toBeNull();
    });
  });

  describe('isLoggedIn', () => {
    it('should return true when token exists and is valid', () => {
      localStorage.setItem('token', 'mock-token');
      expect(service.isLoggedIn()).toBe(true);
    });

    it('should return false when no token exists', () => {
      localStorage.removeItem('token');
      expect(service.isLoggedIn()).toBe(false);
    });
  });

  describe('getToken', () => {
    it('should return token from localStorage', () => {
      localStorage.setItem('token', 'mock-token');
      expect(service.getToken()).toBe('mock-token');
    });

    it('should return null when no token exists', () => {
      localStorage.removeItem('token');
      expect(service.getToken()).toBeNull();
    });
  });

  describe('getCurrentUser', () => {
    it('should return current user from localStorage', () => {
      const mockUser = {
        id: 1,
        username: 'testuser',
        email: 'test@example.com'
      };
      localStorage.setItem('currentUser', JSON.stringify(mockUser));
      expect(service.getCurrentUser()).toEqual(mockUser);
    });

    it('should return null when no user exists', () => {
      localStorage.removeItem('currentUser');
      expect(service.getCurrentUser()).toBeNull();
    });
  });

  describe('setToken', () => {
    it('should set token in localStorage', () => {
      service.setToken('new-token');
      expect(localStorage.getItem('token')).toBe('new-token');
    });
  });

  describe('setCurrentUser', () => {
    it('should set current user in localStorage', () => {
      const mockUser = {
        id: 1,
        username: 'testuser',
        email: 'test@example.com'
      };
      service.setCurrentUser(mockUser);
      expect(JSON.parse(localStorage.getItem('currentUser') || '{}')).toEqual(mockUser);
    });
  });
});
