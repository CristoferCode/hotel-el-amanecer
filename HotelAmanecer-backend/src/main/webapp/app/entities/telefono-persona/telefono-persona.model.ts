import dayjs from 'dayjs/esm';

import { IUsuario } from 'app/entities/usuario/usuario.model';
import { IUsuarioTemporal } from 'app/entities/usuario-temporal/usuario-temporal.model';

export interface ITelefonoPersona {
  id: number;
  codigoPais?: string | null;
  numeroTelefono?: string | null;
  usuarioCreacion?: string | null;
  fechaCreacion?: dayjs.Dayjs | null;
  usuarioModificacion?: string | null;
  fechaModificacion?: dayjs.Dayjs | null;
  usuarioTemporal?: IUsuarioTemporal | null;
  usuario?: IUsuario | null;
}

export type NewTelefonoPersona = Omit<ITelefonoPersona, 'id'> & { id: null };
