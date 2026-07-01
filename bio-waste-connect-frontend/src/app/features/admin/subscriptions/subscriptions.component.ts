import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { AdminService } from '../../../core/services/admin.service';

@Component({
  selector: 'app-admin-subscriptions',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './subscriptions.component.html'
})
export class AdminSubscriptionsComponent implements OnInit {
  private adminService = inject(AdminService);

  subscriptionsList = signal<any[]>([]);
  pendingSubscriptions = signal<any[]>([]);
  isLoading = signal(true);
  isSubmitting = signal(false);
  searchQuery = signal('');
  
  successMessage = signal<string | null>(null);
  errorMessage = signal<string | null>(null);

  // Filters
  planFilter = signal<string>('ALL');
  statusFilter = signal<string>('ALL');
  startDate = signal<string>('');
  endDate = signal<string>('');

  // Sorting
  sortBy = signal<string>('vendorName');
  sortOrder = signal<'asc' | 'desc'>('asc');

  // Tab view control
  activeSubTab = signal<'LIST' | 'PENDING'>('LIST');

  // Pagination states
  pageSize = 5;
  currentPage = signal(1);

  filteredSubs = computed(() => {
    const query = this.searchQuery().toLowerCase().trim();
    const plan = this.planFilter();
    const status = this.statusFilter();
    const start = this.startDate();
    const end = this.endDate();
    const sortCol = this.sortBy();
    const order = this.sortOrder();

    let list = this.subscriptionsList();

    // 1. Search Query
    if (query) {
      list = list.filter(s => 
        s.vendorName.toLowerCase().includes(query) || 
        s.plan.toLowerCase().includes(query)
      );
    }

    // 2. Plan Filter
    if (plan !== 'ALL') {
      list = list.filter(s => s.plan === plan);
    }

    // 3. Status Filter (Expired or Active)
    if (status !== 'ALL') {
      list = list.filter(s => {
        const expired = s.daysLeft <= 0;
        return status === 'EXPIRED' ? expired : !expired;
      });
    }

    // 4. Date range filter (by expiry)
    if (start) {
      const sDate = new Date(start);
      list = list.filter(s => s.expiry && new Date(s.expiry) >= sDate);
    }
    if (end) {
      const eDate = new Date(end);
      eDate.setHours(23, 59, 59, 999);
      list = list.filter(s => s.expiry && new Date(s.expiry) <= eDate);
    }

    // 5. Sorting
    list = [...list].sort((a: any, b: any) => {
      let valA = a[sortCol];
      let valB = b[sortCol];

      if (sortCol === 'expiry') {
        valA = valA ? new Date(valA).getTime() : 0;
        valB = valB ? new Date(valB).getTime() : 0;
      } else {
        valA = valA ? valA.toString().toLowerCase() : '';
        valB = valB ? valB.toString().toLowerCase() : '';
      }

      if (valA < valB) return order === 'asc' ? -1 : 1;
      if (valA > valB) return order === 'asc' ? 1 : -1;
      return 0;
    });

    return list;
  });

  paginatedSubs = computed(() => {
    const list = this.filteredSubs();
    const start = (this.currentPage() - 1) * this.pageSize;
    const end = start + this.pageSize;
    return list.slice(start, end);
  });

  totalPages = computed(() => {
    return Math.ceil(this.filteredSubs().length / this.pageSize) || 1;
  });

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.isLoading.set(true);
    this.adminService.getAllSubscriptions().subscribe({
      next: (res) => {
        if (res.success) {
          this.subscriptionsList.set(res.data);
        }
        this.adminService.getPendingSubscriptions().subscribe({
          next: (pendingRes) => {
            this.isLoading.set(false);
            if (pendingRes.success) {
              this.pendingSubscriptions.set(pendingRes.data);
            }
          },
          error: () => this.isLoading.set(false)
        });
      },
      error: () => this.isLoading.set(false)
    });
  }

  activateSubscription(sub: any): void {
    this.isSubmitting.set(true);
    this.errorMessage.set(null);
    this.successMessage.set(null);

    this.adminService.activateSubscription(sub.id).subscribe({
      next: (res) => {
        this.isSubmitting.set(false);
        if (res.success) {
          this.successMessage.set('Subscription successfully activated for vendor.');
          setTimeout(() => this.successMessage.set(null), 3000);
          this.loadData();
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

  toggleSort(column: string): void {
    if (this.sortBy() === column) {
      this.sortOrder.set(this.sortOrder() === 'asc' ? 'desc' : 'asc');
    } else {
      this.sortBy.set(column);
      this.sortOrder.set('asc');
    }
  }

  downloadPdf(sub: any): void {
    this.adminService.downloadSubscriptionPdf(sub.id).subscribe({
      next: (blob) => {
        const link = document.createElement('a');
        link.href = URL.createObjectURL(blob);
        link.download = `subscription_invoice_${sub.id}.pdf`;
        link.click();
      },
      error: () => {
        this.errorMessage.set('Failed to download PDF.');
        setTimeout(() => this.errorMessage.set(null), 3000);
      }
    });
  }

  getStatusClass(sub: any): string {
    const days = sub.daysLeft;
    if (days <= 0) {
      return 'text-red-600 bg-red-50 dark:bg-red-950/30';
    }
    if (days < 30) {
      return 'text-amber-600 bg-amber-50 dark:bg-amber-950/30';
    }
    return 'text-emerald-600 bg-emerald-50 dark:bg-emerald-950/30';
  }

  getStatusLabel(sub: any): string {
    const days = sub.daysLeft;
    if (days <= 0) {
      return 'Expired';
    }
    if (days < 30) {
      return `Expires in ${days}d`;
    }
    return `Active (${days}d)`;
  }

  prevPage(): void {
    if (this.currentPage() > 1) {
      this.currentPage.set(this.currentPage() - 1);
    }
  }

  nextPage(): void {
    if (this.currentPage() < this.totalPages()) {
      this.currentPage.set(this.currentPage() + 1);
    }
  }

  mathMin(a: number, b: number): number {
    return Math.min(a, b);
  }
}
