import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../documento-persona.test-samples';

import { DocumentoPersonaFormService } from './documento-persona-form.service';

describe('DocumentoPersona Form Service', () => {
  let service: DocumentoPersonaFormService;

  beforeEach(() => {
    service = TestBed.inject(DocumentoPersonaFormService);
  });

  describe('Service methods', () => {
    describe('createDocumentoPersonaFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createDocumentoPersonaFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            tipoDocumento: expect.any(Object),
            numeroDocumento: expect.any(Object),
            fechaVencimiento: expect.any(Object),
            usuarioCreacion: expect.any(Object),
            fechaCreacion: expect.any(Object),
            usuarioModificacion: expect.any(Object),
            fechaModificacion: expect.any(Object),
            usuarioTemporal: expect.any(Object),
            usuario: expect.any(Object),
          }),
        );
      });

      it('passing IDocumentoPersona should create a new form with FormGroup', () => {
        const formGroup = service.createDocumentoPersonaFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            tipoDocumento: expect.any(Object),
            numeroDocumento: expect.any(Object),
            fechaVencimiento: expect.any(Object),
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

    describe('getDocumentoPersona', () => {
      it('should return NewDocumentoPersona for default DocumentoPersona initial value', () => {
        const formGroup = service.createDocumentoPersonaFormGroup(sampleWithNewData);

        const documentoPersona = service.getDocumentoPersona(formGroup);

        expect(documentoPersona).toMatchObject(sampleWithNewData);
      });

      it('should return NewDocumentoPersona for empty DocumentoPersona initial value', () => {
        const formGroup = service.createDocumentoPersonaFormGroup();

        const documentoPersona = service.getDocumentoPersona(formGroup);

        expect(documentoPersona).toMatchObject({});
      });

      it('should return IDocumentoPersona', () => {
        const formGroup = service.createDocumentoPersonaFormGroup(sampleWithRequiredData);

        const documentoPersona = service.getDocumentoPersona(formGroup);

        expect(documentoPersona).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IDocumentoPersona should not enable id FormControl', () => {
        const formGroup = service.createDocumentoPersonaFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewDocumentoPersona should disable id FormControl', () => {
        const formGroup = service.createDocumentoPersonaFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
