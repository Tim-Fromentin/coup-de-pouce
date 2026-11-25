import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';
import { ApiError } from './api-error';

export const UNREACHABLE_MESSAGE =
  'Le service est momentanément indisponible. Vérifiez votre connexion, puis réessayez dans quelques instants.';
export const INVALID_REQUEST_MESSAGE =
  'Certaines informations sont incorrectes. Vérifiez le formulaire, puis réessayez.';
export const UNEXPECTED_MESSAGE =
  'Une erreur inattendue est survenue. Merci de réessayer dans quelques instants.';

export const TOO_MANY_REQUESTS_MESSAGE =
  'Vous avez fait trop de demandes en peu de temps. Merci de patienter quelques minutes avant de réessayer.';

// Statuts dont le detail est écrit en français par notre back
const STATUSES_WITH_BACK_MESSAGE = [404, 409, 410];

interface ProblemDetail {
  status?: number;
  title?: string;
  detail?: string;
}

export const errorInterceptor: HttpInterceptorFn = (req, next) =>
  next(req).pipe(catchError((error: unknown) => throwError(() => toApiError(error))));

function toApiError(error: unknown): ApiError {
  if (!(error instanceof HttpErrorResponse)) {
    return new ApiError(0, UNEXPECTED_MESSAGE);
  }
  if (error.status === 0) {
    return new ApiError(0, UNREACHABLE_MESSAGE);
  }

  const problem = error.error as ProblemDetail | null;
  if (STATUSES_WITH_BACK_MESSAGE.includes(error.status) && typeof problem?.detail === 'string') {
    return new ApiError(error.status, problem.detail);
  }
  if (error.status === 400) {
    return new ApiError(400, INVALID_REQUEST_MESSAGE);
  }
  if (error.status === 429) {
    return new ApiError(429, TOO_MANY_REQUESTS_MESSAGE);
  }
  return new ApiError(error.status, UNEXPECTED_MESSAGE);
}
