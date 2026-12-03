import { Service } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config';
import { IReserva, NewReserva } from '../reserva.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IReserva for edit and NewReservaFormGroupInput for create.
 */
type ReservaFormGroupInput = IReserva | PartialWithRequiredKeyOf<NewReserva>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IReserva | NewReserva> = Omit<
  T,
  'fechaHoraCheckIn' | 'fechaHoraCheckOut' | 'fechaCreacion' | 'fechaModificacion'
> & {
  fechaHoraCheckIn?: string | null;
  fechaHoraCheckOut?: string | null;
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;
};

type ReservaFormRawValue = FormValueOf<IReserva>;

type NewReservaFormRawValue = FormValueOf<NewReserva>;

type ReservaFormDefaults = Pick<
  NewReserva,
  | 'id'
  | 'fechaHoraCheckIn'
  | 'fechaHoraCheckOut'
  | 'recordatorio2DiasEnviado'
  | 'recordatorio1DiaEnviado'
  | 'fechaCreacion'
  | 'fechaModificacion'
>;

type ReservaFormGroupContent = {
  id: FormControl<ReservaFormRawValue['id'] | NewReserva['id']>;
  codigoReserva: FormControl<ReservaFormRawValue['codigoReserva']>;
  fechaEntrada: FormControl<ReservaFormRawValue['fechaEntrada']>;
  horaEntrada: FormControl<ReservaFormRawValue['horaEntrada']>;
  fechaSalida: FormControl<ReservaFormRawValue['fechaSalida']>;
  horaSalida: FormControl<ReservaFormRawValue['horaSalida']>;
  cantidadHuespedes: FormControl<ReservaFormRawValue['cantidadHuespedes']>;
  cantidadNoches: FormControl<ReservaFormRawValue['cantidadNoches']>;
  descuentoAplicado: FormControl<ReservaFormRawValue['descuentoAplicado']>;
  importeTotal: FormControl<ReservaFormRawValue['importeTotal']>;
  estado: FormControl<ReservaFormRawValue['estado']>;
  fechaHoraCheckIn: FormControl<ReservaFormRawValue['fechaHoraCheckIn']>;
  fechaHoraCheckOut: FormControl<ReservaFormRawValue['fechaHoraCheckOut']>;
  recordatorio2DiasEnviado: FormControl<ReservaFormRawValue['recordatorio2DiasEnviado']>;
  recordatorio1DiaEnviado: FormControl<ReservaFormRawValue['recordatorio1DiaEnviado']>;
  usuarioCreacion: FormControl<ReservaFormRawValue['usuarioCreacion']>;
  fechaCreacion: FormControl<ReservaFormRawValue['fechaCreacion']>;
  usuarioModificacion: FormControl<ReservaFormRawValue['usuarioModificacion']>;
  fechaModificacion: FormControl<ReservaFormRawValue['fechaModificacion']>;
  usuario: FormControl<ReservaFormRawValue['usuario']>;
  habitacion: FormControl<ReservaFormRawValue['habitacion']>;
  promocion: FormControl<ReservaFormRawValue['promocion']>;
};

export type ReservaFormGroup = FormGroup<ReservaFormGroupContent>;

