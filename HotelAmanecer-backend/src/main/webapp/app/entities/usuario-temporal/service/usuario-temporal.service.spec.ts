import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IUsuarioTemporal } from '../usuario-temporal.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../usuario-temporal.test-samples';

import { RestUsuarioTemporal, UsuarioTemporalService } from './usuario-temporal.service';

const requireRestSample: RestUsuarioTemporal = {
  ...sampleWithRequiredData,
  fechaCreacion: sampleWithRequiredData.fechaCreacion?.toJSON(),
  fechaModificacion: sampleWithRequiredData.fechaModificacion?.toJSON(),
};

describe('UsuarioTemporal Service', () => {
  let service: UsuarioTemporalService;
  let httpMock: HttpTestingController;
  let expectedResult: IUsuarioTemporal | IUsuarioTemporal[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(UsuarioTemporalService);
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

    it('should create a UsuarioTemporal', () => {
      const usuarioTemporal = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(usuarioTemporal).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a UsuarioTemporal', () => {
      const usuarioTemporal = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(usuarioTemporal).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a UsuarioTemporal', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of UsuarioTemporal', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a UsuarioTemporal', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addUsuarioTemporalToCollectionIfMissing', () => {
      it('should add a UsuarioTemporal to an empty array', () => {
        const usuarioTemporal: IUsuarioTemporal = sampleWithRequiredData;
        expectedResult = service.addUsuarioTemporalToCollectionIfMissing([], usuarioTemporal);
        expect(expectedResult).toEqual([usuarioTemporal]);
      });

      it('should not add a UsuarioTemporal to an array that contains it', () => {
        const usuarioTemporal: IUsuarioTemporal = sampleWithRequiredData;
        const usuarioTemporalCollection: IUsuarioTemporal[] = [
          {
            ...usuarioTemporal,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addUsuarioTemporalToCollectionIfMissing(usuarioTemporalCollection, usuarioTemporal);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a UsuarioTemporal to an array that doesn't contain it", () => {
        const usuarioTemporal: IUsuarioTemporal = sampleWithRequiredData;
        const usuarioTemporalCollection: IUsuarioTemporal[] = [sampleWithPartialData];
        expectedResult = service.addUsuarioTemporalToCollectionIfMissing(usuarioTemporalCollection, usuarioTemporal);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(usuarioTemporal);
      });

      it('should add only unique UsuarioTemporal to an array', () => {
        const usuarioTemporalArray: IUsuarioTemporal[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const usuarioTemporalCollection: IUsuarioTemporal[] = [sampleWithRequiredData];
        expectedResult = service.addUsuarioTemporalToCollectionIfMissing(usuarioTemporalCollection, ...usuarioTemporalArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const usuarioTemporal: IUsuarioTemporal = sampleWithRequiredData;
        const usuarioTemporal2: IUsuarioTemporal = sampleWithPartialData;
        expectedResult = service.addUsuarioTemporalToCollectionIfMissing([], usuarioTemporal, usuarioTemporal2);
        expect(expectedResult).toEqual([usuarioTemporal, usuarioTemporal2]);
      });

      it('should accept null and undefined values', () => {
        const usuarioTemporal: IUsuarioTemporal = sampleWithRequiredData;
        expectedResult = service.addUsuarioTemporalToCollectionIfMissing([], null, usuarioTemporal, undefined);
        expect(expectedResult).toEqual([usuarioTemporal]);
      });

      it('should return initial array if no UsuarioTemporal is added', () => {
        const usuarioTemporalCollection: IUsuarioTemporal[] = [sampleWithRequiredData];
        expectedResult = service.addUsuarioTemporalToCollectionIfMissing(usuarioTemporalCollection, undefined, null);
        expect(expectedResult).toEqual(usuarioTemporalCollection);
      });
    });

    describe('compareUsuarioTemporal', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareUsuarioTemporal(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 11572 };
        const entity2 = null;

        const compareResult1 = service.compareUsuarioTemporal(entity1, entity2);
        const compareResult2 = service.compareUsuarioTemporal(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 11572 };
        const entity2 = { id: 379 };

        const compareResult1 = service.compareUsuarioTemporal(entity1, entity2);
        const compareResult2 = service.compareUsuarioTemporal(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return true if primaryKey matches', () => {
        const entity1 = { id: 11572 };
        const entity2 = { id: 11572 };

        const compareResult1 = service.compareUsuarioTemporal(entity1, entity2);
        const compareResult2 = service.compareUsuarioTemporal(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
