import { Service } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config';
import { IReporteIncidencia, NewReporteIncidencia } from '../reporte-incidencia.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IReporteIncidencia for edit and NewReporteIncidenciaFormGroupInput for create.
 */
type ReporteIncidenciaFormGroupInput = IReporteIncidencia | PartialWithRequiredKeyOf<NewReporteIncidencia>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IReporteIncidencia | NewReporteIncidencia> = Omit<T, 'fechaCreacion' | 'fechaModificacion'> & {
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;
};

type ReporteIncidenciaFormRawValue = FormValueOf<IReporteIncidencia>;

type NewReporteIncidenciaFormRawValue = FormValueOf<NewReporteIncidencia>;

type ReporteIncidenciaFormDefaults = Pick<NewReporteIncidencia, 'id' | 'fechaCreacion' | 'fechaModificacion'>;

type ReporteIncidenciaFormGroupContent = {
  id: FormControl<ReporteIncidenciaFormRawValue['id'] | NewReporteIncidencia['id']>;
  tipoIncidencia: FormControl<ReporteIncidenciaFormRawValue['tipoIncidencia']>;
  mensaje: FormControl<ReporteIncidenciaFormRawValue['mensaje']>;
  estadoRevision: FormControl<ReporteIncidenciaFormRawValue['estadoRevision']>;
  usuarioCreacion: FormControl<ReporteIncidenciaFormRawValue['usuarioCreacion']>;
  fechaCreacion: FormControl<ReporteIncidenciaFormRawValue['fechaCreacion']>;
  usuarioModificacion: FormControl<ReporteIncidenciaFormRawValue['usuarioModificacion']>;
  fechaModificacion: FormControl<ReporteIncidenciaFormRawValue['fechaModificacion']>;
  usuarioTemporal: FormControl<ReporteIncidenciaFormRawValue['usuarioTemporal']>;
  usuario: FormControl<ReporteIncidenciaFormRawValue['usuario']>;
};

export type ReporteIncidenciaFormGroup = FormGroup<ReporteIncidenciaFormGroupContent>;

@Service()
export class ReporteIncidenciaFormService {
  createReporteIncidenciaFormGroup(reporteIncidencia?: ReporteIncidenciaFormGroupInput): ReporteIncidenciaFormGroup {
    const reporteIncidenciaRawValue = this.convertReporteIncidenciaToReporteIncidenciaRawValue({
      ...this.getFormDefaults(),
      ...(reporteIncidencia ?? { id: null }),
    });

    return new FormGroup<ReporteIncidenciaFormGroupContent>({
      id: new FormControl(
        { value: reporteIncidenciaRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      tipoIncidencia: new FormControl(reporteIncidenciaRawValue.tipoIncidencia, {
        validators: [Validators.required],
      }),
      mensaje: new FormControl(reporteIncidenciaRawValue.mensaje, {
        validators: [Validators.required],
      }),
      estadoRevision: new FormControl(reporteIncidenciaRawValue.estadoRevision, {
        validators: [Validators.required],
      }),
      usuarioCreacion: new FormControl(reporteIncidenciaRawValue.usuarioCreacion),
      fechaCreacion: new FormControl(reporteIncidenciaRawValue.fechaCreacion),
      usuarioModificacion: new FormControl(reporteIncidenciaRawValue.usuarioModificacion),
      fechaModificacion: new FormControl(reporteIncidenciaRawValue.fechaModificacion),
      usuarioTemporal: new FormControl(reporteIncidenciaRawValue.usuarioTemporal),
      usuario: new FormControl(reporteIncidenciaRawValue.usuario),
    });
  }

  getReporteIncidencia(form: ReporteIncidenciaFormGroup): IReporteIncidencia | NewReporteIncidencia {
    return this.convertReporteIncidenciaRawValueToReporteIncidencia(form.getRawValue());
  }

  resetForm(form: ReporteIncidenciaFormGroup, reporteIncidencia: ReporteIncidenciaFormGroupInput): void {
    const reporteIncidenciaRawValue = this.convertReporteIncidenciaToReporteIncidenciaRawValue({
      ...this.getFormDefaults(),
      ...reporteIncidencia,
    });
    form.reset({
      ...reporteIncidenciaRawValue,
      id: { value: reporteIncidenciaRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): ReporteIncidenciaFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      fechaCreacion: currentTime,
      fechaModificacion: currentTime,
    };
  }

  private convertReporteIncidenciaRawValueToReporteIncidencia(
    rawReporteIncidencia: ReporteIncidenciaFormRawValue | NewReporteIncidenciaFormRawValue,
  ): IReporteIncidencia | NewReporteIncidencia {
    return {
      ...rawReporteIncidencia,
      fechaCreacion: dayjs(rawReporteIncidencia.fechaCreacion, DATE_TIME_FORMAT),
      fechaModificacion: dayjs(rawReporteIncidencia.fechaModificacion, DATE_TIME_FORMAT),
    };
  }

  private convertReporteIncidenciaToReporteIncidenciaRawValue(
    reporteIncidencia: IReporteIncidencia | (Partial<NewReporteIncidencia> & ReporteIncidenciaFormDefaults),
  ): ReporteIncidenciaFormRawValue | PartialWithRequiredKeyOf<NewReporteIncidenciaFormRawValue> {
    return {
      ...reporteIncidencia,
      fechaCreacion: reporteIncidencia.fechaCreacion ? reporteIncidencia.fechaCreacion.format(DATE_TIME_FORMAT) : undefined,
      fechaModificacion: reporteIncidencia.fechaModificacion ? reporteIncidencia.fechaModificacion.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
