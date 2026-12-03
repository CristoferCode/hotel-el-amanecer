import dayjs from 'dayjs/esm';

import { IDocumentoPersona, NewDocumentoPersona } from './documento-persona.model';

export const sampleWithRequiredData: IDocumentoPersona = {
  id: 516,
  tipoDocumento: 'CARNET_EXTRANJERIA',
  numeroDocumento: 'inwardly',
};

export const sampleWithPartialData: IDocumentoPersona = {
  id: 20644,
  tipoDocumento: 'DNI',
  numeroDocumento: 'whopping',
};

export const sampleWithFullData: IDocumentoPersona = {
  id: 1366,
  tipoDocumento: 'CARNET_EXTRANJERIA',
  numeroDocumento: 'toward worse as',
  fechaVencimiento: dayjs('2026-11-23'),
  usuarioCreacion: 'aboard',
  fechaCreacion: dayjs('2026-11-23T10:59'),
  usuarioModificacion: 'fooey dim',
  fechaModificacion: dayjs('2026-11-23T12:53'),
};

export const sampleWithNewData: NewDocumentoPersona = {
  tipoDocumento: 'PASAPORTE',
  numeroDocumento: 'yippee furlough woot',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
