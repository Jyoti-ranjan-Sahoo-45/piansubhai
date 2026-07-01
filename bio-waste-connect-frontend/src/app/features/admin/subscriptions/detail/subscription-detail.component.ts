import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { AdminService } from '../../../../core/services/admin.service';

@Component({
  selector: 'app-admin-subscription-detail',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './subscription-detail.component.html'
})
export class AdminSubscriptionDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private adminService = inject(AdminService);

  subscriptionId = signal<number | null>(null);
  sub = signal<any | null>(null);
  isLoading = signal(true);
  isSubmitting = signal(false);
  successMessage = signal<string | null>(null);
  errorMessage = signal<string | null>(null);

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.subscriptionId.set(+idParam);
      this.loadSubscription();
    } else {
      this.router.navigate(['/admin/subscriptions']);
    }
  }

  loadSubscription(): void {
    const id = this.subscriptionId();
    if (!id) return;

    this.isLoading.set(true);
    this.adminService.getSubscriptionById(id).subscribe({
      next: (res) => {
        this.isLoading.set(false);
        if (res.success) {
          this.sub.set(res.data);
        } else {
          this.errorMessage.set(res.message);
        }
      },
      error: (err) => {
        this.isLoading.set(false);
        this.errorMessage.set(err.error?.message || 'Failed to load subscription details.');
      }
    });
  }

  activateSubscription(): void {
    const id = this.subscriptionId();
    if (!id) return;

    this.isSubmitting.set(true);
    this.errorMessage.set(null);
    this.successMessage.set(null);

    this.adminService.activateSubscription(id).subscribe({
      next: (res) => {
        this.isSubmitting.set(false);
        if (res.success) {
          this.successMessage.set('Subscription successfully approved and activated.');
          setTimeout(() => this.successMessage.set(null), 3000);
          this.loadSubscription();
        } else {
          this.errorMessage.set(res.message);
        }
      },
      error: (err) => {
        this.isSubmitting.set(false);
        this.errorMessage.set(err.error?.message || 'Activation failed.');
      }
    });
  }

  downloadPdf(): void {
    const id = this.subscriptionId();
    if (!id) return;

    this.adminService.downloadSubscriptionPdf(id).subscribe({
      next: (blob) => {
        const link = document.createElement('a');
        link.href = URL.createObjectURL(blob);
        link.download = `subscription_invoice_${id}.pdf`;
        link.click();
      },
      error: () => {
        this.errorMessage.set('Failed to download PDF.');
        setTimeout(() => this.errorMessage.set(null), 3000);
      }
    });
  }
}
