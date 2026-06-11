import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-agent-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class AgentDashboardComponent implements OnInit {
  user: any;
  stats = {
    assigned: 0,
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
      assigned: 8,
      pending: 3,
      resolved: 45
    };
  }

  logout() {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}