@Service()
export class ReservaFormService {
  createReservaFormGroup(reserva?: ReservaFormGroupInput): ReservaFormGroup {
    const reservaRawValue = this.convertReservaToReservaRawValue({
      ...this.getFormDefaults(),
      ...(reserva ?? { id: null }),
    });

    return new FormGroup<ReservaFormGroupContent>({
      id: new FormControl(
        { value: reservaRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      codigoReserva: new FormControl(reservaRawValue.codigoReserva, {
        validators: [Validators.required],
      }),
      fechaEntrada: new FormControl(reservaRawValue.fechaEntrada, {
        validators: [Validators.required],
      }),
      horaEntrada: new FormControl(reservaRawValue.horaEntrada, {
        validators: [Validators.required],
      }),
      fechaSalida: new FormControl(reservaRawValue.fechaSalida, {
        validators: [Validators.required],
      }),
      horaSalida: new FormControl(reservaRawValue.horaSalida, {
        validators: [Validators.required],
      }),
      cantidadHuespedes: new FormControl(reservaRawValue.cantidadHuespedes, {
        validators: [Validators.required, Validators.min(1)],
      }),
      cantidadNoches: new FormControl(reservaRawValue.cantidadNoches, {
        validators: [Validators.required, Validators.min(1)],
      }),
      descuentoAplicado: new FormControl(reservaRawValue.descuentoAplicado, {
        validators: [Validators.min(0)],
      }),
      importeTotal: new FormControl(reservaRawValue.importeTotal, {
        validators: [Validators.required, Validators.min(0)],
      }),
      estado: new FormControl(reservaRawValue.estado, {
        validators: [Validators.required],
      }),
      fechaHoraCheckIn: new FormControl(reservaRawValue.fechaHoraCheckIn),
      fechaHoraCheckOut: new FormControl(reservaRawValue.fechaHoraCheckOut),
      recordatorio2DiasEnviado: new FormControl(reservaRawValue.recordatorio2DiasEnviado),
      recordatorio1DiaEnviado: new FormControl(reservaRawValue.recordatorio1DiaEnviado),
      usuarioCreacion: new FormControl(reservaRawValue.usuarioCreacion),
      fechaCreacion: new FormControl(reservaRawValue.fechaCreacion),
      usuarioModificacion: new FormControl(reservaRawValue.usuarioModificacion),
      fechaModificacion: new FormControl(reservaRawValue.fechaModificacion),
      usuario: new FormControl(reservaRawValue.usuario),
      habitacion: new FormControl(reservaRawValue.habitacion),
      promocion: new FormControl(reservaRawValue.promocion),
    });
  }

  getReserva(form: ReservaFormGroup): IReserva | NewReserva {
    return this.convertReservaRawValueToReserva(form.getRawValue());
  }

  resetForm(form: ReservaFormGroup, reserva: ReservaFormGroupInput): void {
    const reservaRawValue = this.convertReservaToReservaRawValue({ ...this.getFormDefaults(), ...reserva });
    form.reset({
      ...reservaRawValue,
      id: { value: reservaRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): ReservaFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      fechaHoraCheckIn: currentTime,
      fechaHoraCheckOut: currentTime,
      recordatorio2DiasEnviado: false,
      recordatorio1DiaEnviado: false,
      fechaCreacion: currentTime,
      fechaModificacion: currentTime,
    };
  }

  private convertReservaRawValueToReserva(rawReserva: ReservaFormRawValue | NewReservaFormRawValue): IReserva | NewReserva {
    return {
      ...rawReserva,
      fechaHoraCheckIn: dayjs(rawReserva.fechaHoraCheckIn, DATE_TIME_FORMAT),
      fechaHoraCheckOut: dayjs(rawReserva.fechaHoraCheckOut, DATE_TIME_FORMAT),
      fechaCreacion: dayjs(rawReserva.fechaCreacion, DATE_TIME_FORMAT),
      fechaModificacion: dayjs(rawReserva.fechaModificacion, DATE_TIME_FORMAT),
    };
  }

  private convertReservaToReservaRawValue(
    reserva: IReserva | (Partial<NewReserva> & ReservaFormDefaults),
  ): ReservaFormRawValue | PartialWithRequiredKeyOf<NewReservaFormRawValue> {
    return {
      ...reserva,
      fechaHoraCheckIn: reserva.fechaHoraCheckIn ? reserva.fechaHoraCheckIn.format(DATE_TIME_FORMAT) : undefined,
      fechaHoraCheckOut: reserva.fechaHoraCheckOut ? reserva.fechaHoraCheckOut.format(DATE_TIME_FORMAT) : undefined,
      fechaCreacion: reserva.fechaCreacion ? reserva.fechaCreacion.format(DATE_TIME_FORMAT) : undefined,
      fechaModificacion: reserva.fechaModificacion ? reserva.fechaModificacion.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
