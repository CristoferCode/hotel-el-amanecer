import { Routes } from '@angular/router';

import { ASC } from 'app/config';
import { userRouteAccessService } from 'app/core/auth';

import HabitacionResolve from './route/habitacion-routing-resolve.service';

const habitacionRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/habitacion').then(m => m.Habitacion),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/habitacion-detail').then(m => m.HabitacionDetail),
    resolve: {
      habitacion: HabitacionResolve,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/habitacion-update').then(m => m.HabitacionUpdate),
    resolve: {
      habitacion: HabitacionResolve,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/habitacion-update').then(m => m.HabitacionUpdate),
    resolve: {
      habitacion: HabitacionResolve,
    },
    canActivate: [userRouteAccessService],
  },
];

export default habitacionRoute;
