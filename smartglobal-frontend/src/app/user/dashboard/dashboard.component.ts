import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-user-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class UserDashboardComponent implements OnInit {
  user: any;
  stats = {
    total: 0,
    pending: 0,
    resolved: 0
  };

  constructor(private auth: AuthService, private router: Router) {}

  ngOnInit() {
    this.user = this.auth.getCurrentUser();
    this.loadStats();
  }

  loadStats() {
    this.stats = {
      total: 12,
      pending: 3,
      resolved: 9
    };
  }

  logout() {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}