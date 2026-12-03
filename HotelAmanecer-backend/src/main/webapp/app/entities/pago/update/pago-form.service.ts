import { Service } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config';
import { IPago, NewPago } from '../pago.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IPago for edit and NewPagoFormGroupInput for create.
 */
type PagoFormGroupInput = IPago | PartialWithRequiredKeyOf<NewPago>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IPago | NewPago> = Omit<T, 'fechaPago' | 'fechaCreacion' | 'fechaModificacion'> & {
  fechaPago?: string | null;
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;
};

type PagoFormRawValue = FormValueOf<IPago>;

type NewPagoFormRawValue = FormValueOf<NewPago>;

type PagoFormDefaults = Pick<NewPago, 'id' | 'fechaPago' | 'fechaCreacion' | 'fechaModificacion'>;

type PagoFormGroupContent = {
  id: FormControl<PagoFormRawValue['id'] | NewPago['id']>;
  codigoPago: FormControl<PagoFormRawValue['codigoPago']>;
  monto: FormControl<PagoFormRawValue['monto']>;
  metodoPago: FormControl<PagoFormRawValue['metodoPago']>;
  estadoPago: FormControl<PagoFormRawValue['estadoPago']>;
  numeroOperacion: FormControl<PagoFormRawValue['numeroOperacion']>;
  fechaPago: FormControl<PagoFormRawValue['fechaPago']>;
  usuarioCreacion: FormControl<PagoFormRawValue['usuarioCreacion']>;
  fechaCreacion: FormControl<PagoFormRawValue['fechaCreacion']>;
  usuarioModificacion: FormControl<PagoFormRawValue['usuarioModificacion']>;
  fechaModificacion: FormControl<PagoFormRawValue['fechaModificacion']>;
  reserva: FormControl<PagoFormRawValue['reserva']>;
};

export type PagoFormGroup = FormGroup<PagoFormGroupContent>;

@Service()
export class PagoFormService {
  createPagoFormGroup(pago?: PagoFormGroupInput): PagoFormGroup {
    const pagoRawValue = this.convertPagoToPagoRawValue({
      ...this.getFormDefaults(),
      ...(pago ?? { id: null }),
    });

    return new FormGroup<PagoFormGroupContent>({
      id: new FormControl(
        { value: pagoRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      codigoPago: new FormControl(pagoRawValue.codigoPago, {
        validators: [Validators.required],
      }),
      monto: new FormControl(pagoRawValue.monto, {
        validators: [Validators.required, Validators.min(0)],
      }),
      metodoPago: new FormControl(pagoRawValue.metodoPago, {
        validators: [Validators.required],
      }),
      estadoPago: new FormControl(pagoRawValue.estadoPago, {
        validators: [Validators.required],
      }),
      numeroOperacion: new FormControl(pagoRawValue.numeroOperacion),
      fechaPago: new FormControl(pagoRawValue.fechaPago, {
        validators: [Validators.required],
      }),
      usuarioCreacion: new FormControl(pagoRawValue.usuarioCreacion),
      fechaCreacion: new FormControl(pagoRawValue.fechaCreacion),
      usuarioModificacion: new FormControl(pagoRawValue.usuarioModificacion),
      fechaModificacion: new FormControl(pagoRawValue.fechaModificacion),
      reserva: new FormControl(pagoRawValue.reserva, {
        validators: [Validators.required],
      }),
    });
  }

  getPago(form: PagoFormGroup): IPago | NewPago {
    return this.convertPagoRawValueToPago(form.getRawValue());
  }

  resetForm(form: PagoFormGroup, pago: PagoFormGroupInput): void {
    const pagoRawValue = this.convertPagoToPagoRawValue({ ...this.getFormDefaults(), ...pago });
    form.reset({
      ...pagoRawValue,
      id: { value: pagoRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): PagoFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      fechaPago: currentTime,
      fechaCreacion: currentTime,
      fechaModificacion: currentTime,
    };
  }

  private convertPagoRawValueToPago(rawPago: PagoFormRawValue | NewPagoFormRawValue): IPago | NewPago {
    return {
      ...rawPago,
      fechaPago: dayjs(rawPago.fechaPago, DATE_TIME_FORMAT),
      fechaCreacion: dayjs(rawPago.fechaCreacion, DATE_TIME_FORMAT),
      fechaModificacion: dayjs(rawPago.fechaModificacion, DATE_TIME_FORMAT),
    };
  }

  private convertPagoToPagoRawValue(
    pago: IPago | (Partial<NewPago> & PagoFormDefaults),
  ): PagoFormRawValue | PartialWithRequiredKeyOf<NewPagoFormRawValue> {
    return {
      ...pago,
      fechaPago: pago.fechaPago ? pago.fechaPago.format(DATE_TIME_FORMAT) : undefined,
      fechaCreacion: pago.fechaCreacion ? pago.fechaCreacion.format(DATE_TIME_FORMAT) : undefined,
      fechaModificacion: pago.fechaModificacion ? pago.fechaModificacion.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
