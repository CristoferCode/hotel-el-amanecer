import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { ICorreoValidacion } from '../correo-validacion.model';
import { CorreoValidacionService } from '../service/correo-validacion.service';

const correoValidacionResolve = (route: ActivatedRouteSnapshot): Observable<null | ICorreoValidacion> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(CorreoValidacionService);
    return service.find(id).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 404) {
          router.navigate(['404']);
        } else {
          router.navigate(['error']);
        }
        return EMPTY;
      }),
    );
  }

  return of(null);
};

export default correoValidacionResolve;
