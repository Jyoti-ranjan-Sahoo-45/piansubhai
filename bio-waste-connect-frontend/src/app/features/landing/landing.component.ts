import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { LogoComponent } from '../../shared/components/logo.component';

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [CommonModule, RouterModule, LogoComponent],
  templateUrl: './landing.component.html',
  styleUrls: ['./landing.component.css']
})
export class LandingComponent {
  authService = inject(AuthService);
  private router = inject(Router);

  /** Controls mobile navigation panel */
  isMobileNavOpen = signal(false);

  navigateToDashboard(): void {
    const role = this.authService.userRole();
    if (role === 'USER') {
      this.router.navigate(['/user/dashboard']);
    } else if (role === 'VENDOR') {
      this.router.navigate(['/vendor/dashboard']);
    } else if (role === 'ADMIN') {
      this.router.navigate(['/admin/dashboard']);
    }
  }
}
