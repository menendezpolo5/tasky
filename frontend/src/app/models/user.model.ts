/**
 * User model interface
 */
export interface User {
  id: number;
  username: string;
  email: string;
  createdAt?: string;
  updatedAt?: string;
}

/**
 * User registration model
 */
export interface UserRegistration {
  username: string;
  email: string;
  password: string;
}

/**
 * User login model
 */
export interface UserLogin {
  usernameOrEmail: string;
  password: string;
}

/**
 * JWT response model
 */
export interface JwtResponse {
  token: string;
  type: string;
  id: number;
  username: string;
  email: string;
}
