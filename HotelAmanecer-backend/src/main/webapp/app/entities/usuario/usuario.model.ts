import dayjs from 'dayjs/esm';

import { EstadoUsuario } from 'app/entities/enumerations/estado-usuario.model';
import { IUser } from 'app/entities/user/user.model';

export interface IUsuario {
  id: number;
  nombres?: string | null;
  apellidos?: string | null;
  correo?: string | null;
  estado?: keyof typeof EstadoUsuario | null;
  intentosFallidos?: number | null;
  usuarioCreacion?: string | null;
  fechaCreacion?: dayjs.Dayjs | null;
  usuarioModificacion?: string | null;
  fechaModificacion?: dayjs.Dayjs | null;
  user?: Pick<IUser, 'id' | 'login'> | null;
}

export type NewUsuario = Omit<IUsuario, 'id'> & { id: null };
