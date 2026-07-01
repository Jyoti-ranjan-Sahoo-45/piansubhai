import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { AdminService } from '../../../core/services/admin.service';
import { VendorProfileResponse } from '../../../core/models/api.models';

@Component({
  selector: 'app-admin-vendors',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './vendors.component.html'
})
export class AdminVendorsComponent implements OnInit {
  private adminService = inject(AdminService);

  vendorsList = signal<VendorProfileResponse[]>([]);
  isLoading = signal(true);
  searchQuery = signal('');
  successMessage = signal<string | null>(null);
  errorMessage = signal<string | null>(null);

  // Filters
  activeFilter = signal<'ALL' | 'ACTIVE' | 'SUSPENDED'>('ALL');
  subscriptionFilter = signal<'ALL' | 'ACTIVE' | 'EXPIRED' | 'PENDING'>('ALL');
  cityFilter = signal<string>('');
  startDate = signal<string>('');
  endDate = signal<string>('');

  // Sorting
  sortBy = signal<string>('name');
  sortOrder = signal<'asc' | 'desc'>('asc');

  // Pagination states
  pageSize = 5;
  currentPage = signal(1);

  filteredVendors = computed(() => {
    const query = this.searchQuery().toLowerCase().trim();
    const status = this.activeFilter();
    const subStatus = this.subscriptionFilter();
    const city = this.cityFilter().toLowerCase().trim();
    const start = this.startDate();
    const end = this.endDate();
    const sortCol = this.sortBy();
    const order = this.sortOrder();

    let list = this.vendorsList();

    // 1. Search Query
    if (query) {
      list = list.filter(v => 
        v.name.toLowerCase().includes(query) || 
        v.email.toLowerCase().includes(query) ||
        (v.city && v.city.toLowerCase().includes(query))
      );
    }

    // 2. Status Filter
    if (status === 'ACTIVE') {
      list = list.filter(v => v.active);
    } else if (status === 'SUSPENDED') {
      list = list.filter(v => !v.active);
    }

    // 3. Subscription Status Filter
    if (subStatus !== 'ALL') {
      list = list.filter(v => v.subscriptionStatus === subStatus);
    }

    // 4. City Filter
    if (city) {
      list = list.filter(v => v.city && v.city.toLowerCase().includes(city));
    }

    // 5. Date Range Filter
    if (start) {
      const sDate = new Date(start);
      list = list.filter(v => v.createdAt && new Date(v.createdAt) >= sDate);
    }
    if (end) {
      const eDate = new Date(end);
      eDate.setHours(23, 59, 59, 999);
      list = list.filter(v => v.createdAt && new Date(v.createdAt) <= eDate);
    }

    // 6. Sorting
    list = [...list].sort((a: any, b: any) => {
      let valA = a[sortCol];
      let valB = b[sortCol];

      if (sortCol === 'createdAt') {
        valA = valA ? new Date(valA).getTime() : 0;
        valB = valB ? new Date(valB).getTime() : 0;
      } else if (sortCol === 'rating' || sortCol === 'completedPickups') {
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

  paginatedVendors = computed(() => {
    const list = this.filteredVendors();
    const start = (this.currentPage() - 1) * this.pageSize;
    const end = start + this.pageSize;
    return list.slice(start, end);
  });

  totalPages = computed(() => {
    return Math.ceil(this.filteredVendors().length / this.pageSize) || 1;
  });

  ngOnInit(): void {
    this.loadVendors();
  }

  loadVendors(): void {
    this.isLoading.set(true);
    this.adminService.getAllVendors().subscribe({
      next: (res) => {
        this.isLoading.set(false);
        if (res.success) {
          this.vendorsList.set(res.data);
        }
      },
      error: () => this.isLoading.set(false)
    });
  }

  toggleVendor(vendor: VendorProfileResponse): void {
    this.adminService.toggleVendorActive(vendor.id).subscribe({
      next: (res) => {
        if (res.success) {
          this.successMessage.set(`Status updated for vendor: ${vendor.name}`);
          setTimeout(() => this.successMessage.set(null), 3000);
          this.loadVendors();
        } else {
          this.errorMessage.set(res.message);
        }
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

  downloadPdf(vendor: VendorProfileResponse): void {
    this.adminService.downloadVendorPdf(vendor.id).subscribe({
      next: (blob) => {
        const link = document.createElement('a');
        link.href = URL.createObjectURL(blob);
        link.download = `vendor_profile_${vendor.id}.pdf`;
        link.click();
      },
      error: () => {
        this.errorMessage.set('Failed to download PDF.');
        setTimeout(() => this.errorMessage.set(null), 3000);
      }
    });
  }

  getPlan(vendor: VendorProfileResponse): string {
    if (vendor.name.includes('GreenLoop')) return 'Starter';
    if (vendor.name.includes('ZeroWaste')) return 'Enterprise';
    return 'Professional';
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
