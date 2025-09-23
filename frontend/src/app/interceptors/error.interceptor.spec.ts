import { TestBed } from '@angular/core/testing';
import { HttpRequest, HttpHandler, HttpEvent, HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { ErrorInterceptor } from './error.interceptor';
import { AuthService } from '../services/auth.service';

describe('ErrorInterceptor', () => {
  let interceptor: ErrorInterceptor;
  let authService: jasmine.SpyObj<AuthService>;
  let router: jasmine.SpyObj<Router>;
  let nextHandler: jasmine.SpyObj<HttpHandler>;

  beforeEach(() => {
    const authServiceSpy = jasmine.createSpyObj('AuthService', ['logout']);
    const routerSpy = jasmine.createSpyObj('Router', ['navigate']);
    const nextHandlerSpy = jasmine.createSpyObj('HttpHandler', ['handle']);

    TestBed.configureTestingModule({
      providers: [
        ErrorInterceptor,
        { provide: AuthService, useValue: authServiceSpy },
        { provide: Router, useValue: routerSpy }
      ]
    });

    interceptor = TestBed.inject(ErrorInterceptor);
    authService = TestBed.inject(AuthService) as jasmine.SpyObj<AuthService>;
    router = TestBed.inject(Router) as jasmine.SpyObj<Router>;
    nextHandler = TestBed.inject(HttpHandler) as jasmine.SpyObj<HttpHandler>;
  });

  it('should be created', () => {
    expect(interceptor).toBeTruthy();
  });

  it('should pass through successful requests', () => {
    const request = new HttpRequest('GET', '/api/tasks');
    const response = { status: 200 } as HttpEvent<any>;

    nextHandler.handle.and.returnValue(of(response));

    interceptor.intercept(request, nextHandler).subscribe(result => {
      expect(result).toBe(response);
    });

    expect(authService.logout).not.toHaveBeenCalled();
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('should handle 401 Unauthorized error and logout user', () => {
    const request = new HttpRequest('GET', '/api/tasks');
    const error = new HttpErrorResponse({
      status: 401,
      statusText: 'Unauthorized',
      url: '/api/tasks'
    });

    nextHandler.handle.and.returnValue(throwError(() => error));

    interceptor.intercept(request, nextHandler).subscribe({
      next: () => fail('should have failed'),
      error: (err) => {
        expect(err).toBe(error);
        expect(authService.logout).toHaveBeenCalled();
        expect(router.navigate).toHaveBeenCalledWith(['/login']);
      }
    });
  });

  it('should handle 403 Forbidden error and logout user', () => {
    const request = new HttpRequest('GET', '/api/tasks');
    const error = new HttpErrorResponse({
      status: 403,
      statusText: 'Forbidden',
      url: '/api/tasks'
    });

    nextHandler.handle.and.returnValue(throwError(() => error));

    interceptor.intercept(request, nextHandler).subscribe({
      next: () => fail('should have failed'),
      error: (err) => {
        expect(err).toBe(error);
        expect(authService.logout).toHaveBeenCalled();
        expect(router.navigate).toHaveBeenCalledWith(['/login']);
      }
    });
  });

  it('should handle 500 Internal Server Error', () => {
    const request = new HttpRequest('GET', '/api/tasks');
    const error = new HttpErrorResponse({
      status: 500,
      statusText: 'Internal Server Error',
      url: '/api/tasks'
    });

    nextHandler.handle.and.returnValue(throwError(() => error));

    interceptor.intercept(request, nextHandler).subscribe({
      next: () => fail('should have failed'),
      error: (err) => {
        expect(err).toBe(error);
        expect(authService.logout).not.toHaveBeenCalled();
        expect(router.navigate).not.toHaveBeenCalled();
      }
    });
  });

  it('should handle 400 Bad Request error', () => {
    const request = new HttpRequest('POST', '/api/tasks');
    const error = new HttpErrorResponse({
      status: 400,
      statusText: 'Bad Request',
      url: '/api/tasks',
      error: { message: 'Validation failed' }
    });

    nextHandler.handle.and.returnValue(throwError(() => error));

    interceptor.intercept(request, nextHandler).subscribe({
      next: () => fail('should have failed'),
      error: (err) => {
        expect(err).toBe(error);
        expect(authService.logout).not.toHaveBeenCalled();
        expect(router.navigate).not.toHaveBeenCalled();
      }
    });
  });

  it('should handle 404 Not Found error', () => {
    const request = new HttpRequest('GET', '/api/tasks/999');
    const error = new HttpErrorResponse({
      status: 404,
      statusText: 'Not Found',
      url: '/api/tasks/999'
    });

    nextHandler.handle.and.returnValue(throwError(() => error));

    interceptor.intercept(request, nextHandler).subscribe({
      next: () => fail('should have failed'),
      error: (err) => {
        expect(err).toBe(error);
        expect(authService.logout).not.toHaveBeenCalled();
        expect(router.navigate).not.toHaveBeenCalled();
      }
    });
  });

  it('should handle network error', () => {
    const request = new HttpRequest('GET', '/api/tasks');
    const error = new HttpErrorResponse({
      status: 0,
      statusText: 'Unknown Error',
      url: '/api/tasks'
    });

    nextHandler.handle.and.returnValue(throwError(() => error));

    interceptor.intercept(request, nextHandler).subscribe({
      next: () => fail('should have failed'),
      error: (err) => {
        expect(err).toBe(error);
        expect(authService.logout).not.toHaveBeenCalled();
        expect(router.navigate).not.toHaveBeenCalled();
      }
    });
  });

  it('should not logout for auth endpoints on 401/403', () => {
    const loginRequest = new HttpRequest('POST', '/api/auth/login');
    const error = new HttpErrorResponse({
      status: 401,
      statusText: 'Unauthorized',
      url: '/api/auth/login'
    });

    nextHandler.handle.and.returnValue(throwError(() => error));

    interceptor.intercept(loginRequest, nextHandler).subscribe({
      next: () => fail('should have failed'),
      error: (err) => {
        expect(err).toBe(error);
        expect(authService.logout).not.toHaveBeenCalled();
        expect(router.navigate).not.toHaveBeenCalled();
      }
    });
  });

  it('should handle error with custom error message', () => {
    const request = new HttpRequest('GET', '/api/tasks');
    const error = new HttpErrorResponse({
      status: 400,
      statusText: 'Bad Request',
      url: '/api/tasks',
      error: { message: 'Custom error message' }
    });

    nextHandler.handle.and.returnValue(throwError(() => error));

    interceptor.intercept(request, nextHandler).subscribe({
      next: () => fail('should have failed'),
      error: (err) => {
        expect(err).toBe(error);
        expect(err.error.message).toBe('Custom error message');
      }
    });
  });
});
