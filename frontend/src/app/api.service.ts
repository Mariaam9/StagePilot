import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { firstValueFrom, forkJoin } from 'rxjs';
import { Avancement, Csrf, Etape, Livrable, Observation, Reunion, Role, Session, Stage, StageData } from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private csrf: Csrf | null = null;

  session(): Promise<Session> {
    return firstValueFrom(this.http.get<Session>('/api/session'));
  }
  async loadCsrf(): Promise<Csrf> {
    this.csrf = await firstValueFrom(this.http.get<Csrf>('/api/csrf'));
    return this.csrf;
  }
  stages(role: Role): Promise<Stage[]> {
    return firstValueFrom(this.http.get<Stage[]>('/api/' + role + '/stages'));
  }
  detail(role: Role, id: number): Promise<StageData> {
    const base = '/api/' + role + '/stages/' + id;
    return firstValueFrom(forkJoin({
      stage: this.http.get<Stage>(base),
      etapes: this.http.get<Etape[]>(base + '/etapes'),
      avancements: this.http.get<Avancement[]>(base + '/avancements'),
      livrables: this.http.get<Livrable[]>(base + '/livrables'),
      reunions: this.http.get<Reunion[]>(base + '/reunions'),
      observations: this.http.get<Observation[]>(base + '/observations')
    }));
  }
  async write(role: Role, id: number, suffix: string, method: 'POST' | 'PUT' | 'DELETE', body?: Record<string,string>): Promise<void> {
    if (!this.csrf) throw new Error('Jeton de sécurité indisponible.');
    const headers = new HttpHeaders().set(this.csrf.header, this.csrf.token);
    await firstValueFrom(this.http.request(method, '/api/' + role + '/stages/' + id + suffix, { headers, body }));
  }
  message(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      if (error.status === 401) { window.location.assign('/login'); return 'Session expirée.'; }
      return error.error?.erreur || (error.status === 403 ? 'Action non autorisée.' :
        error.status === 0 ? 'Serveur indisponible. Vérifiez la connexion.' : 'L’action n’a pas pu être effectuée.');
    }
    return error instanceof Error ? error.message : 'Une erreur est survenue.';
  }
}
