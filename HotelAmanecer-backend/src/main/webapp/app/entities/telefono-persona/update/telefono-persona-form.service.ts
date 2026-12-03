import { Service } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config';
import { ITelefonoPersona, NewTelefonoPersona } from '../telefono-persona.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ITelefonoPersona for edit and NewTelefonoPersonaFormGroupInput for create.
 */
type TelefonoPersonaFormGroupInput = ITelefonoPersona | PartialWithRequiredKeyOf<NewTelefonoPersona>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ITelefonoPersona | NewTelefonoPersona> = Omit<T, 'fechaCreacion' | 'fechaModificacion'> & {
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;
};

type TelefonoPersonaFormRawValue = FormValueOf<ITelefonoPersona>;

type NewTelefonoPersonaFormRawValue = FormValueOf<NewTelefonoPersona>;

type TelefonoPersonaFormDefaults = Pick<NewTelefonoPersona, 'id' | 'fechaCreacion' | 'fechaModificacion'>;

type TelefonoPersonaFormGroupContent = {
  id: FormControl<TelefonoPersonaFormRawValue['id'] | NewTelefonoPersona['id']>;
  codigoPais: FormControl<TelefonoPersonaFormRawValue['codigoPais']>;
  numeroTelefono: FormControl<TelefonoPersonaFormRawValue['numeroTelefono']>;
  usuarioCreacion: FormControl<TelefonoPersonaFormRawValue['usuarioCreacion']>;
  fechaCreacion: FormControl<TelefonoPersonaFormRawValue['fechaCreacion']>;
  usuarioModificacion: FormControl<TelefonoPersonaFormRawValue['usuarioModificacion']>;
  fechaModificacion: FormControl<TelefonoPersonaFormRawValue['fechaModificacion']>;
  usuarioTemporal: FormControl<TelefonoPersonaFormRawValue['usuarioTemporal']>;
  usuario: FormControl<TelefonoPersonaFormRawValue['usuario']>;
};

export type TelefonoPersonaFormGroup = FormGroup<TelefonoPersonaFormGroupContent>;

@Service()
export class TelefonoPersonaFormService {
  createTelefonoPersonaFormGroup(telefonoPersona?: TelefonoPersonaFormGroupInput): TelefonoPersonaFormGroup {
    const telefonoPersonaRawValue = this.convertTelefonoPersonaToTelefonoPersonaRawValue({
      ...this.getFormDefaults(),
      ...(telefonoPersona ?? { id: null }),
    });

    return new FormGroup<TelefonoPersonaFormGroupContent>({
      id: new FormControl(
        { value: telefonoPersonaRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      codigoPais: new FormControl(telefonoPersonaRawValue.codigoPais, {
        validators: [Validators.required],
      }),
      numeroTelefono: new FormControl(telefonoPersonaRawValue.numeroTelefono, {
        validators: [Validators.required],
      }),
      usuarioCreacion: new FormControl(telefonoPersonaRawValue.usuarioCreacion),
      fechaCreacion: new FormControl(telefonoPersonaRawValue.fechaCreacion),
      usuarioModificacion: new FormControl(telefonoPersonaRawValue.usuarioModificacion),
      fechaModificacion: new FormControl(telefonoPersonaRawValue.fechaModificacion),
      usuarioTemporal: new FormControl(telefonoPersonaRawValue.usuarioTemporal),
      usuario: new FormControl(telefonoPersonaRawValue.usuario),
    });
  }

  getTelefonoPersona(form: TelefonoPersonaFormGroup): ITelefonoPersona | NewTelefonoPersona {
    return this.convertTelefonoPersonaRawValueToTelefonoPersona(form.getRawValue());
  }

  resetForm(form: TelefonoPersonaFormGroup, telefonoPersona: TelefonoPersonaFormGroupInput): void {
    const telefonoPersonaRawValue = this.convertTelefonoPersonaToTelefonoPersonaRawValue({ ...this.getFormDefaults(), ...telefonoPersona });
    form.reset({
      ...telefonoPersonaRawValue,
      id: { value: telefonoPersonaRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): TelefonoPersonaFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      fechaCreacion: currentTime,
      fechaModificacion: currentTime,
    };
  }

  private convertTelefonoPersonaRawValueToTelefonoPersona(
    rawTelefonoPersona: TelefonoPersonaFormRawValue | NewTelefonoPersonaFormRawValue,
  ): ITelefonoPersona | NewTelefonoPersona {
    return {
      ...rawTelefonoPersona,
      fechaCreacion: dayjs(rawTelefonoPersona.fechaCreacion, DATE_TIME_FORMAT),
      fechaModificacion: dayjs(rawTelefonoPersona.fechaModificacion, DATE_TIME_FORMAT),
    };
  }

  private convertTelefonoPersonaToTelefonoPersonaRawValue(
    telefonoPersona: ITelefonoPersona | (Partial<NewTelefonoPersona> & TelefonoPersonaFormDefaults),
  ): TelefonoPersonaFormRawValue | PartialWithRequiredKeyOf<NewTelefonoPersonaFormRawValue> {
    return {
      ...telefonoPersona,
      fechaCreacion: telefonoPersona.fechaCreacion ? telefonoPersona.fechaCreacion.format(DATE_TIME_FORMAT) : undefined,
      fechaModificacion: telefonoPersona.fechaModificacion ? telefonoPersona.fechaModificacion.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
