import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IComprobante } from '../comprobante.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../comprobante.test-samples';

import { ComprobanteService, RestComprobante } from './comprobante.service';

const requireRestSample: RestComprobante = {
  ...sampleWithRequiredData,
  fechaEmision: sampleWithRequiredData.fechaEmision?.toJSON(),
  fechaCreacion: sampleWithRequiredData.fechaCreacion?.toJSON(),
  fechaModificacion: sampleWithRequiredData.fechaModificacion?.toJSON(),
};

describe('Comprobante Service', () => {
  let service: ComprobanteService;
  let httpMock: HttpTestingController;
  let expectedResult: IComprobante | IComprobante[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(ComprobanteService);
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

    it('should create a Comprobante', () => {
      const comprobante = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(comprobante).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a Comprobante', () => {
      const comprobante = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(comprobante).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a Comprobante', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of Comprobante', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a Comprobante', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addComprobanteToCollectionIfMissing', () => {
      it('should add a Comprobante to an empty array', () => {
        const comprobante: IComprobante = sampleWithRequiredData;
        expectedResult = service.addComprobanteToCollectionIfMissing([], comprobante);
        expect(expectedResult).toEqual([comprobante]);
      });

      it('should not add a Comprobante to an array that contains it', () => {
        const comprobante: IComprobante = sampleWithRequiredData;
        const comprobanteCollection: IComprobante[] = [
          {
            ...comprobante,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addComprobanteToCollectionIfMissing(comprobanteCollection, comprobante);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a Comprobante to an array that doesn't contain it", () => {
        const comprobante: IComprobante = sampleWithRequiredData;
        const comprobanteCollection: IComprobante[] = [sampleWithPartialData];
        expectedResult = service.addComprobanteToCollectionIfMissing(comprobanteCollection, comprobante);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(comprobante);
      });

      it('should add only unique Comprobante to an array', () => {
        const comprobanteArray: IComprobante[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const comprobanteCollection: IComprobante[] = [sampleWithRequiredData];
        expectedResult = service.addComprobanteToCollectionIfMissing(comprobanteCollection, ...comprobanteArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const comprobante: IComprobante = sampleWithRequiredData;
        const comprobante2: IComprobante = sampleWithPartialData;
        expectedResult = service.addComprobanteToCollectionIfMissing([], comprobante, comprobante2);
        expect(expectedResult).toEqual([comprobante, comprobante2]);
      });

      it('should accept null and undefined values', () => {
        const comprobante: IComprobante = sampleWithRequiredData;
        expectedResult = service.addComprobanteToCollectionIfMissing([], null, comprobante, undefined);
        expect(expectedResult).toEqual([comprobante]);
      });

      it('should return initial array if no Comprobante is added', () => {
        const comprobanteCollection: IComprobante[] = [sampleWithRequiredData];
        expectedResult = service.addComprobanteToCollectionIfMissing(comprobanteCollection, undefined, null);
        expect(expectedResult).toEqual(comprobanteCollection);
      });
    });

    describe('compareComprobante', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareComprobante(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 25288 };
        const entity2 = null;

        const compareResult1 = service.compareComprobante(entity1, entity2);
        const compareResult2 = service.compareComprobante(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 25288 };
        const entity2 = { id: 9034 };

        const compareResult1 = service.compareComprobante(entity1, entity2);
        const compareResult2 = service.compareComprobante(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return true if primaryKey matches', () => {
        const entity1 = { id: 25288 };
        const entity2 = { id: 25288 };

        const compareResult1 = service.compareComprobante(entity1, entity2);
        const compareResult2 = service.compareComprobante(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
