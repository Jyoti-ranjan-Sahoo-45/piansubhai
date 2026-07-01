import { Component, OnInit, OnDestroy, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { forkJoin, Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';
import { RequestService } from '../../../core/services/request.service';
import { MasterDataService } from '../../../core/services/master-data.service';
import { PickupRequestResponse, WasteCategory } from '../../../core/models/api.models';

@Component({
  selector: 'app-user-payments',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './payments.component.html',
  styleUrls: ['./payments.component.css']
})
export class UserPaymentsComponent implements OnInit, OnDestroy {
  private requestService = inject(RequestService);
  private masterDataService = inject(MasterDataService);

  private searchSubject = new Subject<string>();
  initialized = signal(false);

  // Filters State
  search = '';
  category = '';
  startDate = '';
  endDate = '';
  
  // Sorting State
  sortBy = signal<string>('createdAt');
  sortDir = signal<'asc' | 'desc'>('desc');

  // Master Data
  categories = signal<WasteCategory[]>([]);

  // Responses
  requestsList = signal<PickupRequestResponse[]>([]);
  isLoading = signal(true);

  // Computed filtered & sorted list
  filteredRequests = computed(() => {
    let list = this.requestsList();
    const query = this.search.toLowerCase().trim();
    const cat = this.category;
    const start = this.startDate;
    const end = this.endDate;
    const sortCol = this.sortBy();
    const order = this.sortDir();

    // 1. Search Query Filter
    if (query) {
      list = list.filter(r => 
        r.requestId.toLowerCase().includes(query) || 
        r.category.toLowerCase().includes(query) || 
        (r.vendorName && r.vendorName.toLowerCase().includes(query))
      );
    }

    // 2. Category Filter
    if (cat) {
      list = list.filter(r => r.category === cat);
    }

    // 3. Date Range Filter
    if (start) {
      const sDate = new Date(start);
      list = list.filter(r => r.pickupDate && new Date(r.pickupDate) >= sDate);
    }
    if (end) {
      const eDate = new Date(end);
      eDate.setHours(23, 59, 59, 999);
      list = list.filter(r => r.pickupDate && new Date(r.pickupDate) <= eDate);
    }

    // 4. Sorting
    list = [...list].sort((a: any, b: any) => {
      let valA = a[sortCol];
      let valB = b[sortCol];

      if (sortCol === 'createdAt' || sortCol === 'pickupDate') {
        valA = valA ? new Date(valA).getTime() : 0;
        valB = valB ? new Date(valB).getTime() : 0;
      } else if (sortCol === 'totalAmount') {
        valA = valA || 0;
        valB = valB || 0;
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

  ngOnInit(): void {
    this.loadCategories();
    this.loadRequests();

    this.searchSubject.pipe(
      debounceTime(350),
      distinctUntilChanged()
    ).subscribe(val => {
      this.search = val;
    });
  }

  ngOnDestroy(): void {
    this.searchSubject.complete();
  }

  loadCategories(): void {
    this.masterDataService.getWasteCategories().subscribe({
      next: (res) => {
        if (res.success) this.categories.set(res.data);
      }
    });
  }

  onSearchChange(val: string): void {
    this.searchSubject.next(val);
  }

  loadRequests(): void {
    this.isLoading.set(true);
    const base = {
      page: 0,
      size: 100,
      sortBy: 'createdAt',
      sortDir: 'desc'
    };

    forkJoin({
      awaitingApproval: this.requestService.getUserRequests({ ...base, status: 'AWAITING_USER_APPROVAL' }),
      awaitingPayment: this.requestService.getUserRequests({ ...base, status: 'AWAITING_PAYMENT' })
    }).subscribe({
      next: ({ awaitingApproval, awaitingPayment }) => {
        this.isLoading.set(false);
        this.initialized.set(true);
        const merged = [
          ...(awaitingApproval.data?.content || []),
          ...(awaitingPayment.data?.content || [])
        ];
        this.requestsList.set(merged);
      },
      error: () => {
        this.isLoading.set(false);
        this.initialized.set(true);
      }
    });
  }

  applyFilters(): void {
    // Computed signals handle this automatically
  }

  resetFilters(): void {
    this.search = '';
    this.category = '';
    this.startDate = '';
    this.endDate = '';
  }

  toggleSort(column: string): void {
    if (this.sortBy() === column) {
      this.sortDir.set(this.sortDir() === 'asc' ? 'desc' : 'asc');
    } else {
      this.sortBy.set(column);
      this.sortDir.set('asc');
    }
  }
}
