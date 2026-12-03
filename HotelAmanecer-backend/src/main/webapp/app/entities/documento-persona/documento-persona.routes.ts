import { Routes } from '@angular/router';

import { ASC } from 'app/config';
import { userRouteAccessService } from 'app/core/auth';

import DocumentoPersonaResolve from './route/documento-persona-routing-resolve.service';

const documentoPersonaRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/documento-persona').then(m => m.DocumentoPersona),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/documento-persona-detail').then(m => m.DocumentoPersonaDetail),
    resolve: {
      documentoPersona: DocumentoPersonaResolve,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/documento-persona-update').then(m => m.DocumentoPersonaUpdate),
    resolve: {
      documentoPersona: DocumentoPersonaResolve,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/documento-persona-update').then(m => m.DocumentoPersonaUpdate),
    resolve: {
      documentoPersona: DocumentoPersonaResolve,
    },
    canActivate: [userRouteAccessService],
  },
];

export default documentoPersonaRoute;
