import { Service } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config';
import { IUsuarioTemporal, NewUsuarioTemporal } from '../usuario-temporal.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IUsuarioTemporal for edit and NewUsuarioTemporalFormGroupInput for create.
 */
type UsuarioTemporalFormGroupInput = IUsuarioTemporal | PartialWithRequiredKeyOf<NewUsuarioTemporal>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IUsuarioTemporal | NewUsuarioTemporal> = Omit<T, 'fechaCreacion' | 'fechaModificacion'> & {
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;
};

type UsuarioTemporalFormRawValue = FormValueOf<IUsuarioTemporal>;

type NewUsuarioTemporalFormRawValue = FormValueOf<NewUsuarioTemporal>;

type UsuarioTemporalFormDefaults = Pick<NewUsuarioTemporal, 'id' | 'fechaCreacion' | 'fechaModificacion'>;

type UsuarioTemporalFormGroupContent = {
  id: FormControl<UsuarioTemporalFormRawValue['id'] | NewUsuarioTemporal['id']>;
  nombres: FormControl<UsuarioTemporalFormRawValue['nombres']>;
  apellidos: FormControl<UsuarioTemporalFormRawValue['apellidos']>;
  correo: FormControl<UsuarioTemporalFormRawValue['correo']>;
  estadoVerificacion: FormControl<UsuarioTemporalFormRawValue['estadoVerificacion']>;
  usuarioCreacion: FormControl<UsuarioTemporalFormRawValue['usuarioCreacion']>;
  fechaCreacion: FormControl<UsuarioTemporalFormRawValue['fechaCreacion']>;
  usuarioModificacion: FormControl<UsuarioTemporalFormRawValue['usuarioModificacion']>;
  fechaModificacion: FormControl<UsuarioTemporalFormRawValue['fechaModificacion']>;
  usuario: FormControl<UsuarioTemporalFormRawValue['usuario']>;
  correoValidacion: FormControl<UsuarioTemporalFormRawValue['correoValidacion']>;
};

export type UsuarioTemporalFormGroup = FormGroup<UsuarioTemporalFormGroupContent>;

@Service()
export class UsuarioTemporalFormService {
  createUsuarioTemporalFormGroup(usuarioTemporal?: UsuarioTemporalFormGroupInput): UsuarioTemporalFormGroup {
    const usuarioTemporalRawValue = this.convertUsuarioTemporalToUsuarioTemporalRawValue({
      ...this.getFormDefaults(),
      ...(usuarioTemporal ?? { id: null }),
    });

    return new FormGroup<UsuarioTemporalFormGroupContent>({
      id: new FormControl(
        { value: usuarioTemporalRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      nombres: new FormControl(usuarioTemporalRawValue.nombres, {
        validators: [Validators.required],
      }),
      apellidos: new FormControl(usuarioTemporalRawValue.apellidos, {
        validators: [Validators.required],
      }),
      correo: new FormControl(usuarioTemporalRawValue.correo, {
        validators: [Validators.required],
      }),
      estadoVerificacion: new FormControl(usuarioTemporalRawValue.estadoVerificacion, {
        validators: [Validators.required],
      }),
      usuarioCreacion: new FormControl(usuarioTemporalRawValue.usuarioCreacion),
      fechaCreacion: new FormControl(usuarioTemporalRawValue.fechaCreacion),
      usuarioModificacion: new FormControl(usuarioTemporalRawValue.usuarioModificacion),
      fechaModificacion: new FormControl(usuarioTemporalRawValue.fechaModificacion),
      usuario: new FormControl(usuarioTemporalRawValue.usuario),
      correoValidacion: new FormControl(usuarioTemporalRawValue.correoValidacion),
    });
  }

  getUsuarioTemporal(form: UsuarioTemporalFormGroup): IUsuarioTemporal | NewUsuarioTemporal {
    return this.convertUsuarioTemporalRawValueToUsuarioTemporal(form.getRawValue());
  }

  resetForm(form: UsuarioTemporalFormGroup, usuarioTemporal: UsuarioTemporalFormGroupInput): void {
    const usuarioTemporalRawValue = this.convertUsuarioTemporalToUsuarioTemporalRawValue({ ...this.getFormDefaults(), ...usuarioTemporal });
    form.reset({
      ...usuarioTemporalRawValue,
      id: { value: usuarioTemporalRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): UsuarioTemporalFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      fechaCreacion: currentTime,
      fechaModificacion: currentTime,
    };
  }

  private convertUsuarioTemporalRawValueToUsuarioTemporal(
    rawUsuarioTemporal: UsuarioTemporalFormRawValue | NewUsuarioTemporalFormRawValue,
  ): IUsuarioTemporal | NewUsuarioTemporal {
    return {
      ...rawUsuarioTemporal,
      fechaCreacion: dayjs(rawUsuarioTemporal.fechaCreacion, DATE_TIME_FORMAT),
      fechaModificacion: dayjs(rawUsuarioTemporal.fechaModificacion, DATE_TIME_FORMAT),
    };
  }

  private convertUsuarioTemporalToUsuarioTemporalRawValue(
    usuarioTemporal: IUsuarioTemporal | (Partial<NewUsuarioTemporal> & UsuarioTemporalFormDefaults),
  ): UsuarioTemporalFormRawValue | PartialWithRequiredKeyOf<NewUsuarioTemporalFormRawValue> {
    return {
      ...usuarioTemporal,
      fechaCreacion: usuarioTemporal.fechaCreacion ? usuarioTemporal.fechaCreacion.format(DATE_TIME_FORMAT) : undefined,
      fechaModificacion: usuarioTemporal.fechaModificacion ? usuarioTemporal.fechaModificacion.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
