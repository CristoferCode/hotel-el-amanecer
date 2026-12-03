import { Routes } from '@angular/router';

import { ASC } from 'app/config';
import { userRouteAccessService } from 'app/core/auth';

import UsuarioTemporalResolve from './route/usuario-temporal-routing-resolve.service';

const usuarioTemporalRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/usuario-temporal').then(m => m.UsuarioTemporal),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/usuario-temporal-detail').then(m => m.UsuarioTemporalDetail),
    resolve: {
      usuarioTemporal: UsuarioTemporalResolve,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/usuario-temporal-update').then(m => m.UsuarioTemporalUpdate),
    resolve: {
      usuarioTemporal: UsuarioTemporalResolve,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/usuario-temporal-update').then(m => m.UsuarioTemporalUpdate),
    resolve: {
      usuarioTemporal: UsuarioTemporalResolve,
    },
    canActivate: [userRouteAccessService],
  },
];

export default usuarioTemporalRoute;
