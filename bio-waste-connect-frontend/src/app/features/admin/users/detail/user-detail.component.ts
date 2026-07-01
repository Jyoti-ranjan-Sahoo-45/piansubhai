import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { AdminService } from '../../../../core/services/admin.service';
import { UserProfileResponse } from '../../../../core/models/api.models';

@Component({
  selector: 'app-admin-user-detail',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './user-detail.component.html'
})
export class AdminUserDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private adminService = inject(AdminService);

  userId = signal<number | null>(null);
  user = signal<UserProfileResponse | null>(null);
  isLoading = signal(true);
  isUpdating = signal(false);
  successMessage = signal<string | null>(null);
  errorMessage = signal<string | null>(null);

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.userId.set(+idParam);
      this.loadUser();
    } else {
      this.router.navigate(['/admin/users']);
    }
  }

  loadUser(): void {
    const id = this.userId();
    if (!id) return;

    this.isLoading.set(true);
    this.adminService.getUserById(id).subscribe({
      next: (res) => {
        this.isLoading.set(false);
        if (res.success) {
          this.user.set(res.data);
        } else {
          this.errorMessage.set(res.message);
        }
      },
      error: (err) => {
        this.isLoading.set(false);
        this.errorMessage.set(err.error?.message || 'Failed to load user details.');
      }
    });
  }

  toggleUserStatus(): void {
    const u = this.user();
    if (!u) return;

    this.isUpdating.set(true);
    this.adminService.toggleUserActive(u.id).subscribe({
      next: (res) => {
        this.isUpdating.set(false);
        if (res.success) {
          this.successMessage.set(`Status updated successfully.`);
          setTimeout(() => this.successMessage.set(null), 3000);
          this.loadUser();
        } else {
          this.errorMessage.set(res.message);
        }
      },
      error: (err) => {
        this.isUpdating.set(false);
        this.errorMessage.set(err.error?.message || 'Failed to update status.');
      }
    });
  }

  downloadPdf(): void {
    const id = this.userId();
    if (!id) return;

    this.adminService.downloadUserPdf(id).subscribe({
      next: (blob) => {
        const link = document.createElement('a');
        link.href = URL.createObjectURL(blob);
        link.download = `user_profile_${id}.pdf`;
        link.click();
      },
      error: () => {
        this.errorMessage.set('Failed to download PDF.');
        setTimeout(() => this.errorMessage.set(null), 3000);
      }
    });
  }
}
