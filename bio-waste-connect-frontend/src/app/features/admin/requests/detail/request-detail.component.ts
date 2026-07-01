import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { AdminService } from '../../../../core/services/admin.service';

@Component({
  selector: 'app-admin-request-detail',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './request-detail.component.html'
})
export class AdminRequestDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private adminService = inject(AdminService);

  requestId = signal<number | null>(null);
  request = signal<any | null>(null);
  isLoading = signal(true);
  errorMessage = signal<string | null>(null);

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.requestId.set(+idParam);
      this.loadRequest();
    } else {
      this.router.navigate(['/admin/requests']);
    }
  }

  loadRequest(): void {
    const id = this.requestId();
    if (!id) return;

    this.isLoading.set(true);
    this.adminService.getRequestById(id).subscribe({
      next: (res) => {
        this.isLoading.set(false);
        if (res.success) {
          this.request.set(res.data);
        } else {
          this.errorMessage.set(res.message);
        }
      },
      error: (err) => {
        this.isLoading.set(false);
        this.errorMessage.set(err.error?.message || 'Failed to load request details.');
      }
    });
  }

  downloadPdf(): void {
    const id = this.requestId();
    if (!id) return;

    this.adminService.downloadRequestPdf(id).subscribe({
      next: (blob) => {
        const link = document.createElement('a');
        link.href = URL.createObjectURL(blob);
        link.download = `request_details_${id}.pdf`;
        link.click();
      },
      error: () => {
        this.errorMessage.set('Failed to download PDF.');
        setTimeout(() => this.errorMessage.set(null), 3000);
      }
    });
  }

  getStatusClass(status: string): string {
    if (!status) return '';
    const s = status.toUpperCase();
    if (s === 'CLOSED') {
      return 'bg-zinc-100 text-zinc-700 border-zinc-200 dark:bg-zinc-800/40 dark:text-zinc-300';
    }
    if (s === 'DISPOSED_OFF') {
      return 'bg-emerald-50 text-emerald-700 border-emerald-200 dark:bg-emerald-950/30 dark:text-emerald-400';
    }
    if (s === 'AWAITING_PAYMENT') {
      return 'bg-amber-50 text-amber-700 border-amber-200 dark:bg-amber-950/30 dark:text-amber-400';
    }
    if (s === 'PICKUP_IN_PROGRESS') {
      return 'bg-sky-50 text-sky-700 border-sky-200 dark:bg-sky-950/30 dark:text-sky-400';
    }
    if (s === 'VENDOR_REVIEW') {
      return 'bg-blue-50 text-blue-700 border-blue-200 dark:bg-blue-950/30 dark:text-blue-400';
    }
    if (s === 'AWAITING_USER_APPROVAL') {
      return 'bg-orange-50 text-orange-700 border-orange-200 dark:bg-orange-950/30 dark:text-orange-400';
    }
    if (s === 'SUBMITTED') {
      return 'bg-violet-50 text-violet-700 border-violet-200 dark:bg-violet-950/30 dark:text-violet-400';
    }
    return 'bg-muted text-muted-foreground border-border';
  }

  getStatusLabel(status: string): string {
    if (!status) return '';
    const s = status.toUpperCase();
    if (s === 'DISPOSED_OFF') return 'Disposed Off';
    if (s === 'AWAITING_PAYMENT') return 'Awaiting Payment';
    if (s === 'PICKUP_IN_PROGRESS') return 'Pickup In Progress';
    if (s === 'VENDOR_REVIEW') return 'Vendor Review';
    if (s === 'AWAITING_USER_APPROVAL') return 'Awaiting User Approval';
    if (s === 'SUBMITTED') return 'Submitted';
    if (s === 'CLOSED') return 'Closed';
    
    return status.split('_').map(w => w.charAt(0).toUpperCase() + w.slice(1).toLowerCase()).join(' ');
  }
}
