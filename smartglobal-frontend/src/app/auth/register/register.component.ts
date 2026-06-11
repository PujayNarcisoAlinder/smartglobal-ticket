import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent {
  nombre = '';
  email = '';
  password = '';
  confirmPassword = '';
  rol: 'USER' | 'AGENTE' = 'USER';
  telefono = '';
  empresa = '';
  loading = false;
  error = '';
  success = '';

  constructor(private auth: AuthService, private router: Router) {}

  onSubmit() {
    if (!this.nombre || !this.email || !this.password || !this.confirmPassword) {
      this.error = 'Complete todos los campos obligatorios';
      return;
    }

    if (this.password !== this.confirmPassword) {
      this.error = 'Las contraseñas no coinciden';
      return;
    }

    if (this.password.length < 6) {
      this.error = 'La contraseña debe tener al menos 6 caracteres';
      return;
    }

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(this.email)) {
      this.error = 'Ingrese un email válido';
      return;
    }

    this.loading = true;
    this.error = '';

    this.auth.register({
      nombre: this.nombre,
      email: this.email,
      password: this.password,
      rol: this.rol,
      telefono: this.telefono || undefined,
      empresa: this.empresa || undefined
    }).subscribe({
      next: (res) => {
        this.loading = false;
        if (res.success) {
          this.success = '¡Cuenta creada exitosamente! Redirigiendo...';
          setTimeout(() => this.router.navigate(['/login']), 2000);
        } else {
          this.error = res.message || 'Error al crear la cuenta';
        }
      },
      error: () => {
        this.loading = false;
        this.error = 'Error de conexión con el servidor';
      }
    });
  }
}