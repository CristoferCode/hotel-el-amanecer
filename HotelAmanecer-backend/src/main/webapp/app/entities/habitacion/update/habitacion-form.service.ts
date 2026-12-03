import { Service } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config';
import { IHabitacion, NewHabitacion } from '../habitacion.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IHabitacion for edit and NewHabitacionFormGroupInput for create.
 */
type HabitacionFormGroupInput = IHabitacion | PartialWithRequiredKeyOf<NewHabitacion>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IHabitacion | NewHabitacion> = Omit<T, 'fechaFinLimpieza' | 'fechaCreacion' | 'fechaModificacion'> & {
  fechaFinLimpieza?: string | null;
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;
};

type HabitacionFormRawValue = FormValueOf<IHabitacion>;

type NewHabitacionFormRawValue = FormValueOf<NewHabitacion>;

type HabitacionFormDefaults = Pick<NewHabitacion, 'id' | 'fechaFinLimpieza' | 'fechaCreacion' | 'fechaModificacion'>;

type HabitacionFormGroupContent = {
  id: FormControl<HabitacionFormRawValue['id'] | NewHabitacion['id']>;
  tipoHabitacion: FormControl<HabitacionFormRawValue['tipoHabitacion']>;
  numero: FormControl<HabitacionFormRawValue['numero']>;
  capacidad: FormControl<HabitacionFormRawValue['capacidad']>;
  precioPorNoche: FormControl<HabitacionFormRawValue['precioPorNoche']>;
  estado: FormControl<HabitacionFormRawValue['estado']>;
  fechaFinLimpieza: FormControl<HabitacionFormRawValue['fechaFinLimpieza']>;
  usuarioCreacion: FormControl<HabitacionFormRawValue['usuarioCreacion']>;
  fechaCreacion: FormControl<HabitacionFormRawValue['fechaCreacion']>;
  usuarioModificacion: FormControl<HabitacionFormRawValue['usuarioModificacion']>;
  fechaModificacion: FormControl<HabitacionFormRawValue['fechaModificacion']>;
};

export type HabitacionFormGroup = FormGroup<HabitacionFormGroupContent>;

@Service()
export class HabitacionFormService {
  createHabitacionFormGroup(habitacion?: HabitacionFormGroupInput): HabitacionFormGroup {
    const habitacionRawValue = this.convertHabitacionToHabitacionRawValue({
      ...this.getFormDefaults(),
      ...(habitacion ?? { id: null }),
    });

    return new FormGroup<HabitacionFormGroupContent>({
      id: new FormControl(
        { value: habitacionRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      tipoHabitacion: new FormControl(habitacionRawValue.tipoHabitacion, {
        validators: [Validators.required],
      }),
      numero: new FormControl(habitacionRawValue.numero, {
        validators: [Validators.required],
      }),
      capacidad: new FormControl(habitacionRawValue.capacidad, {
        validators: [Validators.required, Validators.min(1), Validators.max(10)],
      }),
      precioPorNoche: new FormControl(habitacionRawValue.precioPorNoche, {
        validators: [Validators.required, Validators.min(0)],
      }),
      estado: new FormControl(habitacionRawValue.estado, {
        validators: [Validators.required],
      }),
      fechaFinLimpieza: new FormControl(habitacionRawValue.fechaFinLimpieza),
      usuarioCreacion: new FormControl(habitacionRawValue.usuarioCreacion),
      fechaCreacion: new FormControl(habitacionRawValue.fechaCreacion),
      usuarioModificacion: new FormControl(habitacionRawValue.usuarioModificacion),
      fechaModificacion: new FormControl(habitacionRawValue.fechaModificacion),
    });
  }

  getHabitacion(form: HabitacionFormGroup): IHabitacion | NewHabitacion {
    return this.convertHabitacionRawValueToHabitacion(form.getRawValue());
  }

  resetForm(form: HabitacionFormGroup, habitacion: HabitacionFormGroupInput): void {
    const habitacionRawValue = this.convertHabitacionToHabitacionRawValue({ ...this.getFormDefaults(), ...habitacion });
    form.reset({
      ...habitacionRawValue,
      id: { value: habitacionRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): HabitacionFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      fechaFinLimpieza: currentTime,
      fechaCreacion: currentTime,
      fechaModificacion: currentTime,
    };
  }

  private convertHabitacionRawValueToHabitacion(
    rawHabitacion: HabitacionFormRawValue | NewHabitacionFormRawValue,
  ): IHabitacion | NewHabitacion {
    return {
      ...rawHabitacion,
      fechaFinLimpieza: dayjs(rawHabitacion.fechaFinLimpieza, DATE_TIME_FORMAT),
      fechaCreacion: dayjs(rawHabitacion.fechaCreacion, DATE_TIME_FORMAT),
      fechaModificacion: dayjs(rawHabitacion.fechaModificacion, DATE_TIME_FORMAT),
    };
  }

  private convertHabitacionToHabitacionRawValue(
    habitacion: IHabitacion | (Partial<NewHabitacion> & HabitacionFormDefaults),
  ): HabitacionFormRawValue | PartialWithRequiredKeyOf<NewHabitacionFormRawValue> {
    return {
      ...habitacion,
      fechaFinLimpieza: habitacion.fechaFinLimpieza ? habitacion.fechaFinLimpieza.format(DATE_TIME_FORMAT) : undefined,
      fechaCreacion: habitacion.fechaCreacion ? habitacion.fechaCreacion.format(DATE_TIME_FORMAT) : undefined,
      fechaModificacion: habitacion.fechaModificacion ? habitacion.fechaModificacion.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
