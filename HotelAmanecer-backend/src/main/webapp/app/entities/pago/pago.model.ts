import dayjs from 'dayjs/esm';

import { EstadoPago } from 'app/entities/enumerations/estado-pago.model';
import { MetodoPago } from 'app/entities/enumerations/metodo-pago.model';
import { IReserva } from 'app/entities/reserva/reserva.model';

export interface IPago {
  id: number;
  codigoPago?: string | null;
  monto?: number | null;
  metodoPago?: keyof typeof MetodoPago | null;
  estadoPago?: keyof typeof EstadoPago | null;
  numeroOperacion?: string | null;
  fechaPago?: dayjs.Dayjs | null;
  usuarioCreacion?: string | null;
  fechaCreacion?: dayjs.Dayjs | null;
  usuarioModificacion?: string | null;
  fechaModificacion?: dayjs.Dayjs | null;
  reserva?: IReserva | null;
}

export type NewPago = Omit<IPago, 'id'> & { id: null };
