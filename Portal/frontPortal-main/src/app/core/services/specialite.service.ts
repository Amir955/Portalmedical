import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { catchError, shareReplay } from 'rxjs/operators';
import { Specialite } from 'src/models/specialite';

/** The reference list of doctors' specialties, loaded once from the server. */
@Injectable({
  providedIn: 'root'
})
export class SpecialiteService {
  private readonly url = 'http://localhost:8085/specialites';
  private list$: Observable<Specialite[]> | null = null;

  constructor(private http: HttpClient) {}

  getAll(): Observable<Specialite[]> {
    if (!this.list$) {
      this.list$ = this.http.get<Specialite[]>(this.url).pipe(
        catchError(() => {
          // Let a later call try again.
          this.list$ = null;
          return of([] as Specialite[]);
        }),
        shareReplay(1)
      );
    }
    return this.list$;
  }
}
