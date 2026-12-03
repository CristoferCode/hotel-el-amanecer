import dayjs from 'dayjs/esm';

import { IPromocion, NewPromocion } from './promocion.model';

export const sampleWithRequiredData: IPromocion = {
  id: 21038,
  codigoPromocion: 'glittering',
  descripcion: 'overplay',
  categoria: 'GENERAL_CUPON',
  tipoDescuento: 'PORCENTAJE',
  valorDescuento: 14141.11,
  fechaInicio: dayjs('2026-11-23'),
  fechaFin: dayjs('2026-11-23'),
  activo: false,
};

export const sampleWithPartialData: IPromocion = {
  id: 11488,
  codigoPromocion: 'above nor per',
  descripcion: 'surge',
  categoria: 'GENERAL_CUPON',
  tipoDescuento: 'PORCENTAJE',
  valorDescuento: 28260.17,
  minNoches: 21144,
  minHuespedes: 9772,
  fechaInicio: dayjs('2026-11-24'),
  fechaFin: dayjs('2026-11-23'),
  activo: true,
  usuarioCreacion: 'rotten',
  usuarioModificacion: 'supposing bitterly hunger',
  fechaModificacion: dayjs('2026-11-23T13:42'),
};

export const sampleWithFullData: IPromocion = {
  id: 9521,
  codigoPromocion: 'glaring tune gallery',
  descripcion: 'delicious unabashedly',
  categoria: 'TEMPORADA',
  tipoDescuento: 'PORCENTAJE',
  valorDescuento: 19763.91,
  minNoches: 7392,
  minHuespedes: 6446,
  fechaInicio: dayjs('2026-11-23'),
  fechaFin: dayjs('2026-11-23'),
  activo: false,
  usuarioCreacion: 'dead',
  fechaCreacion: dayjs('2026-11-23T07:04'),
  usuarioModificacion: 'perspire psst',
  fechaModificacion: dayjs('2026-11-23T15:11'),
};

export const sampleWithNewData: NewPromocion = {
  codigoPromocion: 'or',
  descripcion: 'drat',
  categoria: 'TEMPORADA',
  tipoDescuento: 'MONTO_FIJO',
  valorDescuento: 7787.39,
  fechaInicio: dayjs('2026-11-24'),
  fechaFin: dayjs('2026-11-23'),
  activo: false,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
