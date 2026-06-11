import { User } from './user.model';

export interface CategoriaTicket {
  id: number;
  nombre: string;
  descripcion: string;
  icono: string;
  color: string;
  activa: boolean;
  fechaCreacion?: Date;
  ticketsAsignados?: number;
}

export interface Ticket {
  id: number;
  titulo?: string;
  descripcion: string;
  prioridad: 'BAJA' | 'MEDIA' | 'ALTA' | 'URGENTE';
  estado: 'ABIERTO' | 'EN_PROCESO' | 'RESUELTO';
  fechaCreacion: Date;
  fechaActualizacion: Date;
  fechaCierre?: Date;
  usuario: User;
  agenteAsignado?: User;
  categoriaTicket?: CategoriaTicket;
}

export interface DashboardStats {
  totalUsers: number;
  totalAgents: number;
  totalTickets: number;
  pendingTickets: number;
  progressTickets: number;
  resolvedTickets: number;
}

export interface ChartData {
  labels: string[];
  datasets: {
    label: string;
    data: number[];
    borderColor?: string;
    backgroundColor?: string | string[];
  }[];
}