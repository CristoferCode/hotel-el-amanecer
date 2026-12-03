import { beforeEach, describe, expect, it, vi } from 'vitest';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { ICorreoValidacion } from '../correo-validacion.model';
import { CorreoValidacionService } from '../service/correo-validacion.service';

import { CorreoValidacionFormService } from './correo-validacion-form.service';
import { CorreoValidacionUpdate } from './correo-validacion-update';

describe('CorreoValidacion Management Update Component', () => {
  let comp: CorreoValidacionUpdate;
  let fixture: ComponentFixture<CorreoValidacionUpdate>;
  let activatedRoute: ActivatedRoute;
  let correoValidacionFormService: CorreoValidacionFormService;
  let correoValidacionService: CorreoValidacionService;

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

    fixture = TestBed.createComponent(CorreoValidacionUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    correoValidacionFormService = TestBed.inject(CorreoValidacionFormService);
    correoValidacionService = TestBed.inject(CorreoValidacionService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const correoValidacion: ICorreoValidacion = { id: 8942 };

      activatedRoute.data = of({ correoValidacion });
      comp.ngOnInit();

      expect(comp.correoValidacion).toEqual(correoValidacion);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<ICorreoValidacion>();
      const correoValidacion = { id: 23006 };
      vi.spyOn(correoValidacionFormService, 'getCorreoValidacion').mockReturnValue(correoValidacion);
      vi.spyOn(correoValidacionService, 'update').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ correoValidacion });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(correoValidacion);
      saveSubject.complete();

      // THEN
      expect(correoValidacionFormService.getCorreoValidacion).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(correoValidacionService.update).toHaveBeenCalledWith(expect.objectContaining(correoValidacion));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<ICorreoValidacion>();
      const correoValidacion = { id: 23006 };
      vi.spyOn(correoValidacionFormService, 'getCorreoValidacion').mockReturnValue({ id: null });
      vi.spyOn(correoValidacionService, 'create').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ correoValidacion: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(correoValidacion);
      saveSubject.complete();

      // THEN
      expect(correoValidacionFormService.getCorreoValidacion).toHaveBeenCalled();
      expect(correoValidacionService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<ICorreoValidacion>();
      const correoValidacion = { id: 23006 };
      vi.spyOn(correoValidacionService, 'update').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ correoValidacion });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(correoValidacionService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
