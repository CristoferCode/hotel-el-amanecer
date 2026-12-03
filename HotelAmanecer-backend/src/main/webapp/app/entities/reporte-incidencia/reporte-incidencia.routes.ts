import { Routes } from '@angular/router';

import { ASC } from 'app/config';
import { userRouteAccessService } from 'app/core/auth';

import ReporteIncidenciaResolve from './route/reporte-incidencia-routing-resolve.service';

const reporteIncidenciaRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/reporte-incidencia').then(m => m.ReporteIncidencia),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/reporte-incidencia-detail').then(m => m.ReporteIncidenciaDetail),
    resolve: {
      reporteIncidencia: ReporteIncidenciaResolve,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/reporte-incidencia-update').then(m => m.ReporteIncidenciaUpdate),
    resolve: {
      reporteIncidencia: ReporteIncidenciaResolve,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/reporte-incidencia-update').then(m => m.ReporteIncidenciaUpdate),
    resolve: {
      reporteIncidencia: ReporteIncidenciaResolve,
    },
    canActivate: [userRouteAccessService],
  },
];

export default reporteIncidenciaRoute;
