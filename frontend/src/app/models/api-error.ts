import { HttpErrorResponse } from '@angular/common/http';

/** JSON body of every error answer (server class ErrorResponse). */
export interface ApiError {
  code: string;
  message: string;
  fieldErrors?: Record<string, string> | null;
}

/** Returns the ErrorResponse message of a failed request, or a fallback text. */
export function errorMessage(response: HttpErrorResponse, fallback: string): string {
  const body = response?.error as Partial<ApiError> | null;
  return body && typeof body.message === 'string' && body.code ? body.message : fallback;
}
