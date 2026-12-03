import dayjs from 'dayjs/esm';

import { IPago, NewPago } from './pago.model';

export const sampleWithRequiredData: IPago = {
  id: 23658,
  codigoPago: 'cheerfully cafe',
  monto: 9416.71,
  metodoPago: 'TRANSFERENCIA',
  estadoPago: 'EXITOSO',
  fechaPago: dayjs('2026-11-24T01:59'),
};

export const sampleWithPartialData: IPago = {
  id: 29638,
  codigoPago: 'dereference',
  monto: 15029,
  metodoPago: 'TRANSFERENCIA',
  estadoPago: 'FALLIDO',
  numeroOperacion: 'rewarding',
  fechaPago: dayjs('2026-11-23T21:04'),
  usuarioModificacion: 'transom',
  fechaModificacion: dayjs('2026-11-23T21:57'),
};

export const sampleWithFullData: IPago = {
  id: 9975,
  codigoPago: 'spirit whoever',
  monto: 27423.33,
  metodoPago: 'TARJETA',
  estadoPago: 'EXITOSO',
  numeroOperacion: 'scarification off barring',
  fechaPago: dayjs('2026-11-23T09:43'),
  usuarioCreacion: 'whereas viciously',
  fechaCreacion: dayjs('2026-11-23T15:25'),
  usuarioModificacion: 'like veto unto',
  fechaModificacion: dayjs('2026-11-24T03:26'),
};

export const sampleWithNewData: NewPago = {
  codigoPago: 'arrange',
  monto: 28818.99,
  metodoPago: 'PLIN',
  estadoPago: 'FALLIDO',
  fechaPago: dayjs('2026-11-23T07:31'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
