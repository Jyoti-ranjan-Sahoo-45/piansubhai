import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { ToastService } from '../services/toast.service';

export const jwtInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const toastService = inject(ToastService);
  const token = authService.getToken();

  // Standard API headers and Auth Token
  if (token && req.url.startsWith('/api')) {
    req = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
  }

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      // Auto-logout if unauthorized (401) or forbidden (403) from API
      if (error.status === 401 || error.status === 403) {
        authService.logout();
      }
      
      // Extract error message
      let message = 'An unexpected error occurred. Please try again.';
      if (error.error && typeof error.error === 'object') {
        message = error.error.message || error.error.error || message;
      } else if (error.message) {
        message = error.message;
      }
      
      toastService.error(message);
      return throwError(() => error);
    })
  );
};
