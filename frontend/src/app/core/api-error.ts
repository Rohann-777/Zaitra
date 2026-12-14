import { HttpErrorResponse } from '@angular/common/http';
import { ApiError } from './models';

/** Message lisible a partir d'une erreur HTTP renvoyee par GlobalExceptionHandler. */
export function apiErrorMessage(error: unknown, fallback = 'Une erreur est survenue.'): string {
  if (error instanceof HttpErrorResponse) {
    const body = error.error as Partial<ApiError> | null;
    if (body && typeof body === 'object' && body.message) {
      return body.message;
    }
    if (error.status === 0) return 'Serveur injoignable.';
    if (error.status === 401) return 'Identifiants invalides.';
    if (error.status === 403) return 'Action non autorisée pour votre rôle.';
    if (error.status === 404) return 'Ressource introuvable.';
  }
  return fallback;
}

/** Erreurs de validation par champ (MethodArgumentNotValidException). */
export function apiValidationErrors(error: unknown): Record<string, string> {
  if (error instanceof HttpErrorResponse) {
    const body = error.error as Partial<ApiError> | null;
    if (body && typeof body === 'object' && body.validationErrors) {
      return body.validationErrors;
    }
  }
  return {};
}
