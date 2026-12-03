import { Service } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config';
import { IComprobante, NewComprobante } from '../comprobante.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IComprobante for edit and NewComprobanteFormGroupInput for create.
 */
type ComprobanteFormGroupInput = IComprobante | PartialWithRequiredKeyOf<NewComprobante>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IComprobante | NewComprobante> = Omit<T, 'fechaEmision' | 'fechaCreacion' | 'fechaModificacion'> & {
  fechaEmision?: string | null;
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;
};

type ComprobanteFormRawValue = FormValueOf<IComprobante>;

type NewComprobanteFormRawValue = FormValueOf<NewComprobante>;

type ComprobanteFormDefaults = Pick<NewComprobante, 'id' | 'fechaEmision' | 'fechaCreacion' | 'fechaModificacion'>;

type ComprobanteFormGroupContent = {
  id: FormControl<ComprobanteFormRawValue['id'] | NewComprobante['id']>;
  codigoComprobante: FormControl<ComprobanteFormRawValue['codigoComprobante']>;
  contenidoQr: FormControl<ComprobanteFormRawValue['contenidoQr']>;
  pdfUrl: FormControl<ComprobanteFormRawValue['pdfUrl']>;
  fechaEmision: FormControl<ComprobanteFormRawValue['fechaEmision']>;
  usuarioCreacion: FormControl<ComprobanteFormRawValue['usuarioCreacion']>;
  fechaCreacion: FormControl<ComprobanteFormRawValue['fechaCreacion']>;
  usuarioModificacion: FormControl<ComprobanteFormRawValue['usuarioModificacion']>;
  fechaModificacion: FormControl<ComprobanteFormRawValue['fechaModificacion']>;
  reserva: FormControl<ComprobanteFormRawValue['reserva']>;
};

export type ComprobanteFormGroup = FormGroup<ComprobanteFormGroupContent>;

@Service()
export class ComprobanteFormService {
  createComprobanteFormGroup(comprobante?: ComprobanteFormGroupInput): ComprobanteFormGroup {
    const comprobanteRawValue = this.convertComprobanteToComprobanteRawValue({
      ...this.getFormDefaults(),
      ...(comprobante ?? { id: null }),
    });

    return new FormGroup<ComprobanteFormGroupContent>({
      id: new FormControl(
        { value: comprobanteRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      codigoComprobante: new FormControl(comprobanteRawValue.codigoComprobante, {
        validators: [Validators.required],
      }),
      contenidoQr: new FormControl(comprobanteRawValue.contenidoQr, {
        validators: [Validators.required],
      }),
      pdfUrl: new FormControl(comprobanteRawValue.pdfUrl),
      fechaEmision: new FormControl(comprobanteRawValue.fechaEmision, {
        validators: [Validators.required],
      }),
      usuarioCreacion: new FormControl(comprobanteRawValue.usuarioCreacion),
      fechaCreacion: new FormControl(comprobanteRawValue.fechaCreacion),
      usuarioModificacion: new FormControl(comprobanteRawValue.usuarioModificacion),
      fechaModificacion: new FormControl(comprobanteRawValue.fechaModificacion),
      reserva: new FormControl(comprobanteRawValue.reserva),
    });
  }

  getComprobante(form: ComprobanteFormGroup): IComprobante | NewComprobante {
    return this.convertComprobanteRawValueToComprobante(form.getRawValue());
  }

  resetForm(form: ComprobanteFormGroup, comprobante: ComprobanteFormGroupInput): void {
    const comprobanteRawValue = this.convertComprobanteToComprobanteRawValue({ ...this.getFormDefaults(), ...comprobante });
    form.reset({
      ...comprobanteRawValue,
      id: { value: comprobanteRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): ComprobanteFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      fechaEmision: currentTime,
      fechaCreacion: currentTime,
      fechaModificacion: currentTime,
    };
  }

  private convertComprobanteRawValueToComprobante(
    rawComprobante: ComprobanteFormRawValue | NewComprobanteFormRawValue,
  ): IComprobante | NewComprobante {
    return {
      ...rawComprobante,
      fechaEmision: dayjs(rawComprobante.fechaEmision, DATE_TIME_FORMAT),
      fechaCreacion: dayjs(rawComprobante.fechaCreacion, DATE_TIME_FORMAT),
      fechaModificacion: dayjs(rawComprobante.fechaModificacion, DATE_TIME_FORMAT),
    };
  }

  private convertComprobanteToComprobanteRawValue(
    comprobante: IComprobante | (Partial<NewComprobante> & ComprobanteFormDefaults),
  ): ComprobanteFormRawValue | PartialWithRequiredKeyOf<NewComprobanteFormRawValue> {
    return {
      ...comprobante,
      fechaEmision: comprobante.fechaEmision ? comprobante.fechaEmision.format(DATE_TIME_FORMAT) : undefined,
      fechaCreacion: comprobante.fechaCreacion ? comprobante.fechaCreacion.format(DATE_TIME_FORMAT) : undefined,
      fechaModificacion: comprobante.fechaModificacion ? comprobante.fechaModificacion.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
