import dayjs from 'dayjs/esm';

import { IComprobante, NewComprobante } from './comprobante.model';

export const sampleWithRequiredData: IComprobante = {
  id: 29614,
  codigoComprobante: 'whenever tasty',
  contenidoQr: 'well',
  fechaEmision: dayjs('2026-11-23T17:01'),
};

export const sampleWithPartialData: IComprobante = {
  id: 25362,
  codigoComprobante: 'ick customise willfully',
  contenidoQr: 'given trivial sandy',
  pdfUrl: 'decision',
  fechaEmision: dayjs('2026-11-23T16:26'),
  usuarioCreacion: 'diversity low via',
  fechaCreacion: dayjs('2026-11-24T00:44'),
};

export const sampleWithFullData: IComprobante = {
  id: 27197,
  codigoComprobante: 'behind window premier',
  contenidoQr: 'willfully',
  pdfUrl: 'brr',
  fechaEmision: dayjs('2026-11-23T22:56'),
  usuarioCreacion: 'actually mystify',
  fechaCreacion: dayjs('2026-11-23T11:05'),
  usuarioModificacion: 'nervous intensely',
  fechaModificacion: dayjs('2026-11-24T05:20'),
};

export const sampleWithNewData: NewComprobante = {
  codigoComprobante: 'afore manner',
  contenidoQr: 'championship',
  fechaEmision: dayjs('2026-11-23T21:46'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
