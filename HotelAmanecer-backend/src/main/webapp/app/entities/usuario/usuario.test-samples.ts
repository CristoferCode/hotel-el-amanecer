import dayjs from 'dayjs/esm';

import { IUsuario, NewUsuario } from './usuario.model';

export const sampleWithRequiredData: IUsuario = {
  id: 23732,
  nombres: 'though phew',
  apellidos: 'selfishly deliberately dandelion',
  correo: 'lightly',
  estado: 'INACTIVO',
  intentosFallidos: 21603,
};

export const sampleWithPartialData: IUsuario = {
  id: 19924,
  nombres: 'outrun',
  apellidos: 'failing realistic hm',
  correo: 'diligently',
  estado: 'ACTIVO',
  intentosFallidos: 24068,
  fechaCreacion: dayjs('2026-11-24T00:39'),
  fechaModificacion: dayjs('2026-11-24T03:43'),
};

export const sampleWithFullData: IUsuario = {
  id: 32608,
  nombres: 'outlaw lest',
  apellidos: 'nocturnal yum up',
  correo: 'outlandish',
  estado: 'ACTIVO',
  intentosFallidos: 22939,
  usuarioCreacion: 'release impostor whose',
  fechaCreacion: dayjs('2026-11-23T14:46'),
  usuarioModificacion: 'whenever scenario hurtful',
  fechaModificacion: dayjs('2026-11-23T13:10'),
};

export const sampleWithNewData: NewUsuario = {
  nombres: 'beside pish strait',
  apellidos: 'programme electrify',
  correo: 'amongst',
  estado: 'BLOQUEADO',
  intentosFallidos: 30909,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
