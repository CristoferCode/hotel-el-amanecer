import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { IHabitacion } from '../habitacion.model';
import { HabitacionService } from '../service/habitacion.service';

const habitacionResolve = (route: ActivatedRouteSnapshot): Observable<null | IHabitacion> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(HabitacionService);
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

export default habitacionResolve;
