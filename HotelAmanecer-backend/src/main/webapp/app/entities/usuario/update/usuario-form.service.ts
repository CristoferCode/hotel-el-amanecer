import { Service } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config';
import { IUsuario, NewUsuario } from '../usuario.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IUsuario for edit and NewUsuarioFormGroupInput for create.
 */
type UsuarioFormGroupInput = IUsuario | PartialWithRequiredKeyOf<NewUsuario>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IUsuario | NewUsuario> = Omit<T, 'fechaCreacion' | 'fechaModificacion'> & {
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;
};

type UsuarioFormRawValue = FormValueOf<IUsuario>;

type NewUsuarioFormRawValue = FormValueOf<NewUsuario>;

type UsuarioFormDefaults = Pick<NewUsuario, 'id' | 'fechaCreacion' | 'fechaModificacion'>;

type UsuarioFormGroupContent = {
  id: FormControl<UsuarioFormRawValue['id'] | NewUsuario['id']>;
  nombres: FormControl<UsuarioFormRawValue['nombres']>;
  apellidos: FormControl<UsuarioFormRawValue['apellidos']>;
  correo: FormControl<UsuarioFormRawValue['correo']>;
  estado: FormControl<UsuarioFormRawValue['estado']>;
  intentosFallidos: FormControl<UsuarioFormRawValue['intentosFallidos']>;
  usuarioCreacion: FormControl<UsuarioFormRawValue['usuarioCreacion']>;
  fechaCreacion: FormControl<UsuarioFormRawValue['fechaCreacion']>;
  usuarioModificacion: FormControl<UsuarioFormRawValue['usuarioModificacion']>;
  fechaModificacion: FormControl<UsuarioFormRawValue['fechaModificacion']>;
  user: FormControl<UsuarioFormRawValue['user']>;
};

export type UsuarioFormGroup = FormGroup<UsuarioFormGroupContent>;

@Service()
export class UsuarioFormService {
  createUsuarioFormGroup(usuario?: UsuarioFormGroupInput): UsuarioFormGroup {
    const usuarioRawValue = this.convertUsuarioToUsuarioRawValue({
      ...this.getFormDefaults(),
      ...(usuario ?? { id: null }),
    });

    return new FormGroup<UsuarioFormGroupContent>({
      id: new FormControl(
        { value: usuarioRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      nombres: new FormControl(usuarioRawValue.nombres, {
        validators: [Validators.required],
      }),
      apellidos: new FormControl(usuarioRawValue.apellidos, {
        validators: [Validators.required],
      }),
      correo: new FormControl(usuarioRawValue.correo, {
        validators: [Validators.required],
      }),
      estado: new FormControl(usuarioRawValue.estado, {
        validators: [Validators.required],
      }),
      intentosFallidos: new FormControl(usuarioRawValue.intentosFallidos, {
        validators: [Validators.required, Validators.min(0)],
      }),
      usuarioCreacion: new FormControl(usuarioRawValue.usuarioCreacion),
      fechaCreacion: new FormControl(usuarioRawValue.fechaCreacion),
      usuarioModificacion: new FormControl(usuarioRawValue.usuarioModificacion),
      fechaModificacion: new FormControl(usuarioRawValue.fechaModificacion),
      user: new FormControl(usuarioRawValue.user),
    });
  }

  getUsuario(form: UsuarioFormGroup): IUsuario | NewUsuario {
    return this.convertUsuarioRawValueToUsuario(form.getRawValue());
  }

  resetForm(form: UsuarioFormGroup, usuario: UsuarioFormGroupInput): void {
    const usuarioRawValue = this.convertUsuarioToUsuarioRawValue({ ...this.getFormDefaults(), ...usuario });
    form.reset({
      ...usuarioRawValue,
      id: { value: usuarioRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): UsuarioFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      fechaCreacion: currentTime,
      fechaModificacion: currentTime,
    };
  }

  private convertUsuarioRawValueToUsuario(rawUsuario: UsuarioFormRawValue | NewUsuarioFormRawValue): IUsuario | NewUsuario {
    return {
      ...rawUsuario,
      fechaCreacion: dayjs(rawUsuario.fechaCreacion, DATE_TIME_FORMAT),
      fechaModificacion: dayjs(rawUsuario.fechaModificacion, DATE_TIME_FORMAT),
    };
  }

  private convertUsuarioToUsuarioRawValue(
    usuario: IUsuario | (Partial<NewUsuario> & UsuarioFormDefaults),
  ): UsuarioFormRawValue | PartialWithRequiredKeyOf<NewUsuarioFormRawValue> {
    return {
      ...usuario,
      fechaCreacion: usuario.fechaCreacion ? usuario.fechaCreacion.format(DATE_TIME_FORMAT) : undefined,
      fechaModificacion: usuario.fechaModificacion ? usuario.fechaModificacion.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
