import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../reporte-incidencia.test-samples';

import { ReporteIncidenciaFormService } from './reporte-incidencia-form.service';

describe('ReporteIncidencia Form Service', () => {
  let service: ReporteIncidenciaFormService;

  beforeEach(() => {
    service = TestBed.inject(ReporteIncidenciaFormService);
  });

  describe('Service methods', () => {
    describe('createReporteIncidenciaFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createReporteIncidenciaFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            tipoIncidencia: expect.any(Object),
            mensaje: expect.any(Object),
            estadoRevision: expect.any(Object),
            usuarioCreacion: expect.any(Object),
            fechaCreacion: expect.any(Object),
            usuarioModificacion: expect.any(Object),
            fechaModificacion: expect.any(Object),
            usuarioTemporal: expect.any(Object),
            usuario: expect.any(Object),
          }),
        );
      });

      it('passing IReporteIncidencia should create a new form with FormGroup', () => {
        const formGroup = service.createReporteIncidenciaFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            tipoIncidencia: expect.any(Object),
            mensaje: expect.any(Object),
            estadoRevision: expect.any(Object),
            usuarioCreacion: expect.any(Object),
            fechaCreacion: expect.any(Object),
            usuarioModificacion: expect.any(Object),
            fechaModificacion: expect.any(Object),
            usuarioTemporal: expect.any(Object),
            usuario: expect.any(Object),
          }),
        );
      });
    });

    describe('getReporteIncidencia', () => {
      it('should return NewReporteIncidencia for default ReporteIncidencia initial value', () => {
        const formGroup = service.createReporteIncidenciaFormGroup(sampleWithNewData);

        const reporteIncidencia = service.getReporteIncidencia(formGroup);

        expect(reporteIncidencia).toMatchObject(sampleWithNewData);
      });

      it('should return NewReporteIncidencia for empty ReporteIncidencia initial value', () => {
        const formGroup = service.createReporteIncidenciaFormGroup();

        const reporteIncidencia = service.getReporteIncidencia(formGroup);

        expect(reporteIncidencia).toMatchObject({});
      });

      it('should return IReporteIncidencia', () => {
        const formGroup = service.createReporteIncidenciaFormGroup(sampleWithRequiredData);

        const reporteIncidencia = service.getReporteIncidencia(formGroup);

        expect(reporteIncidencia).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IReporteIncidencia should not enable id FormControl', () => {
        const formGroup = service.createReporteIncidenciaFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewReporteIncidencia should disable id FormControl', () => {
        const formGroup = service.createReporteIncidenciaFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
