import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { LogoComponent } from '../../../shared/components/logo.component';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, LogoComponent],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  private authService = inject(AuthService);
  private router = inject(Router);

  email = '';
  password = '';
  role = 'USER';
  errorMessage = signal<string | null>(null);
  isLoading = signal(false);

  setRole(r: string): void {
    this.role = r;
  }

  fillDemo(r: string): void {
    this.role = r;
    if (r === 'USER') {
      this.email = 'user@biowaste.io';
      this.password = 'user123';
    } else if (r === 'VENDOR') {
      this.email = 'vendor@biowaste.io';
      this.password = 'vendor123';
    } else if (r === 'ADMIN') {
      this.email = 'admin@biowaste.io';
      this.password = 'admin123';
    }
  }

  onSubmit(): void {
    if (!this.email || !this.password) {
      this.errorMessage.set('Please fill in all fields.');
      return;
    }

    this.isLoading.set(true);
    this.errorMessage.set(null);

    this.authService.login({ email: this.email, password: this.password, role: this.role }).subscribe({
      next: (res) => {
        this.isLoading.set(false);
        if (res.success && res.data) {
          const role = res.data.role;
          if (role === 'USER') {
            this.router.navigate(['/user/dashboard']);
          } else if (role === 'VENDOR') {
            this.router.navigate(['/vendor/dashboard']);
          } else if (role === 'ADMIN') {
            this.router.navigate(['/admin/dashboard']);
          }
        } else {
          this.errorMessage.set(res.message || 'Login failed.');
        }
      },
      error: (err) => {
        this.isLoading.set(false);
        this.errorMessage.set(err.error?.message || 'Invalid email or password.');
      }
    });
  }
}
