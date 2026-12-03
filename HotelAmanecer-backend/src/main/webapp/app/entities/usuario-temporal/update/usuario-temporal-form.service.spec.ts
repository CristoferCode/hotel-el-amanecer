import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../usuario-temporal.test-samples';

import { UsuarioTemporalFormService } from './usuario-temporal-form.service';

describe('UsuarioTemporal Form Service', () => {
  let service: UsuarioTemporalFormService;

  beforeEach(() => {
    service = TestBed.inject(UsuarioTemporalFormService);
  });

  describe('Service methods', () => {
    describe('createUsuarioTemporalFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createUsuarioTemporalFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            nombres: expect.any(Object),
            apellidos: expect.any(Object),
            correo: expect.any(Object),
            estadoVerificacion: expect.any(Object),
            usuarioCreacion: expect.any(Object),
            fechaCreacion: expect.any(Object),
            usuarioModificacion: expect.any(Object),
            fechaModificacion: expect.any(Object),
            usuario: expect.any(Object),
            correoValidacion: expect.any(Object),
          }),
        );
      });

      it('passing IUsuarioTemporal should create a new form with FormGroup', () => {
        const formGroup = service.createUsuarioTemporalFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            nombres: expect.any(Object),
            apellidos: expect.any(Object),
            correo: expect.any(Object),
            estadoVerificacion: expect.any(Object),
            usuarioCreacion: expect.any(Object),
            fechaCreacion: expect.any(Object),
            usuarioModificacion: expect.any(Object),
            fechaModificacion: expect.any(Object),
            usuario: expect.any(Object),
            correoValidacion: expect.any(Object),
          }),
        );
      });
    });

    describe('getUsuarioTemporal', () => {
      it('should return NewUsuarioTemporal for default UsuarioTemporal initial value', () => {
        const formGroup = service.createUsuarioTemporalFormGroup(sampleWithNewData);

        const usuarioTemporal = service.getUsuarioTemporal(formGroup);

        expect(usuarioTemporal).toMatchObject(sampleWithNewData);
      });

      it('should return NewUsuarioTemporal for empty UsuarioTemporal initial value', () => {
        const formGroup = service.createUsuarioTemporalFormGroup();

        const usuarioTemporal = service.getUsuarioTemporal(formGroup);

        expect(usuarioTemporal).toMatchObject({});
      });

      it('should return IUsuarioTemporal', () => {
        const formGroup = service.createUsuarioTemporalFormGroup(sampleWithRequiredData);

        const usuarioTemporal = service.getUsuarioTemporal(formGroup);

        expect(usuarioTemporal).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IUsuarioTemporal should not enable id FormControl', () => {
        const formGroup = service.createUsuarioTemporalFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewUsuarioTemporal should disable id FormControl', () => {
        const formGroup = service.createUsuarioTemporalFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
