import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, catchError, map, of, tap } from 'rxjs';

/*
 * Coupling:
 *   - AuthController (backend, HTTP): Data coupling. Sends only the email and the password.
 *   - Header: Common coupling. Header reads the public mutable field loggedIn, which any
 *     other class could also change.
 * Cohesion: Functional. login(), logout() and checkSession() keep the login state of the manager.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly baseUrl = '/api/auth';
  loggedIn = false;

  constructor(private http: HttpClient) {}

  login(email: string, password: string): Observable<unknown> {
    return this.http
      .post(`${this.baseUrl}/login`, { email, password })
      .pipe(tap(() => (this.loggedIn = true)));
  }

  logout(): Observable<unknown> {
    return this.http
      .post(`${this.baseUrl}/logout`, null)
      .pipe(tap(() => (this.loggedIn = false)));
  }

  /** Asks the backend every time, so an expired session is noticed. */
  checkSession(): Observable<boolean> {
    return this.http.get(`${this.baseUrl}/me`).pipe(
      map(() => true),
      catchError(() => of(false)),
      tap((loggedIn) => (this.loggedIn = loggedIn)),
    );
  }
}
