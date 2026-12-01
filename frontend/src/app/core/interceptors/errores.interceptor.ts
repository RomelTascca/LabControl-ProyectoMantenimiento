import { environment } from '../../../environments/environment';
import {
  HttpErrorResponse,
  HttpInterceptorFn
} from '@angular/common/http';

import { catchError, throwError } from 'rxjs';

function esObjeto(valor: unknown): valor is Record<string, unknown> {
  return valor !== null
    && typeof valor === 'object'
    && !Array.isArray(valor);
}

function obtenerMensaje(error: HttpErrorResponse): string {

  if (error.status === 0) {
    return 'No se pudo conectar con la API.';
  }

  const cuerpo: unknown = error.error;

  const mensajeBackend = esObjeto(cuerpo)
    && typeof cuerpo['mensaje'] === 'string'
      ? cuerpo['mensaje']
      : '';

  const campos = esObjeto(cuerpo)
    ? cuerpo['campos']
    : null;

  if (error.status === 400 && esObjeto(campos)) {
    const detalles = Object.entries(campos)
      .filter(([, valor]) => typeof valor === 'string')
      .map(([campo, valor]) => `${campo}: ${valor}`)
      .join(' · ');

    if (detalles) {
      return mensajeBackend
        ? `${mensajeBackend}. ${detalles}`
        : detalles;
    }
  }

  // No mostramos detalles internos de fallos del servidor.
  if (error.status >= 500) {
    return 'Ocurrió un error en el servidor. Inténtalo nuevamente.';
  }

  if (mensajeBackend) {
    return mensajeBackend;
  }

  switch (error.status) {
    case 400:
      return 'Los datos enviados no son válidos. Revisa el formulario.';

    case 401:
      return 'Debes iniciar sesión con credenciales válidas.';

    case 403:
      return 'No tienes permiso para esta operación.';

    case 404:
      return 'El registro solicitado no existe.';

    case 409:
      return 'La operación entra en conflicto con los datos existentes.';

    default:
      return 'No se pudo completar la operación.';
  }
}

export const erroresInterceptor: HttpInterceptorFn = (request, next) => {

  const esApi = request.url.startsWith(
    `${environment.apiUrl}/`
  );

  if (!esApi) {
    return next(request);
  }

  return next(request).pipe(
    catchError((error: unknown) => {

      if (!(error instanceof HttpErrorResponse)) {
        return throwError(() => error);
      }

      const cuerpo: unknown = error.error;

      const datosOriginales = esObjeto(cuerpo)
        ? cuerpo
        : {};

      const errorNormalizado = new HttpErrorResponse({
        error: {
          ...datosOriginales,
          mensaje: obtenerMensaje(error)
        },
        headers: error.headers,
        status: error.status,
        statusText: error.statusText,
        url: error.url ?? undefined
      });

      return throwError(() => errorNormalizado);
    })
  );
};