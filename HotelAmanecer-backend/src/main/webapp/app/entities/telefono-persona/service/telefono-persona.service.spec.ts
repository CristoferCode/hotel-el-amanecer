import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ITelefonoPersona } from '../telefono-persona.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../telefono-persona.test-samples';

import { RestTelefonoPersona, TelefonoPersonaService } from './telefono-persona.service';

const requireRestSample: RestTelefonoPersona = {
  ...sampleWithRequiredData,
  fechaCreacion: sampleWithRequiredData.fechaCreacion?.toJSON(),
  fechaModificacion: sampleWithRequiredData.fechaModificacion?.toJSON(),
};

describe('TelefonoPersona Service', () => {
  let service: TelefonoPersonaService;
  let httpMock: HttpTestingController;
  let expectedResult: ITelefonoPersona | ITelefonoPersona[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(TelefonoPersonaService);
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

    it('should create a TelefonoPersona', () => {
      const telefonoPersona = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(telefonoPersona).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a TelefonoPersona', () => {
      const telefonoPersona = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(telefonoPersona).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a TelefonoPersona', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of TelefonoPersona', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a TelefonoPersona', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addTelefonoPersonaToCollectionIfMissing', () => {
      it('should add a TelefonoPersona to an empty array', () => {
        const telefonoPersona: ITelefonoPersona = sampleWithRequiredData;
        expectedResult = service.addTelefonoPersonaToCollectionIfMissing([], telefonoPersona);
        expect(expectedResult).toEqual([telefonoPersona]);
      });

      it('should not add a TelefonoPersona to an array that contains it', () => {
        const telefonoPersona: ITelefonoPersona = sampleWithRequiredData;
        const telefonoPersonaCollection: ITelefonoPersona[] = [
          {
            ...telefonoPersona,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addTelefonoPersonaToCollectionIfMissing(telefonoPersonaCollection, telefonoPersona);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a TelefonoPersona to an array that doesn't contain it", () => {
        const telefonoPersona: ITelefonoPersona = sampleWithRequiredData;
        const telefonoPersonaCollection: ITelefonoPersona[] = [sampleWithPartialData];
        expectedResult = service.addTelefonoPersonaToCollectionIfMissing(telefonoPersonaCollection, telefonoPersona);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(telefonoPersona);
      });

      it('should add only unique TelefonoPersona to an array', () => {
        const telefonoPersonaArray: ITelefonoPersona[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const telefonoPersonaCollection: ITelefonoPersona[] = [sampleWithRequiredData];
        expectedResult = service.addTelefonoPersonaToCollectionIfMissing(telefonoPersonaCollection, ...telefonoPersonaArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const telefonoPersona: ITelefonoPersona = sampleWithRequiredData;
        const telefonoPersona2: ITelefonoPersona = sampleWithPartialData;
        expectedResult = service.addTelefonoPersonaToCollectionIfMissing([], telefonoPersona, telefonoPersona2);
        expect(expectedResult).toEqual([telefonoPersona, telefonoPersona2]);
      });

      it('should accept null and undefined values', () => {
        const telefonoPersona: ITelefonoPersona = sampleWithRequiredData;
        expectedResult = service.addTelefonoPersonaToCollectionIfMissing([], null, telefonoPersona, undefined);
        expect(expectedResult).toEqual([telefonoPersona]);
      });

      it('should return initial array if no TelefonoPersona is added', () => {
        const telefonoPersonaCollection: ITelefonoPersona[] = [sampleWithRequiredData];
        expectedResult = service.addTelefonoPersonaToCollectionIfMissing(telefonoPersonaCollection, undefined, null);
        expect(expectedResult).toEqual(telefonoPersonaCollection);
      });
    });

    describe('compareTelefonoPersona', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareTelefonoPersona(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 7587 };
        const entity2 = null;

        const compareResult1 = service.compareTelefonoPersona(entity1, entity2);
        const compareResult2 = service.compareTelefonoPersona(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 7587 };
        const entity2 = { id: 13382 };

        const compareResult1 = service.compareTelefonoPersona(entity1, entity2);
        const compareResult2 = service.compareTelefonoPersona(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return true if primaryKey matches', () => {
        const entity1 = { id: 7587 };
        const entity2 = { id: 7587 };

        const compareResult1 = service.compareTelefonoPersona(entity1, entity2);
        const compareResult2 = service.compareTelefonoPersona(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
