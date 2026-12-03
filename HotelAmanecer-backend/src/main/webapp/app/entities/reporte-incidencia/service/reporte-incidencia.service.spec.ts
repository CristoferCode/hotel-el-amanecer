import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IReporteIncidencia } from '../reporte-incidencia.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../reporte-incidencia.test-samples';

import { ReporteIncidenciaService, RestReporteIncidencia } from './reporte-incidencia.service';

const requireRestSample: RestReporteIncidencia = {
  ...sampleWithRequiredData,
  fechaCreacion: sampleWithRequiredData.fechaCreacion?.toJSON(),
  fechaModificacion: sampleWithRequiredData.fechaModificacion?.toJSON(),
};

describe('ReporteIncidencia Service', () => {
  let service: ReporteIncidenciaService;
  let httpMock: HttpTestingController;
  let expectedResult: IReporteIncidencia | IReporteIncidencia[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(ReporteIncidenciaService);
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

    it('should create a ReporteIncidencia', () => {
      const reporteIncidencia = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(reporteIncidencia).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a ReporteIncidencia', () => {
      const reporteIncidencia = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(reporteIncidencia).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a ReporteIncidencia', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of ReporteIncidencia', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a ReporteIncidencia', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addReporteIncidenciaToCollectionIfMissing', () => {
      it('should add a ReporteIncidencia to an empty array', () => {
        const reporteIncidencia: IReporteIncidencia = sampleWithRequiredData;
        expectedResult = service.addReporteIncidenciaToCollectionIfMissing([], reporteIncidencia);
        expect(expectedResult).toEqual([reporteIncidencia]);
      });

      it('should not add a ReporteIncidencia to an array that contains it', () => {
        const reporteIncidencia: IReporteIncidencia = sampleWithRequiredData;
        const reporteIncidenciaCollection: IReporteIncidencia[] = [
          {
            ...reporteIncidencia,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addReporteIncidenciaToCollectionIfMissing(reporteIncidenciaCollection, reporteIncidencia);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a ReporteIncidencia to an array that doesn't contain it", () => {
        const reporteIncidencia: IReporteIncidencia = sampleWithRequiredData;
        const reporteIncidenciaCollection: IReporteIncidencia[] = [sampleWithPartialData];
        expectedResult = service.addReporteIncidenciaToCollectionIfMissing(reporteIncidenciaCollection, reporteIncidencia);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(reporteIncidencia);
      });

      it('should add only unique ReporteIncidencia to an array', () => {
        const reporteIncidenciaArray: IReporteIncidencia[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const reporteIncidenciaCollection: IReporteIncidencia[] = [sampleWithRequiredData];
        expectedResult = service.addReporteIncidenciaToCollectionIfMissing(reporteIncidenciaCollection, ...reporteIncidenciaArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const reporteIncidencia: IReporteIncidencia = sampleWithRequiredData;
        const reporteIncidencia2: IReporteIncidencia = sampleWithPartialData;
        expectedResult = service.addReporteIncidenciaToCollectionIfMissing([], reporteIncidencia, reporteIncidencia2);
        expect(expectedResult).toEqual([reporteIncidencia, reporteIncidencia2]);
      });

      it('should accept null and undefined values', () => {
        const reporteIncidencia: IReporteIncidencia = sampleWithRequiredData;
        expectedResult = service.addReporteIncidenciaToCollectionIfMissing([], null, reporteIncidencia, undefined);
        expect(expectedResult).toEqual([reporteIncidencia]);
      });

      it('should return initial array if no ReporteIncidencia is added', () => {
        const reporteIncidenciaCollection: IReporteIncidencia[] = [sampleWithRequiredData];
        expectedResult = service.addReporteIncidenciaToCollectionIfMissing(reporteIncidenciaCollection, undefined, null);
        expect(expectedResult).toEqual(reporteIncidenciaCollection);
      });
    });

    describe('compareReporteIncidencia', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareReporteIncidencia(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 21140 };
        const entity2 = null;

        const compareResult1 = service.compareReporteIncidencia(entity1, entity2);
        const compareResult2 = service.compareReporteIncidencia(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 21140 };
        const entity2 = { id: 6242 };

        const compareResult1 = service.compareReporteIncidencia(entity1, entity2);
        const compareResult2 = service.compareReporteIncidencia(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return true if primaryKey matches', () => {
        const entity1 = { id: 21140 };
        const entity2 = { id: 21140 };

        const compareResult1 = service.compareReporteIncidencia(entity1, entity2);
        const compareResult2 = service.compareReporteIncidencia(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
