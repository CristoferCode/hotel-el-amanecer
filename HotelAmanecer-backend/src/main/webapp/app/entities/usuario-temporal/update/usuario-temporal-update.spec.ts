import { beforeEach, describe, expect, it, vi } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { ICorreoValidacion } from 'app/entities/correo-validacion/correo-validacion.model';
import { CorreoValidacionService } from 'app/entities/correo-validacion/service/correo-validacion.service';
import { UsuarioService } from 'app/entities/usuario/service/usuario.service';
import { IUsuario } from 'app/entities/usuario/usuario.model';
import { UsuarioTemporalService } from '../service/usuario-temporal.service';
import { IUsuarioTemporal } from '../usuario-temporal.model';

import { UsuarioTemporalFormService } from './usuario-temporal-form.service';
import { UsuarioTemporalUpdate } from './usuario-temporal-update';

describe('UsuarioTemporal Management Update Component', () => {
  let comp: UsuarioTemporalUpdate;
  let fixture: ComponentFixture<UsuarioTemporalUpdate>;
  let activatedRoute: ActivatedRoute;
  let usuarioTemporalFormService: UsuarioTemporalFormService;
  let usuarioTemporalService: UsuarioTemporalService;
  let usuarioService: UsuarioService;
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

    fixture = TestBed.createComponent(UsuarioTemporalUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    usuarioTemporalFormService = TestBed.inject(UsuarioTemporalFormService);
    usuarioTemporalService = TestBed.inject(UsuarioTemporalService);
    usuarioService = TestBed.inject(UsuarioService);
    correoValidacionService = TestBed.inject(CorreoValidacionService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call usuario query and add missing value', () => {
      const usuarioTemporal: IUsuarioTemporal = { id: 379 };
      const usuario: IUsuario = { id: 544 };
      usuarioTemporal.usuario = usuario;

      const usuarioCollection: IUsuario[] = [{ id: 544 }];
      vi.spyOn(usuarioService, 'query').mockReturnValue(of(new HttpResponse({ body: usuarioCollection })));
      const expectedCollection: IUsuario[] = [usuario, ...usuarioCollection];
      vi.spyOn(usuarioService, 'addUsuarioToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ usuarioTemporal });
      comp.ngOnInit();

      expect(usuarioService.query).toHaveBeenCalled();
      expect(usuarioService.addUsuarioToCollectionIfMissing).toHaveBeenCalledWith(usuarioCollection, usuario);
      expect(comp.usuariosCollection()).toEqual(expectedCollection);
    });

    it('should call correoValidacion query and add missing value', () => {
      const usuarioTemporal: IUsuarioTemporal = { id: 379 };
      const correoValidacion: ICorreoValidacion = { id: 23006 };
      usuarioTemporal.correoValidacion = correoValidacion;

      const correoValidacionCollection: ICorreoValidacion[] = [{ id: 23006 }];
      vi.spyOn(correoValidacionService, 'query').mockReturnValue(of(new HttpResponse({ body: correoValidacionCollection })));
      const expectedCollection: ICorreoValidacion[] = [correoValidacion, ...correoValidacionCollection];
      vi.spyOn(correoValidacionService, 'addCorreoValidacionToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ usuarioTemporal });
      comp.ngOnInit();

      expect(correoValidacionService.query).toHaveBeenCalled();
      expect(correoValidacionService.addCorreoValidacionToCollectionIfMissing).toHaveBeenCalledWith(
        correoValidacionCollection,
        correoValidacion,
      );
      expect(comp.correoValidacionsCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const usuarioTemporal: IUsuarioTemporal = { id: 379 };
      const usuario: IUsuario = { id: 544 };
      usuarioTemporal.usuario = usuario;
      const correoValidacion: ICorreoValidacion = { id: 23006 };
      usuarioTemporal.correoValidacion = correoValidacion;

      activatedRoute.data = of({ usuarioTemporal });
      comp.ngOnInit();

      expect(comp.usuariosCollection()).toContainEqual(usuario);
      expect(comp.correoValidacionsCollection()).toContainEqual(correoValidacion);
      expect(comp.usuarioTemporal).toEqual(usuarioTemporal);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IUsuarioTemporal>();
      const usuarioTemporal = { id: 11572 };
      vi.spyOn(usuarioTemporalFormService, 'getUsuarioTemporal').mockReturnValue(usuarioTemporal);
      vi.spyOn(usuarioTemporalService, 'update').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ usuarioTemporal });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(usuarioTemporal);
      saveSubject.complete();

      // THEN
      expect(usuarioTemporalFormService.getUsuarioTemporal).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(usuarioTemporalService.update).toHaveBeenCalledWith(expect.objectContaining(usuarioTemporal));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IUsuarioTemporal>();
      const usuarioTemporal = { id: 11572 };
      vi.spyOn(usuarioTemporalFormService, 'getUsuarioTemporal').mockReturnValue({ id: null });
      vi.spyOn(usuarioTemporalService, 'create').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ usuarioTemporal: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(usuarioTemporal);
      saveSubject.complete();

      // THEN
      expect(usuarioTemporalFormService.getUsuarioTemporal).toHaveBeenCalled();
      expect(usuarioTemporalService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IUsuarioTemporal>();
      const usuarioTemporal = { id: 11572 };
      vi.spyOn(usuarioTemporalService, 'update').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ usuarioTemporal });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(usuarioTemporalService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareUsuario', () => {
      it('should forward to usuarioService', () => {
        const entity = { id: 544 };
        const entity2 = { id: 13162 };
        vi.spyOn(usuarioService, 'compareUsuario');
        comp.compareUsuario(entity, entity2);
        expect(usuarioService.compareUsuario).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareCorreoValidacion', () => {
      it('should forward to correoValidacionService', () => {
        const entity = { id: 23006 };
        const entity2 = { id: 8942 };
        vi.spyOn(correoValidacionService, 'compareCorreoValidacion');
        comp.compareCorreoValidacion(entity, entity2);
        expect(correoValidacionService.compareCorreoValidacion).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
