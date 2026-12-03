import { beforeEach, describe, expect, it, vi } from 'vitest';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IHabitacion } from '../habitacion.model';
import { HabitacionService } from '../service/habitacion.service';

import { HabitacionFormService } from './habitacion-form.service';
import { HabitacionUpdate } from './habitacion-update';

describe('Habitacion Management Update Component', () => {
  let comp: HabitacionUpdate;
  let fixture: ComponentFixture<HabitacionUpdate>;
  let activatedRoute: ActivatedRoute;
  let habitacionFormService: HabitacionFormService;
  let habitacionService: HabitacionService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideTranslateService(),
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    });

    fixture = TestBed.createComponent(HabitacionUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    habitacionFormService = TestBed.inject(HabitacionFormService);
    habitacionService = TestBed.inject(HabitacionService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const habitacion: IHabitacion = { id: 14358 };

      activatedRoute.data = of({ habitacion });
      comp.ngOnInit();

      expect(comp.habitacion).toEqual(habitacion);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IHabitacion>();
      const habitacion = { id: 22720 };
      vi.spyOn(habitacionFormService, 'getHabitacion').mockReturnValue(habitacion);
      vi.spyOn(habitacionService, 'update').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ habitacion });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(habitacion);
      saveSubject.complete();

      // THEN
      expect(habitacionFormService.getHabitacion).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(habitacionService.update).toHaveBeenCalledWith(expect.objectContaining(habitacion));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IHabitacion>();
      const habitacion = { id: 22720 };
      vi.spyOn(habitacionFormService, 'getHabitacion').mockReturnValue({ id: null });
      vi.spyOn(habitacionService, 'create').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ habitacion: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(habitacion);
      saveSubject.complete();

      // THEN
      expect(habitacionFormService.getHabitacion).toHaveBeenCalled();
      expect(habitacionService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IHabitacion>();
      const habitacion = { id: 22720 };
      vi.spyOn(habitacionService, 'update').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ habitacion });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(habitacionService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
