import { Routes } from '@angular/router';

import { ASC } from 'app/config';
import { userRouteAccessService } from 'app/core/auth';

import TelefonoPersonaResolve from './route/telefono-persona-routing-resolve.service';

const telefonoPersonaRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/telefono-persona').then(m => m.TelefonoPersona),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/telefono-persona-detail').then(m => m.TelefonoPersonaDetail),
    resolve: {
      telefonoPersona: TelefonoPersonaResolve,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/telefono-persona-update').then(m => m.TelefonoPersonaUpdate),
    resolve: {
      telefonoPersona: TelefonoPersonaResolve,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/telefono-persona-update').then(m => m.TelefonoPersonaUpdate),
    resolve: {
      telefonoPersona: TelefonoPersonaResolve,
    },
    canActivate: [userRouteAccessService],
  },
];

export default telefonoPersonaRoute;
