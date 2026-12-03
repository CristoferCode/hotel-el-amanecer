import dayjs from 'dayjs/esm';

import { ICorreoValidacion } from 'app/entities/correo-validacion/correo-validacion.model';
import { EstadoVerificacion } from 'app/entities/enumerations/estado-verificacion.model';
import { IUsuario } from 'app/entities/usuario/usuario.model';

export interface IUsuarioTemporal {
  id: number;
  nombres?: string | null;
  apellidos?: string | null;
  correo?: string | null;
  estadoVerificacion?: keyof typeof EstadoVerificacion | null;
  usuarioCreacion?: string | null;
  fechaCreacion?: dayjs.Dayjs | null;
  usuarioModificacion?: string | null;
  fechaModificacion?: dayjs.Dayjs | null;
  usuario?: IUsuario | null;
  correoValidacion?: ICorreoValidacion | null;
}

export type NewUsuarioTemporal = Omit<IUsuarioTemporal, 'id'> & { id: null };
