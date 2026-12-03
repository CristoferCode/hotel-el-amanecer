import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ICorreoValidacion } from '../correo-validacion.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../correo-validacion.test-samples';

import { CorreoValidacionService, RestCorreoValidacion } from './correo-validacion.service';

const requireRestSample: RestCorreoValidacion = {
  ...sampleWithRequiredData,
  fechaExpiracion: sampleWithRequiredData.fechaExpiracion?.toJSON(),
  fechaCreacion: sampleWithRequiredData.fechaCreacion?.toJSON(),
  fechaModificacion: sampleWithRequiredData.fechaModificacion?.toJSON(),
};

describe('CorreoValidacion Service', () => {
  let service: CorreoValidacionService;
  let httpMock: HttpTestingController;
  let expectedResult: ICorreoValidacion | ICorreoValidacion[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(CorreoValidacionService);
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

    it('should create a CorreoValidacion', () => {
      const correoValidacion = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(correoValidacion).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a CorreoValidacion', () => {
      const correoValidacion = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(correoValidacion).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a CorreoValidacion', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of CorreoValidacion', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a CorreoValidacion', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addCorreoValidacionToCollectionIfMissing', () => {
      it('should add a CorreoValidacion to an empty array', () => {
        const correoValidacion: ICorreoValidacion = sampleWithRequiredData;
        expectedResult = service.addCorreoValidacionToCollectionIfMissing([], correoValidacion);
        expect(expectedResult).toEqual([correoValidacion]);
      });

      it('should not add a CorreoValidacion to an array that contains it', () => {
        const correoValidacion: ICorreoValidacion = sampleWithRequiredData;
        const correoValidacionCollection: ICorreoValidacion[] = [
          {
            ...correoValidacion,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addCorreoValidacionToCollectionIfMissing(correoValidacionCollection, correoValidacion);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a CorreoValidacion to an array that doesn't contain it", () => {
        const correoValidacion: ICorreoValidacion = sampleWithRequiredData;
        const correoValidacionCollection: ICorreoValidacion[] = [sampleWithPartialData];
        expectedResult = service.addCorreoValidacionToCollectionIfMissing(correoValidacionCollection, correoValidacion);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(correoValidacion);
      });

      it('should add only unique CorreoValidacion to an array', () => {
        const correoValidacionArray: ICorreoValidacion[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const correoValidacionCollection: ICorreoValidacion[] = [sampleWithRequiredData];
        expectedResult = service.addCorreoValidacionToCollectionIfMissing(correoValidacionCollection, ...correoValidacionArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const correoValidacion: ICorreoValidacion = sampleWithRequiredData;
        const correoValidacion2: ICorreoValidacion = sampleWithPartialData;
        expectedResult = service.addCorreoValidacionToCollectionIfMissing([], correoValidacion, correoValidacion2);
        expect(expectedResult).toEqual([correoValidacion, correoValidacion2]);
      });

      it('should accept null and undefined values', () => {
        const correoValidacion: ICorreoValidacion = sampleWithRequiredData;
        expectedResult = service.addCorreoValidacionToCollectionIfMissing([], null, correoValidacion, undefined);
        expect(expectedResult).toEqual([correoValidacion]);
      });

      it('should return initial array if no CorreoValidacion is added', () => {
        const correoValidacionCollection: ICorreoValidacion[] = [sampleWithRequiredData];
        expectedResult = service.addCorreoValidacionToCollectionIfMissing(correoValidacionCollection, undefined, null);
        expect(expectedResult).toEqual(correoValidacionCollection);
      });
    });

    describe('compareCorreoValidacion', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareCorreoValidacion(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 23006 };
        const entity2 = null;

        const compareResult1 = service.compareCorreoValidacion(entity1, entity2);
        const compareResult2 = service.compareCorreoValidacion(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 23006 };
        const entity2 = { id: 8942 };

        const compareResult1 = service.compareCorreoValidacion(entity1, entity2);
        const compareResult2 = service.compareCorreoValidacion(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return true if primaryKey matches', () => {
        const entity1 = { id: 23006 };
        const entity2 = { id: 23006 };

        const compareResult1 = service.compareCorreoValidacion(entity1, entity2);
        const compareResult2 = service.compareCorreoValidacion(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
