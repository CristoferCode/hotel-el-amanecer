import { Service } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config';
import { IPromocion, NewPromocion } from '../promocion.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IPromocion for edit and NewPromocionFormGroupInput for create.
 */
type PromocionFormGroupInput = IPromocion | PartialWithRequiredKeyOf<NewPromocion>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IPromocion | NewPromocion> = Omit<T, 'fechaCreacion' | 'fechaModificacion'> & {
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;
};

type PromocionFormRawValue = FormValueOf<IPromocion>;

type NewPromocionFormRawValue = FormValueOf<NewPromocion>;

type PromocionFormDefaults = Pick<NewPromocion, 'id' | 'activo' | 'fechaCreacion' | 'fechaModificacion'>;

type PromocionFormGroupContent = {
  id: FormControl<PromocionFormRawValue['id'] | NewPromocion['id']>;
  codigoPromocion: FormControl<PromocionFormRawValue['codigoPromocion']>;
  descripcion: FormControl<PromocionFormRawValue['descripcion']>;
  categoria: FormControl<PromocionFormRawValue['categoria']>;
  tipoDescuento: FormControl<PromocionFormRawValue['tipoDescuento']>;
  valorDescuento: FormControl<PromocionFormRawValue['valorDescuento']>;
  minNoches: FormControl<PromocionFormRawValue['minNoches']>;
  minHuespedes: FormControl<PromocionFormRawValue['minHuespedes']>;
  fechaInicio: FormControl<PromocionFormRawValue['fechaInicio']>;
  fechaFin: FormControl<PromocionFormRawValue['fechaFin']>;
  activo: FormControl<PromocionFormRawValue['activo']>;
  usuarioCreacion: FormControl<PromocionFormRawValue['usuarioCreacion']>;
  fechaCreacion: FormControl<PromocionFormRawValue['fechaCreacion']>;
  usuarioModificacion: FormControl<PromocionFormRawValue['usuarioModificacion']>;
  fechaModificacion: FormControl<PromocionFormRawValue['fechaModificacion']>;
};

export type PromocionFormGroup = FormGroup<PromocionFormGroupContent>;

@Service()
export class PromocionFormService {
  createPromocionFormGroup(promocion?: PromocionFormGroupInput): PromocionFormGroup {
    const promocionRawValue = this.convertPromocionToPromocionRawValue({
      ...this.getFormDefaults(),
      ...(promocion ?? { id: null }),
    });

    return new FormGroup<PromocionFormGroupContent>({
      id: new FormControl(
        { value: promocionRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      codigoPromocion: new FormControl(promocionRawValue.codigoPromocion, {
        validators: [Validators.required],
      }),
      descripcion: new FormControl(promocionRawValue.descripcion, {
        validators: [Validators.required],
      }),
      categoria: new FormControl(promocionRawValue.categoria, {
        validators: [Validators.required],
      }),
      tipoDescuento: new FormControl(promocionRawValue.tipoDescuento, {
        validators: [Validators.required],
      }),
      valorDescuento: new FormControl(promocionRawValue.valorDescuento, {
        validators: [Validators.required, Validators.min(0)],
      }),
      minNoches: new FormControl(promocionRawValue.minNoches, {
        validators: [Validators.min(1)],
      }),
      minHuespedes: new FormControl(promocionRawValue.minHuespedes, {
        validators: [Validators.min(1)],
      }),
      fechaInicio: new FormControl(promocionRawValue.fechaInicio, {
        validators: [Validators.required],
      }),
      fechaFin: new FormControl(promocionRawValue.fechaFin, {
        validators: [Validators.required],
      }),
      activo: new FormControl(promocionRawValue.activo, {
        validators: [Validators.required],
      }),
      usuarioCreacion: new FormControl(promocionRawValue.usuarioCreacion),
      fechaCreacion: new FormControl(promocionRawValue.fechaCreacion),
      usuarioModificacion: new FormControl(promocionRawValue.usuarioModificacion),
      fechaModificacion: new FormControl(promocionRawValue.fechaModificacion),
    });
  }

  getPromocion(form: PromocionFormGroup): IPromocion | NewPromocion {
    return this.convertPromocionRawValueToPromocion(form.getRawValue());
  }

  resetForm(form: PromocionFormGroup, promocion: PromocionFormGroupInput): void {
    const promocionRawValue = this.convertPromocionToPromocionRawValue({ ...this.getFormDefaults(), ...promocion });
    form.reset({
      ...promocionRawValue,
      id: { value: promocionRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): PromocionFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      activo: false,
      fechaCreacion: currentTime,
      fechaModificacion: currentTime,
    };
  }

  private convertPromocionRawValueToPromocion(rawPromocion: PromocionFormRawValue | NewPromocionFormRawValue): IPromocion | NewPromocion {
    return {
      ...rawPromocion,
      fechaCreacion: dayjs(rawPromocion.fechaCreacion, DATE_TIME_FORMAT),
      fechaModificacion: dayjs(rawPromocion.fechaModificacion, DATE_TIME_FORMAT),
    };
  }

  private convertPromocionToPromocionRawValue(
    promocion: IPromocion | (Partial<NewPromocion> & PromocionFormDefaults),
  ): PromocionFormRawValue | PartialWithRequiredKeyOf<NewPromocionFormRawValue> {
    return {
      ...promocion,
      fechaCreacion: promocion.fechaCreacion ? promocion.fechaCreacion.format(DATE_TIME_FORMAT) : undefined,
      fechaModificacion: promocion.fechaModificacion ? promocion.fechaModificacion.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
