import { Service } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config';
import { ICorreoValidacion, NewCorreoValidacion } from '../correo-validacion.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ICorreoValidacion for edit and NewCorreoValidacionFormGroupInput for create.
 */
type CorreoValidacionFormGroupInput = ICorreoValidacion | PartialWithRequiredKeyOf<NewCorreoValidacion>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ICorreoValidacion | NewCorreoValidacion> = Omit<T, 'fechaExpiracion' | 'fechaCreacion' | 'fechaModificacion'> & {
  fechaExpiracion?: string | null;
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;
};

type CorreoValidacionFormRawValue = FormValueOf<ICorreoValidacion>;

type NewCorreoValidacionFormRawValue = FormValueOf<NewCorreoValidacion>;

type CorreoValidacionFormDefaults = Pick<NewCorreoValidacion, 'id' | 'fechaExpiracion' | 'fechaCreacion' | 'fechaModificacion'>;

type CorreoValidacionFormGroupContent = {
  id: FormControl<CorreoValidacionFormRawValue['id'] | NewCorreoValidacion['id']>;
  correo: FormControl<CorreoValidacionFormRawValue['correo']>;
  codigoVerificacion: FormControl<CorreoValidacionFormRawValue['codigoVerificacion']>;
  fechaExpiracion: FormControl<CorreoValidacionFormRawValue['fechaExpiracion']>;
  intentos: FormControl<CorreoValidacionFormRawValue['intentos']>;
  usuarioCreacion: FormControl<CorreoValidacionFormRawValue['usuarioCreacion']>;
  fechaCreacion: FormControl<CorreoValidacionFormRawValue['fechaCreacion']>;
  usuarioModificacion: FormControl<CorreoValidacionFormRawValue['usuarioModificacion']>;
  fechaModificacion: FormControl<CorreoValidacionFormRawValue['fechaModificacion']>;
};

export type CorreoValidacionFormGroup = FormGroup<CorreoValidacionFormGroupContent>;

@Service()
export class CorreoValidacionFormService {
  createCorreoValidacionFormGroup(correoValidacion?: CorreoValidacionFormGroupInput): CorreoValidacionFormGroup {
    const correoValidacionRawValue = this.convertCorreoValidacionToCorreoValidacionRawValue({
      ...this.getFormDefaults(),
      ...(correoValidacion ?? { id: null }),
    });

    return new FormGroup<CorreoValidacionFormGroupContent>({
      id: new FormControl(
        { value: correoValidacionRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      correo: new FormControl(correoValidacionRawValue.correo, {
        validators: [Validators.required],
      }),
      codigoVerificacion: new FormControl(correoValidacionRawValue.codigoVerificacion, {
        validators: [Validators.required, Validators.minLength(6), Validators.maxLength(6)],
      }),
      fechaExpiracion: new FormControl(correoValidacionRawValue.fechaExpiracion, {
        validators: [Validators.required],
      }),
      intentos: new FormControl(correoValidacionRawValue.intentos, {
        validators: [Validators.min(0)],
      }),
      usuarioCreacion: new FormControl(correoValidacionRawValue.usuarioCreacion),
      fechaCreacion: new FormControl(correoValidacionRawValue.fechaCreacion),
      usuarioModificacion: new FormControl(correoValidacionRawValue.usuarioModificacion),
      fechaModificacion: new FormControl(correoValidacionRawValue.fechaModificacion),
    });
  }

  getCorreoValidacion(form: CorreoValidacionFormGroup): ICorreoValidacion | NewCorreoValidacion {
    return this.convertCorreoValidacionRawValueToCorreoValidacion(form.getRawValue());
  }

  resetForm(form: CorreoValidacionFormGroup, correoValidacion: CorreoValidacionFormGroupInput): void {
    const correoValidacionRawValue = this.convertCorreoValidacionToCorreoValidacionRawValue({
      ...this.getFormDefaults(),
      ...correoValidacion,
    });
    form.reset({
      ...correoValidacionRawValue,
      id: { value: correoValidacionRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): CorreoValidacionFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      fechaExpiracion: currentTime,
      fechaCreacion: currentTime,
      fechaModificacion: currentTime,
    };
  }

  private convertCorreoValidacionRawValueToCorreoValidacion(
    rawCorreoValidacion: CorreoValidacionFormRawValue | NewCorreoValidacionFormRawValue,
  ): ICorreoValidacion | NewCorreoValidacion {
    return {
      ...rawCorreoValidacion,
      fechaExpiracion: dayjs(rawCorreoValidacion.fechaExpiracion, DATE_TIME_FORMAT),
      fechaCreacion: dayjs(rawCorreoValidacion.fechaCreacion, DATE_TIME_FORMAT),
      fechaModificacion: dayjs(rawCorreoValidacion.fechaModificacion, DATE_TIME_FORMAT),
    };
  }

  private convertCorreoValidacionToCorreoValidacionRawValue(
    correoValidacion: ICorreoValidacion | (Partial<NewCorreoValidacion> & CorreoValidacionFormDefaults),
  ): CorreoValidacionFormRawValue | PartialWithRequiredKeyOf<NewCorreoValidacionFormRawValue> {
    return {
      ...correoValidacion,
      fechaExpiracion: correoValidacion.fechaExpiracion ? correoValidacion.fechaExpiracion.format(DATE_TIME_FORMAT) : undefined,
      fechaCreacion: correoValidacion.fechaCreacion ? correoValidacion.fechaCreacion.format(DATE_TIME_FORMAT) : undefined,
      fechaModificacion: correoValidacion.fechaModificacion ? correoValidacion.fechaModificacion.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
