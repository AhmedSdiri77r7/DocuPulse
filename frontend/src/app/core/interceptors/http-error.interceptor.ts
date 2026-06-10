import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { MessageService } from '../services/message.service';

export const httpErrorInterceptor: HttpInterceptorFn = (req, next) => {
  const messageService = inject(MessageService);

  return next(req).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse) {
        const apiMessage =
          typeof error.error === 'object' && error.error && 'message' in error.error
            ? String((error.error as { message?: unknown }).message)
            : null;

        const fallback = `HTTP ${error.status}: ${error.statusText || 'Request failed'}`;
        messageService.error(apiMessage || fallback);
      } else {
        messageService.error('Unexpected error occurred while calling the API.');
      }

      return throwError(() => error);
    })
  );
};
