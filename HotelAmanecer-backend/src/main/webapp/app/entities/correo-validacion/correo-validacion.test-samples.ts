import dayjs from 'dayjs/esm';

import { ICorreoValidacion, NewCorreoValidacion } from './correo-validacion.model';

export const sampleWithRequiredData: ICorreoValidacion = {
  id: 1950,
  correo: 'importance outlying hippodrome',
  codigoVerificacion: 'vistaX',
  fechaExpiracion: dayjs('2026-11-23T15:36'),
};

export const sampleWithPartialData: ICorreoValidacion = {
  id: 29627,
  correo: 'hmph furthermore',
  codigoVerificacion: 'zowie ',
  fechaExpiracion: dayjs('2026-11-23T23:46'),
  intentos: 24218,
  usuarioCreacion: 'oof beside lone',
  usuarioModificacion: 'whenever',
  fechaModificacion: dayjs('2026-11-24T03:21'),
};

export const sampleWithFullData: ICorreoValidacion = {
  id: 18605,
  correo: 'mechanically',
  codigoVerificacion: 'upXXXX',
  fechaExpiracion: dayjs('2026-11-23T08:25'),
  intentos: 16158,
  usuarioCreacion: 'palate flat even',
  fechaCreacion: dayjs('2026-11-23T18:37'),
  usuarioModificacion: 'consequently',
  fechaModificacion: dayjs('2026-11-23T06:00'),
};

export const sampleWithNewData: NewCorreoValidacion = {
  correo: 'since',
  codigoVerificacion: 'busily',
  fechaExpiracion: dayjs('2026-11-23T12:11'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
