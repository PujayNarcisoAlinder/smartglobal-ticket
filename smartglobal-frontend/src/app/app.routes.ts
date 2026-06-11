import { Routes } from '@angular/router';
import { LoginComponent } from './auth/login/login.component';
import { RegisterComponent } from './auth/register/register.component';
import { AdminDashboardComponent } from './admin/dashboard/dashboard.component';
import { AgentDashboardComponent } from './agent/dashboard/dashboard.component';
import { UserDashboardComponent } from './user/dashboard/dashboard.component';
import { AuthGuard } from './guards/auth.guard';
import { RoleGuard } from './guards/role.guard';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'admin', component: AdminDashboardComponent, canActivate: [AuthGuard, RoleGuard], data: { roles: ['ADMIN'] } },
  { path: 'agent', component: AgentDashboardComponent, canActivate: [AuthGuard, RoleGuard], data: { roles: ['AGENTE'] } },
  { path: 'user', component: UserDashboardComponent, canActivate: [AuthGuard, RoleGuard], data: { roles: ['USER'] } },
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: '**', redirectTo: '/login' }
];