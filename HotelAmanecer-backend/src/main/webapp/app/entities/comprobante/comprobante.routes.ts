import { Routes } from '@angular/router';

import { ASC } from 'app/config';
import { userRouteAccessService } from 'app/core/auth';

import ComprobanteResolve from './route/comprobante-routing-resolve.service';

const comprobanteRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/comprobante').then(m => m.Comprobante),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/comprobante-detail').then(m => m.ComprobanteDetail),
    resolve: {
      comprobante: ComprobanteResolve,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/comprobante-update').then(m => m.ComprobanteUpdate),
    resolve: {
      comprobante: ComprobanteResolve,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/comprobante-update').then(m => m.ComprobanteUpdate),
    resolve: {
      comprobante: ComprobanteResolve,
    },
    canActivate: [userRouteAccessService],
  },
];

export default comprobanteRoute;
