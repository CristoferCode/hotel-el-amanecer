import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../telefono-persona.test-samples';

import { TelefonoPersonaFormService } from './telefono-persona-form.service';

describe('TelefonoPersona Form Service', () => {
  let service: TelefonoPersonaFormService;

  beforeEach(() => {
    service = TestBed.inject(TelefonoPersonaFormService);
  });

  describe('Service methods', () => {
    describe('createTelefonoPersonaFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createTelefonoPersonaFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            codigoPais: expect.any(Object),
            numeroTelefono: expect.any(Object),
            usuarioCreacion: expect.any(Object),
            fechaCreacion: expect.any(Object),
            usuarioModificacion: expect.any(Object),
            fechaModificacion: expect.any(Object),
            usuarioTemporal: expect.any(Object),
            usuario: expect.any(Object),
          }),
        );
      });

      it('passing ITelefonoPersona should create a new form with FormGroup', () => {
        const formGroup = service.createTelefonoPersonaFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            codigoPais: expect.any(Object),
            numeroTelefono: expect.any(Object),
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

    describe('getTelefonoPersona', () => {
      it('should return NewTelefonoPersona for default TelefonoPersona initial value', () => {
        const formGroup = service.createTelefonoPersonaFormGroup(sampleWithNewData);

        const telefonoPersona = service.getTelefonoPersona(formGroup);

        expect(telefonoPersona).toMatchObject(sampleWithNewData);
      });

      it('should return NewTelefonoPersona for empty TelefonoPersona initial value', () => {
        const formGroup = service.createTelefonoPersonaFormGroup();

        const telefonoPersona = service.getTelefonoPersona(formGroup);

        expect(telefonoPersona).toMatchObject({});
      });

      it('should return ITelefonoPersona', () => {
        const formGroup = service.createTelefonoPersonaFormGroup(sampleWithRequiredData);

        const telefonoPersona = service.getTelefonoPersona(formGroup);

        expect(telefonoPersona).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ITelefonoPersona should not enable id FormControl', () => {
        const formGroup = service.createTelefonoPersonaFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewTelefonoPersona should disable id FormControl', () => {
        const formGroup = service.createTelefonoPersonaFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
