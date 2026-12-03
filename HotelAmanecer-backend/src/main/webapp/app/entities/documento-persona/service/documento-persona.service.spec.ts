import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { DATE_FORMAT } from 'app/config';
import { IDocumentoPersona } from '../documento-persona.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../documento-persona.test-samples';

import { DocumentoPersonaService, RestDocumentoPersona } from './documento-persona.service';

const requireRestSample: RestDocumentoPersona = {
  ...sampleWithRequiredData,
  fechaVencimiento: sampleWithRequiredData.fechaVencimiento?.format(DATE_FORMAT),
  fechaCreacion: sampleWithRequiredData.fechaCreacion?.toJSON(),
  fechaModificacion: sampleWithRequiredData.fechaModificacion?.toJSON(),
};

describe('DocumentoPersona Service', () => {
  let service: DocumentoPersonaService;
  let httpMock: HttpTestingController;
  let expectedResult: IDocumentoPersona | IDocumentoPersona[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(DocumentoPersonaService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a DocumentoPersona', () => {
      const documentoPersona = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(documentoPersona).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a DocumentoPersona', () => {
      const documentoPersona = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(documentoPersona).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a DocumentoPersona', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of DocumentoPersona', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a DocumentoPersona', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addDocumentoPersonaToCollectionIfMissing', () => {
      it('should add a DocumentoPersona to an empty array', () => {
        const documentoPersona: IDocumentoPersona = sampleWithRequiredData;
        expectedResult = service.addDocumentoPersonaToCollectionIfMissing([], documentoPersona);
        expect(expectedResult).toEqual([documentoPersona]);
      });

      it('should not add a DocumentoPersona to an array that contains it', () => {
        const documentoPersona: IDocumentoPersona = sampleWithRequiredData;
        const documentoPersonaCollection: IDocumentoPersona[] = [
          {
            ...documentoPersona,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addDocumentoPersonaToCollectionIfMissing(documentoPersonaCollection, documentoPersona);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a DocumentoPersona to an array that doesn't contain it", () => {
        const documentoPersona: IDocumentoPersona = sampleWithRequiredData;
        const documentoPersonaCollection: IDocumentoPersona[] = [sampleWithPartialData];
        expectedResult = service.addDocumentoPersonaToCollectionIfMissing(documentoPersonaCollection, documentoPersona);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(documentoPersona);
      });

      it('should add only unique DocumentoPersona to an array', () => {
        const documentoPersonaArray: IDocumentoPersona[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const documentoPersonaCollection: IDocumentoPersona[] = [sampleWithRequiredData];
        expectedResult = service.addDocumentoPersonaToCollectionIfMissing(documentoPersonaCollection, ...documentoPersonaArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const documentoPersona: IDocumentoPersona = sampleWithRequiredData;
        const documentoPersona2: IDocumentoPersona = sampleWithPartialData;
        expectedResult = service.addDocumentoPersonaToCollectionIfMissing([], documentoPersona, documentoPersona2);
        expect(expectedResult).toEqual([documentoPersona, documentoPersona2]);
      });

      it('should accept null and undefined values', () => {
        const documentoPersona: IDocumentoPersona = sampleWithRequiredData;
        expectedResult = service.addDocumentoPersonaToCollectionIfMissing([], null, documentoPersona, undefined);
        expect(expectedResult).toEqual([documentoPersona]);
      });

      it('should return initial array if no DocumentoPersona is added', () => {
        const documentoPersonaCollection: IDocumentoPersona[] = [sampleWithRequiredData];
        expectedResult = service.addDocumentoPersonaToCollectionIfMissing(documentoPersonaCollection, undefined, null);
        expect(expectedResult).toEqual(documentoPersonaCollection);
      });
    });

    describe('compareDocumentoPersona', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareDocumentoPersona(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 29662 };
        const entity2 = null;

        const compareResult1 = service.compareDocumentoPersona(entity1, entity2);
        const compareResult2 = service.compareDocumentoPersona(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 29662 };
        const entity2 = { id: 29655 };

        const compareResult1 = service.compareDocumentoPersona(entity1, entity2);
        const compareResult2 = service.compareDocumentoPersona(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return true if primaryKey matches', () => {
        const entity1 = { id: 29662 };
        const entity2 = { id: 29662 };

        const compareResult1 = service.compareDocumentoPersona(entity1, entity2);
        const compareResult2 = service.compareDocumentoPersona(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
