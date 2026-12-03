import dayjs from 'dayjs/esm';

import { EstadoRevision } from 'app/entities/enumerations/estado-revision.model';
import { TipoIncidencia } from 'app/entities/enumerations/tipo-incidencia.model';
import { IUsuario } from 'app/entities/usuario/usuario.model';
import { IUsuarioTemporal } from 'app/entities/usuario-temporal/usuario-temporal.model';

export interface IReporteIncidencia {
  id: number;
  tipoIncidencia?: keyof typeof TipoIncidencia | null;
  mensaje?: string | null;
  estadoRevision?: keyof typeof EstadoRevision | null;
  usuarioCreacion?: string | null;
  fechaCreacion?: dayjs.Dayjs | null;
  usuarioModificacion?: string | null;
  fechaModificacion?: dayjs.Dayjs | null;
  usuarioTemporal?: IUsuarioTemporal | null;
  usuario?: IUsuario | null;
}

export type NewReporteIncidencia = Omit<IReporteIncidencia, 'id'> & { id: null };
