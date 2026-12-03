import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { IComprobante } from '../comprobante.model';
import { ComprobanteService } from '../service/comprobante.service';

const comprobanteResolve = (route: ActivatedRouteSnapshot): Observable<null | IComprobante> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(ComprobanteService);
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

export default comprobanteResolve;
