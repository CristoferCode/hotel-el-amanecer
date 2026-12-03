import dayjs from 'dayjs/esm';

import { IReserva, NewReserva } from './reserva.model';

export const sampleWithRequiredData: IReserva = {
  id: 22571,
  codigoReserva: 'indeed derby',
  fechaEntrada: dayjs('2026-11-23'),
  horaEntrada: 'starch prestigious meanwhile',
  fechaSalida: dayjs('2026-11-24'),
  horaSalida: 'pro than uselessly',
  cantidadHuespedes: 8904,
  cantidadNoches: 22270,
  importeTotal: 19264.92,
  estado: 'ACTIVA',
};

export const sampleWithPartialData: IReserva = {
  id: 28422,
  codigoReserva: 'smooth the',
  fechaEntrada: dayjs('2026-11-23'),
  horaEntrada: 'damaged',
  fechaSalida: dayjs('2026-11-23'),
  horaSalida: 'usually lace',
  cantidadHuespedes: 21221,
  cantidadNoches: 12855,
  descuentoAplicado: 31537.04,
  importeTotal: 8729.99,
  estado: 'ACTIVA',
  fechaHoraCheckOut: dayjs('2026-11-23T17:46'),
  recordatorio2DiasEnviado: true,
  recordatorio1DiaEnviado: true,
  fechaCreacion: dayjs('2026-11-23T16:33'),
  usuarioModificacion: 'daintily',
  fechaModificacion: dayjs('2026-11-23T22:31'),
};

export const sampleWithFullData: IReserva = {
  id: 8504,
  codigoReserva: 'geez steeple willow',
  fechaEntrada: dayjs('2026-11-23'),
  horaEntrada: 'govern sometimes unwelcome',
  fechaSalida: dayjs('2026-11-23'),
  horaSalida: 'strict',
  cantidadHuespedes: 32280,
  cantidadNoches: 19603,
  descuentoAplicado: 15087.92,
  importeTotal: 7787.58,
  estado: 'ACTIVA',
  fechaHoraCheckIn: dayjs('2026-11-23T08:57'),
  fechaHoraCheckOut: dayjs('2026-11-23T08:53'),
  recordatorio2DiasEnviado: false,
  recordatorio1DiaEnviado: false,
  usuarioCreacion: 'fiercely',
  fechaCreacion: dayjs('2026-11-23T23:36'),
  usuarioModificacion: 'from despite nauseate',
  fechaModificacion: dayjs('2026-11-23T23:50'),
};

export const sampleWithNewData: NewReserva = {
  codigoReserva: 'knavishly unusual brr',
  fechaEntrada: dayjs('2026-11-23'),
  horaEntrada: 'monthly',
  fechaSalida: dayjs('2026-11-23'),
  horaSalida: 'fooey',
  cantidadHuespedes: 17952,
  cantidadNoches: 16887,
  importeTotal: 21577.02,
  estado: 'CANCELADA',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
