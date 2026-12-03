import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Service, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { serverApiUrl } from 'app/config';
import { createRequestOption } from 'app/core/request';
import { IComprobante, NewComprobante } from '../comprobante.model';

export type PartialUpdateComprobante = Partial<IComprobante> & Pick<IComprobante, 'id'>;

type RestOf<T extends IComprobante | NewComprobante> = Omit<T, 'fechaEmision' | 'fechaCreacion' | 'fechaModificacion'> & {
  fechaEmision?: string | null;
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;
};

export type RestComprobante = RestOf<IComprobante>;

export type NewRestComprobante = RestOf<NewComprobante>;

export type PartialUpdateRestComprobante = RestOf<PartialUpdateComprobante>;

@Service()
export class ComprobantesService {
  readonly comprobantesParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly comprobantesResource = httpResource<RestComprobante[]>(() => {
    const params = this.comprobantesParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of comprobante that have been fetched. It is updated when the comprobantesResource emits a new value.
   * In case of error while fetching the comprobantes, the signal is set to an empty array.
   */
  readonly comprobantes = computed(() =>
    (this.comprobantesResource.hasValue() ? this.comprobantesResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly resourceUrl = `${serverApiUrl}api/comprobantes`;

  protected convertValueFromServer(restComprobante: RestComprobante): IComprobante {
    return {
      ...restComprobante,
      fechaEmision: restComprobante.fechaEmision ? dayjs(restComprobante.fechaEmision) : undefined,
      fechaCreacion: restComprobante.fechaCreacion ? dayjs(restComprobante.fechaCreacion) : undefined,
      fechaModificacion: restComprobante.fechaModificacion ? dayjs(restComprobante.fechaModificacion) : undefined,
    };
  }
}

@Service()
export class ComprobanteService extends ComprobantesService {
  protected readonly http = inject(HttpClient);

  create(comprobante: NewComprobante): Observable<IComprobante> {
    const copy = this.convertValueFromClient(comprobante);
    return this.http.post<RestComprobante>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(comprobante: IComprobante): Observable<IComprobante> {
    const copy = this.convertValueFromClient(comprobante);
    return this.http
      .put<RestComprobante>(`${this.resourceUrl}/${encodeURIComponent(this.getComprobanteIdentifier(comprobante))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(comprobante: PartialUpdateComprobante): Observable<IComprobante> {
    const copy = this.convertValueFromClient(comprobante);
    return this.http
      .patch<RestComprobante>(`${this.resourceUrl}/${encodeURIComponent(this.getComprobanteIdentifier(comprobante))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IComprobante> {
    return this.http
      .get<RestComprobante>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IComprobante[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestComprobante[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getComprobanteIdentifier(comprobante: Pick<IComprobante, 'id'>): number {
    return comprobante.id;
  }

  compareComprobante(o1: Pick<IComprobante, 'id'> | null, o2: Pick<IComprobante, 'id'> | null): boolean {
    return o1 && o2 ? this.getComprobanteIdentifier(o1) === this.getComprobanteIdentifier(o2) : o1 === o2;
  }

  addComprobanteToCollectionIfMissing<Type extends Pick<IComprobante, 'id'>>(
    comprobanteCollection: Type[],
    ...comprobantesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const comprobantes: Type[] = comprobantesToCheck.filter(comprobanteItem => comprobanteItem !== null && comprobanteItem !== undefined);
    if (comprobantes.length > 0) {
      const comprobanteCollectionIdentifiers = comprobanteCollection.map(comprobanteItem => this.getComprobanteIdentifier(comprobanteItem));
      const comprobantesToAdd = comprobantes.filter(comprobanteItem => {
        const comprobanteIdentifier = this.getComprobanteIdentifier(comprobanteItem);
        if (comprobanteCollectionIdentifiers.includes(comprobanteIdentifier)) {
          return false;
        }
        comprobanteCollectionIdentifiers.push(comprobanteIdentifier);
        return true;
      });
      return [...comprobantesToAdd, ...comprobanteCollection];
    }
    return comprobanteCollection;
  }

  protected convertValueFromClient<T extends IComprobante | NewComprobante | PartialUpdateComprobante>(comprobante: T): RestOf<T> {
    return {
      ...comprobante,
      fechaEmision: comprobante.fechaEmision?.toJSON() ?? null,
      fechaCreacion: comprobante.fechaCreacion?.toJSON() ?? null,
      fechaModificacion: comprobante.fechaModificacion?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestComprobante): IComprobante {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestComprobante[]): IComprobante[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
