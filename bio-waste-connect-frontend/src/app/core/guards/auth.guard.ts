import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const authGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (!authService.isAuthenticated()) {
    router.navigate(['/login']);
    return false;
  }

  const expectedRoles = route.data?.['roles'] as string[];
  if (expectedRoles && expectedRoles.length > 0) {
    const role = authService.userRole();
    if (!role || !expectedRoles.includes(role)) {
      // Role mismatch: redirect to their respective landing page
      if (role === 'USER') {
        router.navigate(['/user/dashboard']);
      } else if (role === 'VENDOR') {
        router.navigate(['/vendor/dashboard']);
      } else if (role === 'ADMIN') {
        router.navigate(['/admin/dashboard']);
      } else {
        router.navigate(['/login']);
      }
      return false;
    }
  }

  return true;
};
