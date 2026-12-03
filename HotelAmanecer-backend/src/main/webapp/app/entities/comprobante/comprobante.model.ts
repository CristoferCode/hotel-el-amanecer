import dayjs from 'dayjs/esm';

import { IReserva } from 'app/entities/reserva/reserva.model';

export interface IComprobante {
  id: number;
  codigoComprobante?: string | null;
  contenidoQr?: string | null;
  pdfUrl?: string | null;
  fechaEmision?: dayjs.Dayjs | null;
  usuarioCreacion?: string | null;
  fechaCreacion?: dayjs.Dayjs | null;
  usuarioModificacion?: string | null;
  fechaModificacion?: dayjs.Dayjs | null;
  reserva?: IReserva | null;
}

export type NewComprobante = Omit<IComprobante, 'id'> & { id: null };
