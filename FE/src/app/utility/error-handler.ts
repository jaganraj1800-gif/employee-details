import { HttpErrorResponse } from '@angular/common/http';
import { AppError } from '../models/employee';

/**
 * Translates a raw HttpErrorResponse into a structured, user-friendly AppError object.
 */
export function parseError(error: HttpErrorResponse): AppError {
  let userMessage = 'An unexpected error occurred. Please check details and try again.';
  const status = error.status;

  if (error.error instanceof ErrorEvent) {
    // Client-side / network connection issues
    userMessage = `Network error: ${error.error.message}`;
  } else {
    // Server-side response errors
    switch (status) {
      case 0:
        userMessage = 'The server is unreachable. Please verify your internet connection or try again later.';
        break;
      case 400:
        userMessage = error.error?.message || 'Validation failed. Please verify that all input details are correct.';
        break;
      case 404:
        userMessage = error.error?.message || 'Requested employee information could not be found.';
        break;
      case 409:
        userMessage = error.error?.message || 'An employee with this code already exists.';
        break;
      case 500:
        userMessage = 'An internal server error occurred on our end. Please try again later.';
        break;
      default:
        if (error.error?.error === 'Conflict') {
          userMessage = error.error?.message || 'An employee with this code already exists.';
        } else {
          userMessage = error.error?.message || userMessage;
        }
        break;
    }
  }

  return {
    status,
    message: userMessage,
    originalError: error,
  };
}
