import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Ticket, CategoriaTicket, DashboardStats } from '../models/ticket.model';

@Injectable({ providedIn: 'root' })
export class TicketService {
  private apiUrl = `${environment.apiUrl}/tickets`;
  private adminUrl = `${environment.apiUrl}/admin`;

  constructor(private http: HttpClient) {}

  // Tickets
  obtenerTickets(): Observable<Ticket[]> {
    return this.http.get<Ticket[]>(this.apiUrl);
  }

  obtenerTicketPorId(id: number): Observable<Ticket> {
    return this.http.get<Ticket>(`${this.apiUrl}/${id}`);
  }

  actualizarTicket(id: number, ticket: Partial<Ticket>): Observable<Ticket> {
    return this.http.put<Ticket>(`${this.apiUrl}/${id}`, ticket);
  }

  asignarAgente(ticketId: number, agenteId: number): Observable<Ticket> {
    return this.http.put<Ticket>(`${this.apiUrl}/${ticketId}/asignar`, { agenteId });
  }

  cambiarEstado(ticketId: number, estado: string): Observable<Ticket> {
    return this.http.put<Ticket>(`${this.apiUrl}/${ticketId}/estado`, { estado });
  }

  // Dashboard
  obtenerDashboardStats(): Observable<DashboardStats> {
    return this.http.get<DashboardStats>(`${this.adminUrl}/dashboard/stats`);
  }

  obtenerTendencias(dias: number = 7): Observable<any> {
    return this.http.get(`${this.adminUrl}/dashboard/tendencias?dias=${dias}`);
  }

  obtenerTicketsPorCategoria(): Observable<any> {
    return this.http.get(`${this.adminUrl}/dashboard/tickets-por-categoria`);
  }

  obtenerActividadReciente(): Observable<any[]> {
    return this.http.get<any[]>(`${this.adminUrl}/dashboard/actividad-reciente`);
  }

  obtenerTopAgentes(): Observable<any[]> {
    return this.http.get<any[]>(`${this.adminUrl}/dashboard/top-agentes`);
  }

  // Categorías
  obtenerCategorias(): Observable<CategoriaTicket[]> {
    return this.http.get<CategoriaTicket[]>(`${environment.apiUrl}/categorias`);
  }

  crearCategoria(categoria: Partial<CategoriaTicket>): Observable<CategoriaTicket> {
    return this.http.post<CategoriaTicket>(`${environment.apiUrl}/categorias`, categoria);
  }

  actualizarCategoria(id: number, categoria: Partial<CategoriaTicket>): Observable<CategoriaTicket> {
    return this.http.put<CategoriaTicket>(`${environment.apiUrl}/categorias/${id}`, categoria);
  }

  eliminarCategoria(id: number): Observable<void> {
    return this.http.delete<void>(`${environment.apiUrl}/categorias/${id}`);
  }
}