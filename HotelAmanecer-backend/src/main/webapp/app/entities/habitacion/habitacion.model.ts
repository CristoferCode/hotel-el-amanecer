import dayjs from 'dayjs/esm';

import { EstadoHabitacion } from 'app/entities/enumerations/estado-habitacion.model';

export interface IHabitacion {
  id: number;
  tipoHabitacion?: string | null;
  numero?: string | null;
  capacidad?: number | null;
  precioPorNoche?: number | null;
  estado?: keyof typeof EstadoHabitacion | null;
  fechaFinLimpieza?: dayjs.Dayjs | null;
  usuarioCreacion?: string | null;
  fechaCreacion?: dayjs.Dayjs | null;
  usuarioModificacion?: string | null;
  fechaModificacion?: dayjs.Dayjs | null;
}

export type NewHabitacion = Omit<IHabitacion, 'id'> & { id: null };
