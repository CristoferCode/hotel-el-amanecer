import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { UsuarioTemporalService } from '../service/usuario-temporal.service';
import { IUsuarioTemporal } from '../usuario-temporal.model';

const usuarioTemporalResolve = (route: ActivatedRouteSnapshot): Observable<null | IUsuarioTemporal> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(UsuarioTemporalService);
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

export default usuarioTemporalResolve;
