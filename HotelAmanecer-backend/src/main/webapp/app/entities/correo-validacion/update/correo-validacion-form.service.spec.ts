import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../correo-validacion.test-samples';

import { CorreoValidacionFormService } from './correo-validacion-form.service';

describe('CorreoValidacion Form Service', () => {
  let service: CorreoValidacionFormService;

  beforeEach(() => {
    service = TestBed.inject(CorreoValidacionFormService);
  });

  describe('Service methods', () => {
    describe('createCorreoValidacionFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createCorreoValidacionFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            correo: expect.any(Object),
            codigoVerificacion: expect.any(Object),
            fechaExpiracion: expect.any(Object),
            intentos: expect.any(Object),
            usuarioCreacion: expect.any(Object),
            fechaCreacion: expect.any(Object),
            usuarioModificacion: expect.any(Object),
            fechaModificacion: expect.any(Object),
          }),
        );
      });

      it('passing ICorreoValidacion should create a new form with FormGroup', () => {
        const formGroup = service.createCorreoValidacionFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            correo: expect.any(Object),
            codigoVerificacion: expect.any(Object),
            fechaExpiracion: expect.any(Object),
            intentos: expect.any(Object),
            usuarioCreacion: expect.any(Object),
            fechaCreacion: expect.any(Object),
            usuarioModificacion: expect.any(Object),
            fechaModificacion: expect.any(Object),
          }),
        );
      });
    });

    describe('getCorreoValidacion', () => {
      it('should return NewCorreoValidacion for default CorreoValidacion initial value', () => {
        const formGroup = service.createCorreoValidacionFormGroup(sampleWithNewData);

        const correoValidacion = service.getCorreoValidacion(formGroup);

        expect(correoValidacion).toMatchObject(sampleWithNewData);
      });

      it('should return NewCorreoValidacion for empty CorreoValidacion initial value', () => {
        const formGroup = service.createCorreoValidacionFormGroup();

        const correoValidacion = service.getCorreoValidacion(formGroup);

        expect(correoValidacion).toMatchObject({});
      });

      it('should return ICorreoValidacion', () => {
        const formGroup = service.createCorreoValidacionFormGroup(sampleWithRequiredData);

        const correoValidacion = service.getCorreoValidacion(formGroup);

        expect(correoValidacion).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ICorreoValidacion should not enable id FormControl', () => {
        const formGroup = service.createCorreoValidacionFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewCorreoValidacion should disable id FormControl', () => {
        const formGroup = service.createCorreoValidacionFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
