import { Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'user-management',
    title: 'userManagement.home.title',
    loadChildren: () => import('./admin/user-management/user-management.routes'),
  },
  {
    path: 'authority',
    title: 'elHotelAmanecerApp.adminAuthority.home.title',
    loadChildren: () => import('./admin/authority/authority.routes'),
  },
  {
    path: 'correo-validacion',
    title: 'elHotelAmanecerApp.correoValidacion.home.title',
    loadChildren: () => import('./correo-validacion/correo-validacion.routes'),
  },
  {
    path: 'usuario-temporal',
    title: 'elHotelAmanecerApp.usuarioTemporal.home.title',
    loadChildren: () => import('./usuario-temporal/usuario-temporal.routes'),
  },
  {
    path: 'usuario',
    title: 'elHotelAmanecerApp.usuario.home.title',
    loadChildren: () => import('./usuario/usuario.routes'),
  },
  {
    path: 'documento-persona',
    title: 'elHotelAmanecerApp.documentoPersona.home.title',
    loadChildren: () => import('./documento-persona/documento-persona.routes'),
  },
  {
    path: 'telefono-persona',
    title: 'elHotelAmanecerApp.telefonoPersona.home.title',
    loadChildren: () => import('./telefono-persona/telefono-persona.routes'),
  },
  {
    path: 'reporte-incidencia',
    title: 'elHotelAmanecerApp.reporteIncidencia.home.title',
    loadChildren: () => import('./reporte-incidencia/reporte-incidencia.routes'),
  },
  {
    path: 'habitacion',
    title: 'elHotelAmanecerApp.habitacion.home.title',
    loadChildren: () => import('./habitacion/habitacion.routes'),
  },
  {
    path: 'promocion',
    title: 'elHotelAmanecerApp.promocion.home.title',
    loadChildren: () => import('./promocion/promocion.routes'),
  },
  {
    path: 'reserva',
    title: 'elHotelAmanecerApp.reserva.home.title',
    loadChildren: () => import('./reserva/reserva.routes'),
  },
  {
    path: 'pago',
    title: 'elHotelAmanecerApp.pago.home.title',
    loadChildren: () => import('./pago/pago.routes'),
  },
  {
    path: 'comprobante',
    title: 'elHotelAmanecerApp.comprobante.home.title',
    loadChildren: () => import('./comprobante/comprobante.routes'),
  },
  // jhipster-needle-add-entity-route - JHipster will add entity modules routes here
];

export default routes;
