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
export interface UserRegistrationDto {
  username: string;
  email: string;
  password: string;
}

/**
 * User login model
 */
export interface UserLoginDto {
  usernameOrEmail: string;
  password: string;
}

/**
 * JWT response model
 */
export interface JwtResponseDto {
  token: string;
  type: string;
  id: number;
  username: string;
  email: string;
}
