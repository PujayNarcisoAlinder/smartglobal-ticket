import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { User } from '../models/user.model';

@Injectable({ providedIn: 'root' })
export class AgentService {
  private apiUrl = `${environment.apiUrl}/usuarios`;

  constructor(private http: HttpClient) {}

  obtenerAgentes(): Observable<User[]> {
    return this.http.get<User[]>(`${this.apiUrl}/rol/AGENTE`);
  }

  obtenerAgentePorId(id: number): Observable<User> {
    return this.http.get<User>(`${this.apiUrl}/${id}`);
  }

  crearAgente(agente: Partial<User>): Observable<User> {
    agente.rol = 'AGENTE';
    return this.http.post<User>(this.apiUrl, agente);
  }

  actualizarAgente(id: number, agente: Partial<User>): Observable<User> {
    return this.http.put<User>(`${this.apiUrl}/${id}`, agente);
  }

  eliminarAgente(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}