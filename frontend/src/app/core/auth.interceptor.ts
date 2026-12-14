import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';
import { NotificationService } from './notification.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const notifications = inject(NotificationService);

  // X-Requested-With : Spring Security repond alors 401 sans en-tete WWW-Authenticate,
  // ce qui evite la boite de dialogue native du navigateur.
  let headers = req.headers.set('X-Requested-With', 'XMLHttpRequest');
  const token = auth.token();
  if (token && !headers.has('Authorization')) {
    headers = headers.set('Authorization', `Basic ${token}`);
  }

  const isLoginCall = req.url.endsWith('/api/auth/me') && req.headers.has('Authorization');

  return next(req.clone({ headers })).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse && !isLoginCall) {
        if (error.status === 401) {
          auth.logout();
          notifications.error('Session expirée, veuillez vous reconnecter.');
        } else if (error.status === 403) {
          notifications.error("Vous n'avez pas les droits pour effectuer cette action.");
        } else if (error.status === 0) {
          notifications.error('Serveur injoignable. Le back-end est-il démarré ?');
        }
      }
      return throwError(() => error);
    }),
  );
};
