import dayjs from 'dayjs/esm';

export interface ICorreoValidacion {
  id: number;
  correo?: string | null;
  codigoVerificacion?: string | null;
  fechaExpiracion?: dayjs.Dayjs | null;
  intentos?: number | null;
  usuarioCreacion?: string | null;
  fechaCreacion?: dayjs.Dayjs | null;
  usuarioModificacion?: string | null;
  fechaModificacion?: dayjs.Dayjs | null;
}

export type NewCorreoValidacion = Omit<ICorreoValidacion, 'id'> & { id: null };
