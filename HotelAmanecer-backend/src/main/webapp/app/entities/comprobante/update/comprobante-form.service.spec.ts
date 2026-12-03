import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../comprobante.test-samples';

import { ComprobanteFormService } from './comprobante-form.service';

describe('Comprobante Form Service', () => {
  let service: ComprobanteFormService;

  beforeEach(() => {
    service = TestBed.inject(ComprobanteFormService);
  });

  describe('Service methods', () => {
    describe('createComprobanteFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createComprobanteFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            codigoComprobante: expect.any(Object),
            contenidoQr: expect.any(Object),
            pdfUrl: expect.any(Object),
            fechaEmision: expect.any(Object),
            usuarioCreacion: expect.any(Object),
            fechaCreacion: expect.any(Object),
            usuarioModificacion: expect.any(Object),
            fechaModificacion: expect.any(Object),
            reserva: expect.any(Object),
          }),
        );
      });

      it('passing IComprobante should create a new form with FormGroup', () => {
        const formGroup = service.createComprobanteFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            codigoComprobante: expect.any(Object),
            contenidoQr: expect.any(Object),
            pdfUrl: expect.any(Object),
            fechaEmision: expect.any(Object),
            usuarioCreacion: expect.any(Object),
            fechaCreacion: expect.any(Object),
            usuarioModificacion: expect.any(Object),
            fechaModificacion: expect.any(Object),
            reserva: expect.any(Object),
          }),
        );
      });
    });

    describe('getComprobante', () => {
      it('should return NewComprobante for default Comprobante initial value', () => {
        const formGroup = service.createComprobanteFormGroup(sampleWithNewData);

        const comprobante = service.getComprobante(formGroup);

        expect(comprobante).toMatchObject(sampleWithNewData);
      });

      it('should return NewComprobante for empty Comprobante initial value', () => {
        const formGroup = service.createComprobanteFormGroup();

        const comprobante = service.getComprobante(formGroup);

        expect(comprobante).toMatchObject({});
      });

      it('should return IComprobante', () => {
        const formGroup = service.createComprobanteFormGroup(sampleWithRequiredData);

        const comprobante = service.getComprobante(formGroup);

        expect(comprobante).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IComprobante should not enable id FormControl', () => {
        const formGroup = service.createComprobanteFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewComprobante should disable id FormControl', () => {
        const formGroup = service.createComprobanteFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
