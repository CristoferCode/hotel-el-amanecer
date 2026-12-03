import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Service, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { serverApiUrl } from 'app/config';
import { createRequestOption } from 'app/core/request';
import { ICorreoValidacion, NewCorreoValidacion } from '../correo-validacion.model';

export type PartialUpdateCorreoValidacion = Partial<ICorreoValidacion> & Pick<ICorreoValidacion, 'id'>;

type RestOf<T extends ICorreoValidacion | NewCorreoValidacion> = Omit<T, 'fechaExpiracion' | 'fechaCreacion' | 'fechaModificacion'> & {
  fechaExpiracion?: string | null;
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;
};

export type RestCorreoValidacion = RestOf<ICorreoValidacion>;

export type NewRestCorreoValidacion = RestOf<NewCorreoValidacion>;

export type PartialUpdateRestCorreoValidacion = RestOf<PartialUpdateCorreoValidacion>;

@Service()
export class CorreoValidacionsService {
  readonly correoValidacionsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly correoValidacionsResource = httpResource<RestCorreoValidacion[]>(() => {
    const params = this.correoValidacionsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of correoValidacion that have been fetched. It is updated when the correoValidacionsResource emits a new value.
   * In case of error while fetching the correoValidacions, the signal is set to an empty array.
   */
  readonly correoValidacions = computed(() =>
    (this.correoValidacionsResource.hasValue() ? this.correoValidacionsResource.value() : []).map(item =>
      this.convertValueFromServer(item),
    ),
  );
  protected readonly resourceUrl = `${serverApiUrl}api/correo-validacions`;

  protected convertValueFromServer(restCorreoValidacion: RestCorreoValidacion): ICorreoValidacion {
    return {
      ...restCorreoValidacion,
      fechaExpiracion: restCorreoValidacion.fechaExpiracion ? dayjs(restCorreoValidacion.fechaExpiracion) : undefined,
      fechaCreacion: restCorreoValidacion.fechaCreacion ? dayjs(restCorreoValidacion.fechaCreacion) : undefined,
      fechaModificacion: restCorreoValidacion.fechaModificacion ? dayjs(restCorreoValidacion.fechaModificacion) : undefined,
    };
  }
}

@Service()
export class CorreoValidacionService extends CorreoValidacionsService {
  protected readonly http = inject(HttpClient);

  create(correoValidacion: NewCorreoValidacion): Observable<ICorreoValidacion> {
    const copy = this.convertValueFromClient(correoValidacion);
    return this.http.post<RestCorreoValidacion>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(correoValidacion: ICorreoValidacion): Observable<ICorreoValidacion> {
    const copy = this.convertValueFromClient(correoValidacion);
    return this.http
      .put<RestCorreoValidacion>(`${this.resourceUrl}/${encodeURIComponent(this.getCorreoValidacionIdentifier(correoValidacion))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(correoValidacion: PartialUpdateCorreoValidacion): Observable<ICorreoValidacion> {
    const copy = this.convertValueFromClient(correoValidacion);
    return this.http
      .patch<RestCorreoValidacion>(`${this.resourceUrl}/${encodeURIComponent(this.getCorreoValidacionIdentifier(correoValidacion))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<ICorreoValidacion> {
    return this.http
      .get<RestCorreoValidacion>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<ICorreoValidacion[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestCorreoValidacion[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getCorreoValidacionIdentifier(correoValidacion: Pick<ICorreoValidacion, 'id'>): number {
    return correoValidacion.id;
  }

  compareCorreoValidacion(o1: Pick<ICorreoValidacion, 'id'> | null, o2: Pick<ICorreoValidacion, 'id'> | null): boolean {
    return o1 && o2 ? this.getCorreoValidacionIdentifier(o1) === this.getCorreoValidacionIdentifier(o2) : o1 === o2;
  }

  addCorreoValidacionToCollectionIfMissing<Type extends Pick<ICorreoValidacion, 'id'>>(
    correoValidacionCollection: Type[],
    ...correoValidacionsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const correoValidacions: Type[] = correoValidacionsToCheck.filter(
      correoValidacionItem => correoValidacionItem !== null && correoValidacionItem !== undefined,
    );
    if (correoValidacions.length > 0) {
      const correoValidacionCollectionIdentifiers = correoValidacionCollection.map(correoValidacionItem =>
        this.getCorreoValidacionIdentifier(correoValidacionItem),
      );
      const correoValidacionsToAdd = correoValidacions.filter(correoValidacionItem => {
        const correoValidacionIdentifier = this.getCorreoValidacionIdentifier(correoValidacionItem);
        if (correoValidacionCollectionIdentifiers.includes(correoValidacionIdentifier)) {
          return false;
        }
        correoValidacionCollectionIdentifiers.push(correoValidacionIdentifier);
        return true;
      });
      return [...correoValidacionsToAdd, ...correoValidacionCollection];
    }
    return correoValidacionCollection;
  }

  protected convertValueFromClient<T extends ICorreoValidacion | NewCorreoValidacion | PartialUpdateCorreoValidacion>(
    correoValidacion: T,
  ): RestOf<T> {
    return {
      ...correoValidacion,
      fechaExpiracion: correoValidacion.fechaExpiracion?.toJSON() ?? null,
      fechaCreacion: correoValidacion.fechaCreacion?.toJSON() ?? null,
      fechaModificacion: correoValidacion.fechaModificacion?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestCorreoValidacion): ICorreoValidacion {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestCorreoValidacion[]): ICorreoValidacion[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
