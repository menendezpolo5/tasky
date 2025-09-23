import { TestBed } from '@angular/core/testing';
import { HttpRequest, HttpHandler, HttpEvent } from '@angular/common/http';
import { of } from 'rxjs';
import { AuthInterceptor } from './auth.interceptor';
import { AuthService } from '../services/auth.service';

describe('AuthInterceptor', () => {
  let interceptor: AuthInterceptor;
  let authService: jasmine.SpyObj<AuthService>;
  let nextHandler: jasmine.SpyObj<HttpHandler>;

  beforeEach(() => {
    const authServiceSpy = jasmine.createSpyObj('AuthService', ['getToken']);
    const nextHandlerSpy = jasmine.createSpyObj('HttpHandler', ['handle']);

    TestBed.configureTestingModule({
      providers: [
        AuthInterceptor,
        { provide: AuthService, useValue: authServiceSpy }
      ]
    });

    interceptor = TestBed.inject(AuthInterceptor);
    authService = TestBed.inject(AuthService) as jasmine.SpyObj<AuthService>;
    nextHandler = TestBed.inject(HttpHandler) as jasmine.SpyObj<HttpHandler>;
  });

  it('should be created', () => {
    expect(interceptor).toBeTruthy();
  });

  it('should add Authorization header when token exists', () => {
    const token = 'mock-jwt-token';
    const request = new HttpRequest('GET', '/api/tasks');
    const expectedRequest = request.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });

    authService.getToken.and.returnValue(token);
    nextHandler.handle.and.returnValue(of({} as HttpEvent<any>));

    interceptor.intercept(request, nextHandler).subscribe();

    expect(authService.getToken).toHaveBeenCalled();
    expect(nextHandler.handle).toHaveBeenCalledWith(expectedRequest);
  });

  it('should not add Authorization header when token does not exist', () => {
    const request = new HttpRequest('GET', '/api/tasks');

    authService.getToken.and.returnValue(null);
    nextHandler.handle.and.returnValue(of({} as HttpEvent<any>));

    interceptor.intercept(request, nextHandler).subscribe();

    expect(authService.getToken).toHaveBeenCalled();
    expect(nextHandler.handle).toHaveBeenCalledWith(request);
  });

  it('should not add Authorization header for auth endpoints', () => {
    const loginRequest = new HttpRequest('POST', '/api/auth/login');
    const registerRequest = new HttpRequest('POST', '/api/auth/register');

    authService.getToken.and.returnValue('mock-token');
    nextHandler.handle.and.returnValue(of({} as HttpEvent<any>));

    interceptor.intercept(loginRequest, nextHandler).subscribe();
    interceptor.intercept(registerRequest, nextHandler).subscribe();

    expect(nextHandler.handle).toHaveBeenCalledWith(loginRequest);
    expect(nextHandler.handle).toHaveBeenCalledWith(registerRequest);
  });

  it('should handle requests with existing headers', () => {
    const token = 'mock-jwt-token';
    const request = new HttpRequest('GET', '/api/tasks', null, {
      headers: {
        'Content-Type': 'application/json'
      }
    });

    authService.getToken.and.returnValue(token);
    nextHandler.handle.and.returnValue(of({} as HttpEvent<any>));

    interceptor.intercept(request, nextHandler).subscribe();

    const expectedRequest = request.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });

    expect(nextHandler.handle).toHaveBeenCalledWith(expectedRequest);
  });

  it('should handle empty token string', () => {
    const request = new HttpRequest('GET', '/api/tasks');

    authService.getToken.and.returnValue('');
    nextHandler.handle.and.returnValue(of({} as HttpEvent<any>));

    interceptor.intercept(request, nextHandler).subscribe();

    expect(nextHandler.handle).toHaveBeenCalledWith(request);
  });

  it('should handle undefined token', () => {
    const request = new HttpRequest('GET', '/api/tasks');

    authService.getToken.and.returnValue(undefined);
    nextHandler.handle.and.returnValue(of({} as HttpEvent<any>));

    interceptor.intercept(request, nextHandler).subscribe();

    expect(nextHandler.handle).toHaveBeenCalledWith(request);
  });
});
