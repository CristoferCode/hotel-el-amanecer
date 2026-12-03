import { Routes } from '@angular/router';

import { ASC } from 'app/config';
import { userRouteAccessService } from 'app/core/auth';

import CorreoValidacionResolve from './route/correo-validacion-routing-resolve.service';

const correoValidacionRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/correo-validacion').then(m => m.CorreoValidacion),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/correo-validacion-detail').then(m => m.CorreoValidacionDetail),
    resolve: {
      correoValidacion: CorreoValidacionResolve,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/correo-validacion-update').then(m => m.CorreoValidacionUpdate),
    resolve: {
      correoValidacion: CorreoValidacionResolve,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/correo-validacion-update').then(m => m.CorreoValidacionUpdate),
    resolve: {
      correoValidacion: CorreoValidacionResolve,
    },
    canActivate: [userRouteAccessService],
  },
];

export default correoValidacionRoute;
