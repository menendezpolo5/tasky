/**
 * Task status enum
 */
export enum TaskStatus {
  PENDING = 'PENDING',
  IN_PROGRESS = 'IN_PROGRESS',
  COMPLETED = 'COMPLETED',
  CANCELLED = 'CANCELLED'
}

/**
 * Task model interface
 */
export interface Task {
  id: number;
  title: string;
  description: string;
  status: TaskStatus;
  createdAt: string;
  updatedAt: string;
  assignedUserId: number;
  assignedUsername: string;
}

/**
 * Task creation/update model
 */
export interface TaskForm {
  title: string;
  description: string;
  status: TaskStatus;
}

/**
 * Task statistics model
 */
export interface TaskStatistics {
  [key: string]: number;
}
