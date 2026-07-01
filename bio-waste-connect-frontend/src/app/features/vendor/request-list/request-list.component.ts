import { Component, OnInit, OnDestroy, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { Subject } from 'rxjs';
import { debounceTime } from 'rxjs/operators';
import { RequestService } from '../../../core/services/request.service';
import { MasterDataService } from '../../../core/services/master-data.service';
import { ProfileService } from '../../../core/services/profile.service';
import { ToastService } from '../../../core/services/toast.service';
import { PickupRequestResponse, WasteCategory } from '../../../core/models/api.models';

@Component({
  selector: 'app-vendor-requests',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './request-list.component.html',
  styleUrls: ['./request-list.component.css']
})
export class VendorRequestsComponent implements OnInit, OnDestroy {
  private requestService = inject(RequestService);
  private masterDataService = inject(MasterDataService);
  private profileService = inject(ProfileService);
  private toastService = inject(ToastService);

  // Debounced search so the input keeps focus while typing/backspacing (Bug 3/12/19)
  private searchSubject = new Subject<void>();

  // Tracks whether the first load finished, so we never tear down the
  // toolbar/search input on subsequent empty result sets.
  initialized = signal(false);

  // Gating status
  isSubscribed = signal(true);

  // Filters State
  status = '';
  category = '';
  search = '';
  paymentStatus = '';
  startDate = '';
  endDate = '';
  page = 0;
  size = 10;
  sortBy = 'createdAt';
  sortDir = 'desc';

  // Master lists
  categories = signal<WasteCategory[]>([]);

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

  /** Called on each keystroke in the search box; debounced so focus is retained. */
  onSearchChange(): void {
    this.searchSubject.next();
  }

  checkSubscription(): void {
    this.isLoading.set(true);
    this.profileService.getSubscriptionStatus().subscribe({
      next: (res) => {
        if (res.success && res.data && res.data.status === 'ACTIVE') {
          this.isSubscribed.set(true);
          this.loadCategories();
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

  loadCategories(): void {
    this.masterDataService.getWasteCategories().subscribe({
      next: (res) => {
        if (res.success) this.categories.set(res.data);
      }
    });
  }

  loadRequests(): void {
    this.isLoading.set(true);
    const filterPayload = {
      status: this.status,
      category: this.category,
      search: this.search,
      paymentStatus: this.paymentStatus,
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

  downloadRequest(req: PickupRequestResponse): void {
    this.toastService.info('Preparing request PDF...');
    this.requestService.downloadVendorRequestPdf(req.id).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `request_${req.requestId}.pdf`;
        a.click();
        window.URL.revokeObjectURL(url);
        this.toastService.success('Request details downloaded.');
      },
      error: () => this.toastService.error('Failed to download request PDF.')
    });
  }

  applyFilters(): void {
    this.page = 0;
    this.loadRequests();
  }

  resetFilters(): void {
    this.status = '';
    this.category = '';
    this.search = '';
    this.paymentStatus = '';
    this.startDate = '';
    this.endDate = '';
    this.page = 0;
    this.loadRequests();
  }

  changePage(newPage: number): void {
    if (newPage >= 0 && newPage < this.totalPages()) {
      this.page = newPage;
      this.loadRequests();
    }
  }
}
