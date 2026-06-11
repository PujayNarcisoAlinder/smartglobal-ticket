import { Injectable } from '@angular/core';
import { Router, ActivatedRouteSnapshot } from '@angular/router';
import { AuthService } from '../core/services/auth.service';

@Injectable({ providedIn: 'root' })
export class RoleGuard {
  constructor(private auth: AuthService, private router: Router) {}

  canActivate(route: ActivatedRouteSnapshot): boolean {
    const user = this.auth.getCurrentUser();
    const expectedRoles = route.data['roles'] as string[];

    if (!user) {
      this.router.navigate(['/login']);
      return false;
    }

    if (expectedRoles && expectedRoles.includes(user.rol)) {
      return true;
    }

    // Redirigir según el rol real
    if (user.rol === 'ADMIN') this.router.navigate(['/admin']);
    else if (user.rol === 'AGENTE') this.router.navigate(['/agent']);
    else this.router.navigate(['/user']);
    
    return false;
  }
}