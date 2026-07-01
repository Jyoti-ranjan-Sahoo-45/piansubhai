import { Component, OnInit, OnDestroy, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { Subject } from 'rxjs';
import { debounceTime } from 'rxjs/operators';
import { RequestService } from '../../../core/services/request.service';
import { DashboardService } from '../../../core/services/dashboard.service';
import { ProfileService } from '../../../core/services/profile.service';
import { ToastService } from '../../../core/services/toast.service';
import { PickupRequestResponse, VendorKpiResponse } from '../../../core/models/api.models';

@Component({
  selector: 'app-vendor-earnings',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './earnings.component.html',
  styleUrls: ['./earnings.component.css']
})
export class VendorEarningsComponent implements OnInit, OnDestroy {
  private requestService = inject(RequestService);
  private dashboardService = inject(DashboardService);
  private profileService = inject(ProfileService);
  private toastService = inject(ToastService);

  private searchSubject = new Subject<void>();
  initialized = signal(false);

  // Gating status
  isSubscribed = signal(true);

  // Stats
  kpis = signal<VendorKpiResponse | null>(null);

  // Filters State
  search = '';
  category = '';
  startDate = '';
  endDate = '';
  page = 0;
  size = 10;
  sortBy = 'createdAt';
  sortDir = 'desc';

  // Responses
  requests = signal<PickupRequestResponse[]>([]);
  totalElements = signal(0);
  totalPages = signal(0);
  isLoading = signal(true);

  ngOnInit(): void {
    this.searchSubject.pipe(debounceTime(350)).subscribe(() => {
      this.page = 0;
      this.loadRequests();
    });
    this.checkSubscription();
  }

  ngOnDestroy(): void {
    this.searchSubject.complete();
  }

  onSearchChange(): void {
    this.searchSubject.next();
  }

  checkSubscription(): void {
    this.isLoading.set(true);
    this.profileService.getSubscriptionStatus().subscribe({
      next: (res) => {
        if (res.success && res.data && res.data.status === 'ACTIVE') {
          this.isSubscribed.set(true);
          this.loadKpis();
          this.loadRequests();
        } else {
          this.isSubscribed.set(false);
          this.isLoading.set(false);
        }
      },
      error: () => {
        this.isSubscribed.set(false);
        this.isLoading.set(false);
      }
    });
  }

  loadKpis(): void {
    this.dashboardService.getVendorKpis().subscribe({
      next: (res) => {
        if (res.success) {
          this.kpis.set(res.data);
        }
      }
    });
  }

  loadRequests(): void {
    this.isLoading.set(true);
    const filterPayload = {
      paymentStatus: 'PAID', // Only show paid transactions
      search: this.search,
      category: this.category,
      startDate: this.startDate,
      endDate: this.endDate,
      page: this.page,
      size: this.size,
      sortBy: this.sortBy,
      sortDir: this.sortDir
    };

    this.requestService.getVendorRequests(filterPayload).subscribe({
      next: (res) => {
        this.isLoading.set(false);
        this.initialized.set(true);
        if (res.success && res.data) {
          this.requests.set(res.data.content);
          this.totalElements.set(res.data.totalElements);
          this.totalPages.set(res.data.totalPages);
        }
      },
      error: () => {
        this.isLoading.set(false);
        this.initialized.set(true);
      }
    });
  }

  applyFilters(): void {
    this.page = 0;
    this.loadRequests();
  }

  resetFilters(): void {
    this.search = '';
    this.category = '';
    this.startDate = '';
    this.endDate = '';
    this.page = 0;
    this.loadRequests();
  }

  toggleSort(column: string): void {
    if (this.sortBy === column) {
      this.sortDir = this.sortDir === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortBy = column;
      this.sortDir = 'asc';
    }
    this.page = 0;
    this.loadRequests();
  }

  changePage(newPage: number): void {
    if (newPage >= 0 && newPage < this.totalPages()) {
      this.page = newPage;
      this.loadRequests();
    }
  }

  downloadEarning(req: PickupRequestResponse): void {
    this.toastService.info('Preparing earning PDF...');
    this.requestService.downloadVendorRequestPdf(req.id).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `earning_${req.requestId}.pdf`;
        a.click();
        window.URL.revokeObjectURL(url);
        this.toastService.success('Earning details downloaded.');
      },
      error: () => this.toastService.error('Failed to download earning PDF.')
    });
  }
}
