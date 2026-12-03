import dayjs from 'dayjs/esm';

import { CategoriaPromocion } from 'app/entities/enumerations/categoria-promocion.model';
import { TipoDescuento } from 'app/entities/enumerations/tipo-descuento.model';

export interface IPromocion {
  id: number;
  codigoPromocion?: string | null;
  descripcion?: string | null;
  categoria?: keyof typeof CategoriaPromocion | null;
  tipoDescuento?: keyof typeof TipoDescuento | null;
  valorDescuento?: number | null;
  minNoches?: number | null;
  minHuespedes?: number | null;
  fechaInicio?: dayjs.Dayjs | null;
  fechaFin?: dayjs.Dayjs | null;
  activo?: boolean | null;
  usuarioCreacion?: string | null;
  fechaCreacion?: dayjs.Dayjs | null;
  usuarioModificacion?: string | null;
  fechaModificacion?: dayjs.Dayjs | null;
}

export type NewPromocion = Omit<IPromocion, 'id'> & { id: null };
