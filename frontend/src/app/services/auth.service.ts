import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { BehaviorSubject, Observable, throwError } from 'rxjs';
import { catchError, map, tap } from 'rxjs/operators';
import { Router } from '@angular/router';
import { User, UserRegistrationDto, UserLoginDto, JwtResponseDto } from '../models/user.model';

/**
 * Authentication service for handling user authentication
 */
@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly API_URL = 'http://localhost:8080/api';
  private currentUserSubject = new BehaviorSubject<User | null>(null);
  public currentUser$ = this.currentUserSubject.asObservable();

  constructor(
    private http: HttpClient,
    private router: Router
  ) {
    // Check if user is already logged in
    this.checkStoredAuth();
  }

  /**
   * Register a new user
   * @param userData User registration data
   * @returns Observable of registration response
   */
  register(userData: UserRegistrationDto): Observable<any> {
    return this.http.post(`${this.API_URL}/auth/register`, userData)
      .pipe(
        catchError(this.handleError)
      );
  }

  /**
   * Login user
   * @param loginData User login data
   * @returns Observable of JWT response
   */
  login(loginData: UserLoginDto): Observable<JwtResponseDto> {
    return this.http.post<JwtResponseDto>(`${this.API_URL}/auth/login`, loginData)
      .pipe(
        tap(response => {
          this.storeAuthData(response);
          this.setCurrentUser(response);
        }),
        catchError(this.handleError)
      );
  }

  /**
   * Logout user
   */
  logout(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    this.currentUserSubject.next(null);
    this.router.navigate(['/login']);
  }

  /**
   * Check if user is authenticated
   * @returns boolean indicating authentication status
   */
  isAuthenticated(): boolean {
    const token = this.getToken();
    return !!token && !this.isTokenExpired(token);
  }

  /**
   * Check if user is logged in (alias for isAuthenticated)
   * @returns boolean indicating login status
   */
  isLoggedIn(): boolean {
    return this.isAuthenticated();
  }

  /**
   * Get current user
   * @returns Current user or null
   */
  getCurrentUser(): User | null {
    return this.currentUserSubject.value;
  }

  /**
   * Get stored JWT token
   * @returns JWT token or null
   */
  getToken(): string | null {
    return localStorage.getItem('token');
  }

  /**
   * Validate stored token
   * @returns Observable of validation result
   */
  validateStoredToken(): Observable<any> {
    const token = this.getToken();
    if (!token) {
      return throwError(() => new Error('No token found'));
    }

    return this.http.post(`${this.API_URL}/auth/validate`, { token })
      .pipe(
        tap((response: any) => {
          if (response.valid) {
            this.setCurrentUserFromResponse(response);
          } else {
            this.logout();
          }
        }),
        catchError(this.handleError)
      );
  }

  /**
   * Validate a specific token
   * @param token JWT token to validate
   * @returns Observable of validation result
   */
  validateToken(token: string): Observable<any> {
    return this.http.post(`${this.API_URL}/auth/validate`, { token })
      .pipe(
        catchError(this.handleError)
      );
  }

  /**
   * Set token in localStorage
   * @param token JWT token
   */
  setToken(token: string): void {
    localStorage.setItem('token', token);
  }

  /**
   * Set current user in localStorage
   * @param user User object
   */
  setCurrentUser(user: User): void {
    localStorage.setItem('currentUser', JSON.stringify(user));
    this.currentUserSubject.next(user);
  }

  /**
   * Store authentication data
   * @param response JWT response
   */
  private storeAuthData(response: JwtResponseDto): void {
    localStorage.setItem('token', response.token);
    localStorage.setItem('user', JSON.stringify({
      id: response.id,
      username: response.username,
      email: response.email
    }));
  }

  /**
   * Set current user from JWT response
   * @param response JWT response
   */
  private setCurrentUser(response: JwtResponseDto): void {
    const user: User = {
      id: response.id,
      username: response.username,
      email: response.email
    };
    this.currentUserSubject.next(user);
  }

  /**
   * Set current user from validation response
   * @param response Validation response
   */
  private setCurrentUserFromResponse(response: any): void {
    const user: User = {
      id: response.userId,
      username: response.username,
      email: response.email
    };
    this.currentUserSubject.next(user);
  }

  /**
   * Check stored authentication data
   */
  private checkStoredAuth(): void {
    const token = this.getToken();
    const userStr = localStorage.getItem('user');

    if (token && userStr && !this.isTokenExpired(token)) {
      try {
        const user = JSON.parse(userStr);
        this.currentUserSubject.next(user);
      } catch (error) {
        console.error('Error parsing stored user data:', error);
        this.logout();
      }
    } else if (token) {
      // Token exists but might be expired, validate it
      this.validateStoredToken().subscribe({
        error: () => this.logout()
      });
    }
  }

  /**
   * Check if token is expired
   * @param token JWT token
   * @returns boolean indicating if token is expired
   */
  private isTokenExpired(token: string): boolean {
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      const currentTime = Date.now() / 1000;
      return payload.exp < currentTime;
    } catch (error) {
      return true;
    }
  }

  /**
   * Handle HTTP errors
   * @param error HTTP error response
   * @returns Observable error
   */
  private handleError(error: HttpErrorResponse): Observable<never> {
    let errorMessage = 'An unexpected error occurred';
    
    if (error.error instanceof ErrorEvent) {
      // Client-side error
      errorMessage = error.error.message;
    } else {
      // Server-side error
      if (error.error && error.error.error) {
        errorMessage = error.error.error;
      } else if (error.status === 401) {
        errorMessage = 'Invalid credentials';
      } else if (error.status === 403) {
        errorMessage = 'Access denied';
      } else if (error.status === 404) {
        errorMessage = 'Resource not found';
      } else if (error.status >= 500) {
        errorMessage = 'Server error. Please try again later.';
      }
    }
    
    return throwError(() => new Error(errorMessage));
  }
}
