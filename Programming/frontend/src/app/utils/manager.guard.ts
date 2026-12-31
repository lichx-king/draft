import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { map } from 'rxjs';
import { AuthService } from '../services/auth.service';

/*
 * Coupling:
 *   - AuthService: Data coupling. Calls checkSession(), which takes no argument.
 * Cohesion: Functional. Lets a route open only for a logged-in manager.
 */
export const managerGuard: CanActivateFn = () => {
  const router = inject(Router);
  return inject(AuthService)
    .checkSession()
    .pipe(map((loggedIn) => loggedIn || router.createUrlTree(['/manager/login'])));
};
