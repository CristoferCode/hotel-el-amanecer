import dayjs from 'dayjs/esm';

import { TipoDocumento } from 'app/entities/enumerations/tipo-documento.model';
import { IUsuario } from 'app/entities/usuario/usuario.model';
import { IUsuarioTemporal } from 'app/entities/usuario-temporal/usuario-temporal.model';

export interface IDocumentoPersona {
  id: number;
  tipoDocumento?: keyof typeof TipoDocumento | null;
  numeroDocumento?: string | null;
  fechaVencimiento?: dayjs.Dayjs | null;
  usuarioCreacion?: string | null;
  fechaCreacion?: dayjs.Dayjs | null;
  usuarioModificacion?: string | null;
  fechaModificacion?: dayjs.Dayjs | null;
  usuarioTemporal?: IUsuarioTemporal | null;
  usuario?: IUsuario | null;
}

export type NewDocumentoPersona = Omit<IDocumentoPersona, 'id'> & { id: null };
