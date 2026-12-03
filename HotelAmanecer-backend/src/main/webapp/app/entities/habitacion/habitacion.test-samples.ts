import dayjs from 'dayjs/esm';

import { IHabitacion, NewHabitacion } from './habitacion.model';

export const sampleWithRequiredData: IHabitacion = {
  id: 31840,
  tipoHabitacion: 'reorganisation',
  numero: 'likewise uh-huh however',
  capacidad: 9,
  precioPorNoche: 1335.66,
  estado: 'OCUPADA',
};

export const sampleWithPartialData: IHabitacion = {
  id: 15776,
  tipoHabitacion: 'funny',
  numero: 'dream exhaust',
  capacidad: 5,
  precioPorNoche: 3638.05,
  estado: 'MANTENIMIENTO',
  fechaFinLimpieza: dayjs('2026-11-23T16:30'),
  fechaCreacion: dayjs('2026-11-23T10:43'),
  usuarioModificacion: 'kiss boohoo apropos',
};

export const sampleWithFullData: IHabitacion = {
  id: 5512,
  tipoHabitacion: 'towards next atop',
  numero: 'blah',
  capacidad: 8,
  precioPorNoche: 24502.81,
  estado: 'MANTENIMIENTO',
  fechaFinLimpieza: dayjs('2026-11-23T15:54'),
  usuarioCreacion: 'sugary greatly who',
  fechaCreacion: dayjs('2026-11-24T02:16'),
  usuarioModificacion: 'oh',
  fechaModificacion: dayjs('2026-11-24T01:45'),
};

export const sampleWithNewData: NewHabitacion = {
  tipoHabitacion: 'finally eek',
  numero: 'unabashedly',
  capacidad: 2,
  precioPorNoche: 18989.85,
  estado: 'MANTENIMIENTO',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
