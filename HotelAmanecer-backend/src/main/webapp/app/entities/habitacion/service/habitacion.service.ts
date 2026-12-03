import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Service, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { serverApiUrl } from 'app/config';
import { createRequestOption } from 'app/core/request';
import { IHabitacion, NewHabitacion } from '../habitacion.model';

export type PartialUpdateHabitacion = Partial<IHabitacion> & Pick<IHabitacion, 'id'>;

type RestOf<T extends IHabitacion | NewHabitacion> = Omit<T, 'fechaFinLimpieza' | 'fechaCreacion' | 'fechaModificacion'> & {
  fechaFinLimpieza?: string | null;
  fechaCreacion?: string | null;
  fechaModificacion?: string | null;
};

export type RestHabitacion = RestOf<IHabitacion>;

export type NewRestHabitacion = RestOf<NewHabitacion>;

export type PartialUpdateRestHabitacion = RestOf<PartialUpdateHabitacion>;

@Service()
export class HabitacionsService {
  readonly habitacionsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly habitacionsResource = httpResource<RestHabitacion[]>(() => {
    const params = this.habitacionsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of habitacion that have been fetched. It is updated when the habitacionsResource emits a new value.
   * In case of error while fetching the habitacions, the signal is set to an empty array.
   */
  readonly habitacions = computed(() =>
    (this.habitacionsResource.hasValue() ? this.habitacionsResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly resourceUrl = `${serverApiUrl}api/habitacions`;

  protected convertValueFromServer(restHabitacion: RestHabitacion): IHabitacion {
    return {
      ...restHabitacion,
      fechaFinLimpieza: restHabitacion.fechaFinLimpieza ? dayjs(restHabitacion.fechaFinLimpieza) : undefined,
      fechaCreacion: restHabitacion.fechaCreacion ? dayjs(restHabitacion.fechaCreacion) : undefined,
      fechaModificacion: restHabitacion.fechaModificacion ? dayjs(restHabitacion.fechaModificacion) : undefined,
    };
  }
}

@Service()
export class HabitacionService extends HabitacionsService {
  protected readonly http = inject(HttpClient);

  create(habitacion: NewHabitacion): Observable<IHabitacion> {
    const copy = this.convertValueFromClient(habitacion);
    return this.http.post<RestHabitacion>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(habitacion: IHabitacion): Observable<IHabitacion> {
    const copy = this.convertValueFromClient(habitacion);
    return this.http
      .put<RestHabitacion>(`${this.resourceUrl}/${encodeURIComponent(this.getHabitacionIdentifier(habitacion))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(habitacion: PartialUpdateHabitacion): Observable<IHabitacion> {
    const copy = this.convertValueFromClient(habitacion);
    return this.http
      .patch<RestHabitacion>(`${this.resourceUrl}/${encodeURIComponent(this.getHabitacionIdentifier(habitacion))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IHabitacion> {
    return this.http
      .get<RestHabitacion>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IHabitacion[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestHabitacion[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getHabitacionIdentifier(habitacion: Pick<IHabitacion, 'id'>): number {
    return habitacion.id;
  }

  compareHabitacion(o1: Pick<IHabitacion, 'id'> | null, o2: Pick<IHabitacion, 'id'> | null): boolean {
    return o1 && o2 ? this.getHabitacionIdentifier(o1) === this.getHabitacionIdentifier(o2) : o1 === o2;
  }

  addHabitacionToCollectionIfMissing<Type extends Pick<IHabitacion, 'id'>>(
    habitacionCollection: Type[],
    ...habitacionsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const habitacions: Type[] = habitacionsToCheck.filter(habitacionItem => habitacionItem !== null && habitacionItem !== undefined);
    if (habitacions.length > 0) {
      const habitacionCollectionIdentifiers = habitacionCollection.map(habitacionItem => this.getHabitacionIdentifier(habitacionItem));
      const habitacionsToAdd = habitacions.filter(habitacionItem => {
        const habitacionIdentifier = this.getHabitacionIdentifier(habitacionItem);
        if (habitacionCollectionIdentifiers.includes(habitacionIdentifier)) {
          return false;
        }
        habitacionCollectionIdentifiers.push(habitacionIdentifier);
        return true;
      });
      return [...habitacionsToAdd, ...habitacionCollection];
    }
    return habitacionCollection;
  }

  protected convertValueFromClient<T extends IHabitacion | NewHabitacion | PartialUpdateHabitacion>(habitacion: T): RestOf<T> {
    return {
      ...habitacion,
      fechaFinLimpieza: habitacion.fechaFinLimpieza?.toJSON() ?? null,
      fechaCreacion: habitacion.fechaCreacion?.toJSON() ?? null,
      fechaModificacion: habitacion.fechaModificacion?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestHabitacion): IHabitacion {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestHabitacion[]): IHabitacion[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
