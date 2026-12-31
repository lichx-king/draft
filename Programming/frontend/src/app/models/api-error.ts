import { HttpErrorResponse } from '@angular/common/http';

/*
 * Coupling:
 *   - ErrorResponse (backend): Data coupling. Mirrors the JSON body of an error answer.
 * Cohesion: Functional. Describes an error answer and reads its message.
 */
/** JSON body of every error answer (server class ErrorResponse). */
export interface ApiError {
  code: string;
  message: string;
  fieldErrors?: Record<string, string> | null;
  details?: unknown;
}

/** Returns the ErrorResponse message of a failed request, or a fallback text. */
export function errorMessage(response: HttpErrorResponse, fallback: string): string {
  const body = response?.error as Partial<ApiError> | null;
  return body && typeof body.message === 'string' && body.code ? body.message : fallback;
}

/** Returns the message of each wrong field of a product form, or an empty object. */
export function fieldErrors(response: HttpErrorResponse): Record<string, string> {
  const body = response?.error as Partial<ApiError> | null;
  return body?.code === 'VALIDATION_ERROR' && body.details ? (body.details as Record<string, string>) : {};
}
