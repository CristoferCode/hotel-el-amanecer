import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../habitacion.test-samples';

import { HabitacionFormService } from './habitacion-form.service';

describe('Habitacion Form Service', () => {
  let service: HabitacionFormService;

  beforeEach(() => {
    service = TestBed.inject(HabitacionFormService);
  });

  describe('Service methods', () => {
    describe('createHabitacionFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createHabitacionFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            tipoHabitacion: expect.any(Object),
            numero: expect.any(Object),
            capacidad: expect.any(Object),
            precioPorNoche: expect.any(Object),
            estado: expect.any(Object),
            fechaFinLimpieza: expect.any(Object),
            usuarioCreacion: expect.any(Object),
            fechaCreacion: expect.any(Object),
            usuarioModificacion: expect.any(Object),
            fechaModificacion: expect.any(Object),
          }),
        );
      });

      it('passing IHabitacion should create a new form with FormGroup', () => {
        const formGroup = service.createHabitacionFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            tipoHabitacion: expect.any(Object),
            numero: expect.any(Object),
            capacidad: expect.any(Object),
            precioPorNoche: expect.any(Object),
            estado: expect.any(Object),
            fechaFinLimpieza: expect.any(Object),
            usuarioCreacion: expect.any(Object),
            fechaCreacion: expect.any(Object),
            usuarioModificacion: expect.any(Object),
            fechaModificacion: expect.any(Object),
          }),
        );
      });
    });

    describe('getHabitacion', () => {
      it('should return NewHabitacion for default Habitacion initial value', () => {
        const formGroup = service.createHabitacionFormGroup(sampleWithNewData);

        const habitacion = service.getHabitacion(formGroup);

        expect(habitacion).toMatchObject(sampleWithNewData);
      });

      it('should return NewHabitacion for empty Habitacion initial value', () => {
        const formGroup = service.createHabitacionFormGroup();

        const habitacion = service.getHabitacion(formGroup);

        expect(habitacion).toMatchObject({});
      });

      it('should return IHabitacion', () => {
        const formGroup = service.createHabitacionFormGroup(sampleWithRequiredData);

        const habitacion = service.getHabitacion(formGroup);

        expect(habitacion).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IHabitacion should not enable id FormControl', () => {
        const formGroup = service.createHabitacionFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewHabitacion should disable id FormControl', () => {
        const formGroup = service.createHabitacionFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
