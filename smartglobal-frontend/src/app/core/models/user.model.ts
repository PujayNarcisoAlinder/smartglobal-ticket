export interface User {
  id: number;
  nombre: string;
  email: string;
  rol: 'USER' | 'AGENTE' | 'ADMIN';
  activo: boolean;
}

export interface LoginResponse {
  success: boolean;
  message?: string;
  user: User;
}

export interface RegisterData {
  nombre: string;
  email: string;
  password: string;
  rol: 'USER' | 'AGENTE';
  telefono?: string;
  empresa?: string;
}