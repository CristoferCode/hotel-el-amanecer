import { Service } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config';
import { IDocumentoPersona, NewDocumentoPersona } from '../documento-persona.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IDocumentoPersona for edit and NewDocumentoPersonaFormGroupInput for create.
 */
type DocumentoPersonaFormGroupInput = IDocumentoPersona | PartialWithRequiredKeyOf<NewDocumentoPersona>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IDocumentoPersona | NewDocumentoPersona> = Omit<T, 'fechaCreacion' | 'fechaModificacion'> & {
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;
};

type DocumentoPersonaFormRawValue = FormValueOf<IDocumentoPersona>;

type NewDocumentoPersonaFormRawValue = FormValueOf<NewDocumentoPersona>;

type DocumentoPersonaFormDefaults = Pick<NewDocumentoPersona, 'id' | 'fechaCreacion' | 'fechaModificacion'>;

type DocumentoPersonaFormGroupContent = {
  id: FormControl<DocumentoPersonaFormRawValue['id'] | NewDocumentoPersona['id']>;
  tipoDocumento: FormControl<DocumentoPersonaFormRawValue['tipoDocumento']>;
  numeroDocumento: FormControl<DocumentoPersonaFormRawValue['numeroDocumento']>;
  fechaVencimiento: FormControl<DocumentoPersonaFormRawValue['fechaVencimiento']>;
  usuarioCreacion: FormControl<DocumentoPersonaFormRawValue['usuarioCreacion']>;
  fechaCreacion: FormControl<DocumentoPersonaFormRawValue['fechaCreacion']>;
  usuarioModificacion: FormControl<DocumentoPersonaFormRawValue['usuarioModificacion']>;
  fechaModificacion: FormControl<DocumentoPersonaFormRawValue['fechaModificacion']>;
  usuarioTemporal: FormControl<DocumentoPersonaFormRawValue['usuarioTemporal']>;
  usuario: FormControl<DocumentoPersonaFormRawValue['usuario']>;
};

export type DocumentoPersonaFormGroup = FormGroup<DocumentoPersonaFormGroupContent>;

@Service()
export class DocumentoPersonaFormService {
  createDocumentoPersonaFormGroup(documentoPersona?: DocumentoPersonaFormGroupInput): DocumentoPersonaFormGroup {
    const documentoPersonaRawValue = this.convertDocumentoPersonaToDocumentoPersonaRawValue({
      ...this.getFormDefaults(),
      ...(documentoPersona ?? { id: null }),
    });

    return new FormGroup<DocumentoPersonaFormGroupContent>({
      id: new FormControl(
        { value: documentoPersonaRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      tipoDocumento: new FormControl(documentoPersonaRawValue.tipoDocumento, {
        validators: [Validators.required],
      }),
      numeroDocumento: new FormControl(documentoPersonaRawValue.numeroDocumento, {
        validators: [Validators.required],
      }),
      fechaVencimiento: new FormControl(documentoPersonaRawValue.fechaVencimiento),
      usuarioCreacion: new FormControl(documentoPersonaRawValue.usuarioCreacion),
      fechaCreacion: new FormControl(documentoPersonaRawValue.fechaCreacion),
      usuarioModificacion: new FormControl(documentoPersonaRawValue.usuarioModificacion),
      fechaModificacion: new FormControl(documentoPersonaRawValue.fechaModificacion),
      usuarioTemporal: new FormControl(documentoPersonaRawValue.usuarioTemporal),
      usuario: new FormControl(documentoPersonaRawValue.usuario),
    });
  }

  getDocumentoPersona(form: DocumentoPersonaFormGroup): IDocumentoPersona | NewDocumentoPersona {
    return this.convertDocumentoPersonaRawValueToDocumentoPersona(form.getRawValue());
  }

  resetForm(form: DocumentoPersonaFormGroup, documentoPersona: DocumentoPersonaFormGroupInput): void {
    const documentoPersonaRawValue = this.convertDocumentoPersonaToDocumentoPersonaRawValue({
      ...this.getFormDefaults(),
      ...documentoPersona,
    });
    form.reset({
      ...documentoPersonaRawValue,
      id: { value: documentoPersonaRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): DocumentoPersonaFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      fechaCreacion: currentTime,
      fechaModificacion: currentTime,
    };
  }

  private convertDocumentoPersonaRawValueToDocumentoPersona(
    rawDocumentoPersona: DocumentoPersonaFormRawValue | NewDocumentoPersonaFormRawValue,
  ): IDocumentoPersona | NewDocumentoPersona {
    return {
      ...rawDocumentoPersona,
      fechaCreacion: dayjs(rawDocumentoPersona.fechaCreacion, DATE_TIME_FORMAT),
      fechaModificacion: dayjs(rawDocumentoPersona.fechaModificacion, DATE_TIME_FORMAT),
    };
  }

  private convertDocumentoPersonaToDocumentoPersonaRawValue(
    documentoPersona: IDocumentoPersona | (Partial<NewDocumentoPersona> & DocumentoPersonaFormDefaults),
  ): DocumentoPersonaFormRawValue | PartialWithRequiredKeyOf<NewDocumentoPersonaFormRawValue> {
    return {
      ...documentoPersona,
      fechaCreacion: documentoPersona.fechaCreacion ? documentoPersona.fechaCreacion.format(DATE_TIME_FORMAT) : undefined,
      fechaModificacion: documentoPersona.fechaModificacion ? documentoPersona.fechaModificacion.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
