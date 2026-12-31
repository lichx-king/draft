import { HttpErrorResponse } from '@angular/common/http';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../services/auth.service';

/*
 * Coupling:
 *   - AuthService: Data coupling. logIn() passes only the email and the password.
 * Cohesion: Functional. One form with one action: log in.
 */
@Component({
  selector: 'app-login-screen',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h1 class="screen-title">Staff Login</h1>
    <form class="login" #form="ngForm" (ngSubmit)="logIn()">
      <label>
        Email
        <input name="email" type="email" autocomplete="username" required [(ngModel)]="email" />
      </label>
      <label>
        Password
        <input name="password" type="password" autocomplete="current-password" required [(ngModel)]="password" />
      </label>
      @if (error) {
        <p class="error" role="alert">{{ error }}</p>
      }
      <button type="submit" [disabled]="form.invalid || submitting">Log in</button>
    </form>
  `,
  styles: `
    .login { display: flex; flex-direction: column; gap: 16px; width: 100%; max-width: 360px; margin: 24px auto; padding: 24px; background: var(--bg-surface); border: 1px solid var(--border-default); border-radius: 8px; }
    label { display: flex; flex-direction: column; gap: 4px; font-weight: 500; }
    input { padding: 8px 12px; border: 1px solid var(--border-strong); border-radius: 4px; font: inherit; }
    .error { margin: 0; padding: 8px 12px; color: var(--danger); background: var(--danger-subtle); border-radius: 4px; }
    button { padding: 8px 16px; color: var(--text-on-primary); background: var(--primary); border: 0; border-radius: 4px; font: inherit; font-weight: 500; cursor: pointer; }
    button:hover:enabled { background: var(--primary-hover); }
    button:disabled { background: var(--text-disabled); cursor: not-allowed; }
  `,
})
export class LoginScreen {
  email = '';
  password = '';
  error = '';
  submitting = false;

  constructor(private auth: AuthService, private router: Router) {}

  logIn(): void {
    this.submitting = true;
    this.error = '';
    this.auth.login(this.email, this.password).subscribe({
      next: () => this.router.navigateByUrl('/manager/products'),
      error: (response: HttpErrorResponse) => {
        this.submitting = false;
        this.error =
          response.status === 401 ? 'Incorrect email or password.' : 'Cannot log in right now. Please try again.';
      },
    });
  }
}
