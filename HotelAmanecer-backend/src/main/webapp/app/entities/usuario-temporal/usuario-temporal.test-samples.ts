import dayjs from 'dayjs/esm';

import { IUsuarioTemporal, NewUsuarioTemporal } from './usuario-temporal.model';

export const sampleWithRequiredData: IUsuarioTemporal = {
  id: 20191,
  nombres: 'marketplace',
  apellidos: 'atop entwine solemnly',
  correo: 'lined',
  estadoVerificacion: 'PENDIENTE',
};

export const sampleWithPartialData: IUsuarioTemporal = {
  id: 2494,
  nombres: 'er unless',
  apellidos: 'where little possession',
  correo: 'finally querulous saloon',
  estadoVerificacion: 'EXPIRADO',
  usuarioCreacion: 'inside gah',
  fechaCreacion: dayjs('2026-11-24T01:30'),
  usuarioModificacion: 'um repossess inject',
};

export const sampleWithFullData: IUsuarioTemporal = {
  id: 18709,
  nombres: 'famously unimportant',
  apellidos: 'when',
  correo: 'huzzah',
  estadoVerificacion: 'VERIFICADO',
  usuarioCreacion: 'backburn',
  fechaCreacion: dayjs('2026-11-24T00:29'),
  usuarioModificacion: 'unlike hotfoot',
  fechaModificacion: dayjs('2026-11-23T07:16'),
};

export const sampleWithNewData: NewUsuarioTemporal = {
  nombres: 'wherever',
  apellidos: 'numeracy blaring',
  correo: 'truthfully fervently',
  estadoVerificacion: 'EXPIRADO',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
