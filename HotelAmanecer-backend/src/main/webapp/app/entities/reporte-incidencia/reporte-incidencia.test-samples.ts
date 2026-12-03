import dayjs from 'dayjs/esm';

import { IReporteIncidencia, NewReporteIncidencia } from './reporte-incidencia.model';

export const sampleWithRequiredData: IReporteIncidencia = {
  id: 14725,
  tipoIncidencia: 'RESERVA',
  mensaje: 'faraway mosh',
  estadoRevision: 'EN_PROCESO',
};

export const sampleWithPartialData: IReporteIncidencia = {
  id: 20439,
  tipoIncidencia: 'SISTEMA',
  mensaje: 'sternly inconsequential ah',
  estadoRevision: 'RESUELTO',
  fechaCreacion: dayjs('2026-11-24T03:04'),
  usuarioModificacion: 'um',
  fechaModificacion: dayjs('2026-11-23T07:50'),
};

export const sampleWithFullData: IReporteIncidencia = {
  id: 26968,
  tipoIncidencia: 'SISTEMA',
  mensaje: 'stay truly timely',
  estadoRevision: 'EN_PROCESO',
  usuarioCreacion: 'out faithfully because',
  fechaCreacion: dayjs('2026-11-24T00:37'),
  usuarioModificacion: 'making',
  fechaModificacion: dayjs('2026-11-23T15:17'),
};

export const sampleWithNewData: NewReporteIncidencia = {
  tipoIncidencia: 'OTRO',
  mensaje: 'cooperative',
  estadoRevision: 'EN_PROCESO',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
