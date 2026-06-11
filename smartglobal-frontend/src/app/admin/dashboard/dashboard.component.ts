import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import Chart from 'chart.js/auto';
import { AuthService } from '../../core/services/auth.service';
import { TicketService } from '../../core/services/ticket.service';
import { UserService } from '../../core/services/user.service';
import { AgentService } from '../../core/services/agent.service';
import { DashboardStats } from '../../core/models/ticket.model';
import { User } from '../../core/models/user.model';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class AdminDashboardComponent implements OnInit, OnDestroy {
  user: any;
  
  stats: DashboardStats = {
    totalUsers: 0,
    totalAgents: 0,
    totalTickets: 0,
    pendingTickets: 0,
    progressTickets: 0,
    resolvedTickets: 0
  };

  usuarios: User[] = [];
  agentes: any[] = [];
  filteredUsuarios: User[] = [];
  filteredAgentes: any[] = [];
  
  searchUserTerm = '';
  searchAgentTerm = '';
  filterUserEstado = '';
  filterAgentEspecialidad = '';
  filterAgentEstado = '';
  
  recentActivity: any[] = [];
  topAgents: any[] = [];
  
  ticketsChart: Chart | null = null;
  categoriesChart: Chart | null = null;
  
  modalOpen = false;
  modalTitle = '';
  modalAction = '';
  selectedItem: any = null;
  
  newUser = { nombre: '', email: '', password: '', rol: 'USER', activo: true };
  newAgent = { nombre: '', email: '', password: '', especialidad: 'GENERAL', activo: true };
  editUser = { id: 0, nombre: '', email: '', rol: 'USER', activo: true };
  editAgent = { id: 0, nombre: '', email: '', especialidad: 'GENERAL', activo: true };

  constructor(
    private auth: AuthService,
    private router: Router,
    private ticketService: TicketService,
    private userService: UserService,
    private agentService: AgentService
  ) {}

  ngOnInit() {
    this.user = this.auth.getCurrentUser();
    this.loadAllData();
  }

  ngOnDestroy() {
    if (this.ticketsChart) this.ticketsChart.destroy();
    if (this.categoriesChart) this.categoriesChart.destroy();
  }

  scrollTo(sectionId: string) {
    const element = document.getElementById(sectionId);
    if (element) {
      element.scrollIntoView({ behavior: 'smooth' });
    }
  }

  async loadAllData() {
    await this.loadStats();
    await this.loadCharts();
    await this.loadRecentActivity();
    await this.loadTopAgents();
    await this.loadUsuarios();
    await this.loadAgentes();
  }

  async loadStats() {
    try {
      const result = await this.ticketService.obtenerDashboardStats().toPromise();
      if (result) this.stats = result;
    } catch (error) {
      console.error('Error loading stats:', error);
      this.stats = {
        totalUsers: 1247,
        totalAgents: 24,
        totalTickets: 3458,
        pendingTickets: 142,
        progressTickets: 56,
        resolvedTickets: 3260
      };
    }
  }

  async loadCharts() {
    try {
      const tendencias = await this.ticketService.obtenerTendencias(7).toPromise();
      const ctx1 = document.getElementById('ticketsChart') as HTMLCanvasElement;
      if (ctx1) {
        this.ticketsChart = new Chart(ctx1, {
          type: 'line',
          data: {
            labels: tendencias?.labels || ['Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb', 'Dom'],
            datasets: [{
              label: 'Nuevos Tickets',
              data: tendencias?.nuevos || [18, 25, 22, 30, 28, 35, 40],
              borderColor: '#c9a96e',
              backgroundColor: 'rgba(201, 169, 110, 0.1)',
              borderWidth: 3,
              tension: 0.4,
              fill: true
            }, {
              label: 'Tickets Resueltos',
              data: tendencias?.resueltos || [12, 18, 20, 25, 30, 28, 35],
              borderColor: '#10b981',
              backgroundColor: 'rgba(16, 185, 129, 0.1)',
              borderWidth: 3,
              tension: 0.4,
              fill: true
            }]
          },
          options: { responsive: true, maintainAspectRatio: false }
        });
      }

      const categoriasData = await this.ticketService.obtenerTicketsPorCategoria().toPromise();
      const ctx2 = document.getElementById('categoriesChart') as HTMLCanvasElement;
      if (ctx2) {
        this.categoriesChart = new Chart(ctx2, {
          type: 'doughnut',
          data: {
            labels: categoriasData?.labels || ['Soporte', 'Facturación', 'Acceso', 'Software', 'Otros'],
            datasets: [{
              data: categoriasData?.data || [85, 62, 45, 38, 28],
              backgroundColor: ['#0f1a2c', '#c9a96e', '#10b981', '#3b82f6', '#8b5cf6'],
              borderWidth: 3
            }]
          },
          options: { responsive: true, maintainAspectRatio: false }
        });
      }
    } catch (error) {
      console.error('Error loading charts:', error);
    }
  }

  async loadRecentActivity() {
    try {
      const result = await this.ticketService.obtenerActividadReciente().toPromise();
      if (result) this.recentActivity = result;
    } catch (error) {
      this.recentActivity = [
        { type: 'new_ticket', title: 'Nuevo ticket', description: 'Usuario reportó problema de acceso', time: 'Hace 5 min', icon: 'fa-ticket-alt' },
        { type: 'resolved', title: 'Ticket resuelto', description: 'Ticket #4582 marcado como resuelto', time: 'Hace 15 min', icon: 'fa-check-circle' },
        { type: 'user', title: 'Nuevo usuario', description: 'Carlos López se registró', time: 'Hace 25 min', icon: 'fa-user-plus' }
      ];
    }
  }

  async loadTopAgents() {
    try {
      const result = await this.ticketService.obtenerTopAgentes().toPromise();
      if (result) this.topAgents = result;
    } catch (error) {
      this.topAgents = [
        { nombre: 'María González', tickets: 45, eficiencia: 98 },
        { nombre: 'Carlos Rodríguez', tickets: 38, eficiencia: 95 },
        { nombre: 'Ana López', tickets: 32, eficiencia: 92 }
      ];
    }
  }

  async loadUsuarios() {
    try {
      const result = await this.userService.obtenerUsuariosPorRol('USER').toPromise();
      if (result) {
        this.usuarios = result;
        this.filteredUsuarios = [...result];
      }
    } catch (error) {
      console.error('Error loading usuarios:', error);
    }
  }

  async loadAgentes() {
    try {
      const result = await this.agentService.obtenerAgentes().toPromise();
      if (result) {
        this.agentes = result;
        this.filteredAgentes = [...result];
      }
    } catch (error) {
      console.error('Error loading agentes:', error);
    }
  }

  filterUsuarios() {
    this.filteredUsuarios = this.usuarios.filter(u => {
      const matchSearch = !this.searchUserTerm || 
        u.nombre.toLowerCase().includes(this.searchUserTerm.toLowerCase()) ||
        u.email.toLowerCase().includes(this.searchUserTerm.toLowerCase());
      const matchEstado = !this.filterUserEstado || 
        (this.filterUserEstado === 'ACTIVO' ? u.activo : !u.activo);
      return matchSearch && matchEstado;
    });
  }

  filterAgentes() {
    this.filteredAgentes = this.agentes.filter(a => {
      const matchSearch = !this.searchAgentTerm || 
        a.nombre.toLowerCase().includes(this.searchAgentTerm.toLowerCase()) ||
        a.email.toLowerCase().includes(this.searchAgentTerm.toLowerCase());
      const matchEspecialidad = !this.filterAgentEspecialidad || 
        a.especialidad === this.filterAgentEspecialidad;
      const matchEstado = !this.filterAgentEstado || 
        (this.filterAgentEstado === 'ACTIVO' ? a.activo : !a.activo);
      return matchSearch && matchEspecialidad && matchEstado;
    });
  }

  openModal(type: string, item?: any) {
    this.modalOpen = true;
    this.modalAction = type;
    
    if (type === 'createUser') {
      this.modalTitle = 'Crear Nuevo Usuario';
      this.newUser = { nombre: '', email: '', password: '', rol: 'USER', activo: true };
    } else if (type === 'editUser' && item) {
      this.modalTitle = 'Editar Usuario';
      this.selectedItem = item;
      this.editUser = { ...item };
    } else if (type === 'createAgent') {
      this.modalTitle = 'Crear Nuevo Agente';
      this.newAgent = { nombre: '', email: '', password: '', especialidad: 'GENERAL', activo: true };
    } else if (type === 'editAgent' && item) {
      this.modalTitle = 'Editar Agente';
      this.selectedItem = item;
      this.editAgent = { ...item };
    }
  }

  closeModal() {
    this.modalOpen = false;
    this.selectedItem = null;
  }

  async createUser() {
    if (!this.newUser.nombre || !this.newUser.email || !this.newUser.password) {
      alert('Complete todos los campos');
      return;
    }
    try {
      await this.userService.crearUsuario(this.newUser as any).toPromise();
      await this.loadUsuarios();
      this.closeModal();
      alert('Usuario creado exitosamente');
    } catch (error) {
      console.error('Error creating user:', error);
      alert('Error al crear usuario');
    }
  }

  async updateUser() {
    if (!this.editUser.nombre || !this.editUser.email) {
      alert('Complete los campos obligatorios');
      return;
    }
    try {
      await this.userService.actualizarUsuario(this.editUser.id, this.editUser as any).toPromise();
      await this.loadUsuarios();
      this.closeModal();
      alert('Usuario actualizado');
    } catch (error) {
      console.error('Error updating user:', error);
      alert('Error al actualizar usuario');
    }
  }

  async createAgent() {
    if (!this.newAgent.nombre || !this.newAgent.email || !this.newAgent.password) {
      alert('Complete todos los campos');
      return;
    }
    try {
      await this.agentService.crearAgente(this.newAgent as any).toPromise();
      await this.loadAgentes();
      this.closeModal();
      alert('Agente creado exitosamente');
    } catch (error) {
      console.error('Error creating agent:', error);
      alert('Error al crear agente');
    }
  }

  async updateAgent() {
    if (!this.editAgent.nombre || !this.editAgent.email) {
      alert('Complete los campos obligatorios');
      return;
    }
    try {
      await this.agentService.actualizarAgente(this.editAgent.id, this.editAgent as any).toPromise();
      await this.loadAgentes();
      this.closeModal();
      alert('Agente actualizado');
    } catch (error) {
      console.error('Error updating agent:', error);
      alert('Error al actualizar agente');
    }
  }

  async toggleUserStatus(user: User) {
    const newStatus = !user.activo;
    if (confirm(`¿${newStatus ? 'Activar' : 'Desactivar'} usuario ${user.nombre}?`)) {
      try {
        await this.userService.actualizarUsuario(user.id, { ...user, activo: newStatus } as any).toPromise();
        await this.loadUsuarios();
        alert(`Usuario ${newStatus ? 'activado' : 'desactivado'}`);
      } catch (error) {
        console.error('Error toggling user status:', error);
        alert('Error al cambiar estado');
      }
    }
  }

  async toggleAgentStatus(agent: any) {
    const newStatus = !agent.activo;
    if (confirm(`¿${newStatus ? 'Activar' : 'Desactivar'} agente ${agent.nombre}?`)) {
      try {
        await this.agentService.actualizarAgente(agent.id, { ...agent, activo: newStatus } as any).toPromise();
        await this.loadAgentes();
        alert(`Agente ${newStatus ? 'activado' : 'desactivado'}`);
      } catch (error) {
        console.error('Error toggling agent status:', error);
        alert('Error al cambiar estado');
      }
    }
  }

  logout() {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}