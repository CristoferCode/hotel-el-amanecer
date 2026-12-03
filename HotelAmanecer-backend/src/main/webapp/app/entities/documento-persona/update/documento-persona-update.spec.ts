import { beforeEach, describe, expect, it, vi } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { UsuarioService } from 'app/entities/usuario/service/usuario.service';
import { IUsuario } from 'app/entities/usuario/usuario.model';
import { UsuarioTemporalService } from 'app/entities/usuario-temporal/service/usuario-temporal.service';
import { IUsuarioTemporal } from 'app/entities/usuario-temporal/usuario-temporal.model';
import { IDocumentoPersona } from '../documento-persona.model';
import { DocumentoPersonaService } from '../service/documento-persona.service';

import { DocumentoPersonaFormService } from './documento-persona-form.service';
import { DocumentoPersonaUpdate } from './documento-persona-update';

describe('DocumentoPersona Management Update Component', () => {
  let comp: DocumentoPersonaUpdate;
  let fixture: ComponentFixture<DocumentoPersonaUpdate>;
  let activatedRoute: ActivatedRoute;
  let documentoPersonaFormService: DocumentoPersonaFormService;
  let documentoPersonaService: DocumentoPersonaService;
  let usuarioTemporalService: UsuarioTemporalService;
  let usuarioService: UsuarioService;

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

    fixture = TestBed.createComponent(DocumentoPersonaUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    documentoPersonaFormService = TestBed.inject(DocumentoPersonaFormService);
    documentoPersonaService = TestBed.inject(DocumentoPersonaService);
    usuarioTemporalService = TestBed.inject(UsuarioTemporalService);
    usuarioService = TestBed.inject(UsuarioService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call UsuarioTemporal query and add missing value', () => {
      const documentoPersona: IDocumentoPersona = { id: 29655 };
      const usuarioTemporal: IUsuarioTemporal = { id: 11572 };
      documentoPersona.usuarioTemporal = usuarioTemporal;

      const usuarioTemporalCollection: IUsuarioTemporal[] = [{ id: 11572 }];
      vi.spyOn(usuarioTemporalService, 'query').mockReturnValue(of(new HttpResponse({ body: usuarioTemporalCollection })));
      const additionalUsuarioTemporals = [usuarioTemporal];
      const expectedCollection: IUsuarioTemporal[] = [...additionalUsuarioTemporals, ...usuarioTemporalCollection];
      vi.spyOn(usuarioTemporalService, 'addUsuarioTemporalToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ documentoPersona });
      comp.ngOnInit();

      expect(usuarioTemporalService.query).toHaveBeenCalled();
      expect(usuarioTemporalService.addUsuarioTemporalToCollectionIfMissing).toHaveBeenCalledWith(
        usuarioTemporalCollection,
        ...additionalUsuarioTemporals.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.usuarioTemporalsSharedCollection()).toEqual(expectedCollection);
    });

    it('should call Usuario query and add missing value', () => {
      const documentoPersona: IDocumentoPersona = { id: 29655 };
      const usuario: IUsuario = { id: 544 };
      documentoPersona.usuario = usuario;

      const usuarioCollection: IUsuario[] = [{ id: 544 }];
      vi.spyOn(usuarioService, 'query').mockReturnValue(of(new HttpResponse({ body: usuarioCollection })));
      const additionalUsuarios = [usuario];
      const expectedCollection: IUsuario[] = [...additionalUsuarios, ...usuarioCollection];
      vi.spyOn(usuarioService, 'addUsuarioToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ documentoPersona });
      comp.ngOnInit();

      expect(usuarioService.query).toHaveBeenCalled();
      expect(usuarioService.addUsuarioToCollectionIfMissing).toHaveBeenCalledWith(
        usuarioCollection,
        ...additionalUsuarios.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.usuariosSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const documentoPersona: IDocumentoPersona = { id: 29655 };
      const usuarioTemporal: IUsuarioTemporal = { id: 11572 };
      documentoPersona.usuarioTemporal = usuarioTemporal;
      const usuario: IUsuario = { id: 544 };
      documentoPersona.usuario = usuario;

      activatedRoute.data = of({ documentoPersona });
      comp.ngOnInit();

      expect(comp.usuarioTemporalsSharedCollection()).toContainEqual(usuarioTemporal);
      expect(comp.usuariosSharedCollection()).toContainEqual(usuario);
      expect(comp.documentoPersona).toEqual(documentoPersona);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IDocumentoPersona>();
      const documentoPersona = { id: 29662 };
      vi.spyOn(documentoPersonaFormService, 'getDocumentoPersona').mockReturnValue(documentoPersona);
      vi.spyOn(documentoPersonaService, 'update').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ documentoPersona });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(documentoPersona);
      saveSubject.complete();

      // THEN
      expect(documentoPersonaFormService.getDocumentoPersona).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(documentoPersonaService.update).toHaveBeenCalledWith(expect.objectContaining(documentoPersona));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IDocumentoPersona>();
      const documentoPersona = { id: 29662 };
      vi.spyOn(documentoPersonaFormService, 'getDocumentoPersona').mockReturnValue({ id: null });
      vi.spyOn(documentoPersonaService, 'create').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ documentoPersona: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(documentoPersona);
      saveSubject.complete();

      // THEN
      expect(documentoPersonaFormService.getDocumentoPersona).toHaveBeenCalled();
      expect(documentoPersonaService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IDocumentoPersona>();
      const documentoPersona = { id: 29662 };
      vi.spyOn(documentoPersonaService, 'update').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ documentoPersona });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(documentoPersonaService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareUsuarioTemporal', () => {
      it('should forward to usuarioTemporalService', () => {
        const entity = { id: 11572 };
        const entity2 = { id: 379 };
        vi.spyOn(usuarioTemporalService, 'compareUsuarioTemporal');
        comp.compareUsuarioTemporal(entity, entity2);
        expect(usuarioTemporalService.compareUsuarioTemporal).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareUsuario', () => {
      it('should forward to usuarioService', () => {
        const entity = { id: 544 };
        const entity2 = { id: 13162 };
        vi.spyOn(usuarioService, 'compareUsuario');
        comp.compareUsuario(entity, entity2);
        expect(usuarioService.compareUsuario).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
