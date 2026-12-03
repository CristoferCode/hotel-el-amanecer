import dayjs from 'dayjs/esm';

import { ITelefonoPersona, NewTelefonoPersona } from './telefono-persona.model';

export const sampleWithRequiredData: ITelefonoPersona = {
  id: 28540,
  codigoPais: 'whose despite broadcast',
  numeroTelefono: 'availability lest what',
};

export const sampleWithPartialData: ITelefonoPersona = {
  id: 19937,
  codigoPais: 'markup to to',
  numeroTelefono: 'acidly er',
  fechaCreacion: dayjs('2026-11-23T08:28'),
  fechaModificacion: dayjs('2026-11-24T02:39'),
};

export const sampleWithFullData: ITelefonoPersona = {
  id: 26300,
  codigoPais: 'dereference confused',
  numeroTelefono: 'ignorant',
  usuarioCreacion: 'wide-eyed',
  fechaCreacion: dayjs('2026-11-24T01:24'),
  usuarioModificacion: 'very',
  fechaModificacion: dayjs('2026-11-23T22:25'),
};

export const sampleWithNewData: NewTelefonoPersona = {
  codigoPais: 'how whereas',
  numeroTelefono: 'unto',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
