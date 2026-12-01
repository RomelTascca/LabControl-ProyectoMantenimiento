import { environment } from '../../../environments/environment';
import { inject } from '@angular/core';

import {
  HttpErrorResponse,
  HttpInterceptorFn
} from '@angular/common/http';

import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { AuthService } from '../services/auth.service';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const esApi = request.url.startsWith(
    `${environment.apiUrl}/`
  );

  const esPeticionPublica =
    request.method === 'POST'
    && (
      request.url === `${environment.apiUrl}/auth/login`
      || request.url ===
        `${environment.apiUrl}/usuarios/registro`
    );

  if (!esApi || esPeticionPublica) {
    return next(request);
  }

  const token = auth.obtenerToken();

  if (!token) {
    auth.cerrarSesion();
    void router.navigateByUrl('/login');

    return throwError(() => new HttpErrorResponse({
      status: 401,
      statusText: 'Debes iniciar sesión'
    }));
  }

  const requestConToken = request.clone({
    setHeaders: {
      Authorization: `Bearer ${token}`
    }
  });

  return next(requestConToken).pipe(
    catchError((error: HttpErrorResponse) => {
      if (
        error.status === 401
        && auth.obtenerToken() === token
      ) {
        auth.cerrarSesion();
        void router.navigateByUrl('/login');
      }

      return throwError(() => error);
    })
  );
};