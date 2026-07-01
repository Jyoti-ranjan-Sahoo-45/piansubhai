import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { AdminService } from '../../../core/services/admin.service';

@Component({
  selector: 'app-admin-requests',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './requests.component.html'
})
export class AdminRequestsComponent implements OnInit {
  private adminService = inject(AdminService);

  requestsList = signal<any[]>([]);
  isLoading = signal(true);
  searchQuery = signal('');

  // Filters
  statusFilter = signal<string>('ALL');
  categoryFilter = signal<string>('ALL');
  cityFilter = signal<string>('');
  startDate = signal<string>('');
  endDate = signal<string>('');

  // Sorting
  sortBy = signal<string>('createdAt');
  sortOrder = signal<'asc' | 'desc'>('desc');

  // Pagination states
  pageSize = 8;
  currentPage = signal(1);

  filteredRequests = computed(() => {
    const query = this.searchQuery().toLowerCase().trim();
    const status = this.statusFilter();
    const category = this.categoryFilter();
    const city = this.cityFilter().toLowerCase().trim();
    const start = this.startDate();
    const end = this.endDate();
    const sortCol = this.sortBy();
    const order = this.sortOrder();

    let list = this.requestsList();

    // 1. Search Query
    if (query) {
      list = list.filter(r => 
        r.requestId.toLowerCase().includes(query) || 
        r.userName.toLowerCase().includes(query) ||
        (r.vendorName && r.vendorName.toLowerCase().includes(query)) ||
        r.category.toLowerCase().includes(query) ||
        r.city.toLowerCase().includes(query)
      );
    }

    // 2. Status Filter
    if (status !== 'ALL') {
      list = list.filter(r => r.status === status);
    }

    // 3. Category Filter
    if (category !== 'ALL') {
      list = list.filter(r => r.category === category);
    }

    // 4. City Filter
    if (city) {
      list = list.filter(r => r.city && r.city.toLowerCase().includes(city));
    }

    // 5. Date range filter
    if (start) {
      const sDate = new Date(start);
      list = list.filter(r => r.createdAt && new Date(r.createdAt) >= sDate);
    }
    if (end) {
      const eDate = new Date(end);
      eDate.setHours(23, 59, 59, 999);
      list = list.filter(r => r.createdAt && new Date(r.createdAt) <= eDate);
    }

    // 6. Sorting
    list = [...list].sort((a: any, b: any) => {
      let valA = a[sortCol];
      let valB = b[sortCol];

      if (sortCol === 'createdAt') {
        valA = valA ? new Date(valA).getTime() : 0;
        valB = valB ? new Date(valB).getTime() : 0;
      } else if (sortCol === 'quantity' || sortCol === 'amount') {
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

  paginatedRequests = computed(() => {
    const list = this.filteredRequests();
    const start = (this.currentPage() - 1) * this.pageSize;
    const end = start + this.pageSize;
    return list.slice(start, end);
  });

  totalPages = computed(() => {
    return Math.ceil(this.filteredRequests().length / this.pageSize) || 1;
  });

  ngOnInit(): void {
    this.loadRequests();
  }

  loadRequests(): void {
    this.isLoading.set(true);
    this.adminService.getAllRequests().subscribe({
      next: (res) => {
        this.isLoading.set(false);
        if (res.success) {
          this.requestsList.set(res.data);
        }
      },
      error: () => this.isLoading.set(false)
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

  downloadPdf(r: any): void {
    this.adminService.downloadRequestPdf(r.id).subscribe({
      next: (blob) => {
        const link = document.createElement('a');
        link.href = URL.createObjectURL(blob);
        link.download = `request_details_${r.id}.pdf`;
        link.click();
      },
      error: () => {
        // Fallback or show error
      }
    });
  }

  getStatusClass(status: string): string {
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
