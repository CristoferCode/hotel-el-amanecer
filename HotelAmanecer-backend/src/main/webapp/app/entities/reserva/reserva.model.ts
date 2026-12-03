import dayjs from 'dayjs/esm';

import { EstadoReserva } from 'app/entities/enumerations/estado-reserva.model';
import { IHabitacion } from 'app/entities/habitacion/habitacion.model';
import { IPromocion } from 'app/entities/promocion/promocion.model';
import { IUsuario } from 'app/entities/usuario/usuario.model';

export interface IReserva {
  id: number;
  codigoReserva?: string | null;
  fechaEntrada?: dayjs.Dayjs | null;
  horaEntrada?: string | null;
  fechaSalida?: dayjs.Dayjs | null;
  horaSalida?: string | null;
  cantidadHuespedes?: number | null;
  cantidadNoches?: number | null;
  descuentoAplicado?: number | null;
  importeTotal?: number | null;
  estado?: keyof typeof EstadoReserva | null;
  fechaHoraCheckIn?: dayjs.Dayjs | null;
  fechaHoraCheckOut?: dayjs.Dayjs | null;
  recordatorio2DiasEnviado?: boolean | null;
  recordatorio1DiaEnviado?: boolean | null;
  usuarioCreacion?: string | null;
  fechaCreacion?: dayjs.Dayjs | null;
  usuarioModificacion?: string | null;
  fechaModificacion?: dayjs.Dayjs | null;
  usuario?: IUsuario | null;
  habitacion?: IHabitacion | null;
  promocion?: IPromocion | null;
}

export type NewReserva = Omit<IReserva, 'id'> & { id: null };
