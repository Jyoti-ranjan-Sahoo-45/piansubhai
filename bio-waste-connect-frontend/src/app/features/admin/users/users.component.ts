import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { AdminService } from '../../../core/services/admin.service';
import { UserProfileResponse } from '../../../core/models/api.models';

@Component({
  selector: 'app-admin-users',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './users.component.html'
})
export class AdminUsersComponent implements OnInit {
  private adminService = inject(AdminService);

  usersList = signal<UserProfileResponse[]>([]);
  isLoading = signal(true);
  searchQuery = signal('');
  successMessage = signal<string | null>(null);
  errorMessage = signal<string | null>(null);

  // Filters
  activeFilter = signal<'ALL' | 'ACTIVE' | 'SUSPENDED'>('ALL');
  cityFilter = signal<string>('');
  startDate = signal<string>('');
  endDate = signal<string>('');

  // Sorting
  sortBy = signal<string>('name');
  sortOrder = signal<'asc' | 'desc'>('asc');

  // Pagination states
  pageSize = 5;
  currentPage = signal(1);

  filteredUsers = computed(() => {
    const query = this.searchQuery().toLowerCase().trim();
    const status = this.activeFilter();
    const city = this.cityFilter().toLowerCase().trim();
    const start = this.startDate();
    const end = this.endDate();
    const sortCol = this.sortBy();
    const order = this.sortOrder();

    let list = this.usersList();

    // 1. Search Query
    if (query) {
      list = list.filter(u => 
        u.name.toLowerCase().includes(query) || 
        u.email.toLowerCase().includes(query) ||
        (u.company && u.company.toLowerCase().includes(query))
      );
    }

    // 2. Status Filter
    if (status === 'ACTIVE') {
      list = list.filter(u => u.active);
    } else if (status === 'SUSPENDED') {
      list = list.filter(u => !u.active);
    }

    // 3. City Filter
    if (city) {
      list = list.filter(u => u.city && u.city.toLowerCase().includes(city));
    }

    // 4. Date range filter (createdAt)
    if (start) {
      const sDate = new Date(start);
      list = list.filter(u => u.createdAt && new Date(u.createdAt) >= sDate);
    }
    if (end) {
      const eDate = new Date(end);
      eDate.setHours(23, 59, 59, 999);
      list = list.filter(u => u.createdAt && new Date(u.createdAt) <= eDate);
    }

    // 5. Sorting
    list = [...list].sort((a: any, b: any) => {
      let valA = a[sortCol];
      let valB = b[sortCol];

      if (sortCol === 'createdAt') {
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

  paginatedUsers = computed(() => {
    const list = this.filteredUsers();
    const start = (this.currentPage() - 1) * this.pageSize;
    const end = start + this.pageSize;
    return list.slice(start, end);
  });

  totalPages = computed(() => {
    return Math.ceil(this.filteredUsers().length / this.pageSize) || 1;
  });

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers(): void {
    this.isLoading.set(true);
    this.adminService.getAllUsers().subscribe({
      next: (res) => {
        this.isLoading.set(false);
        if (res.success) {
          this.usersList.set(res.data);
        }
      },
      error: () => this.isLoading.set(false)
    });
  }

  toggleUser(user: UserProfileResponse): void {
    this.adminService.toggleUserActive(user.id).subscribe({
      next: (res) => {
        if (res.success) {
          this.successMessage.set(`Status updated for user: ${user.name}`);
          setTimeout(() => this.successMessage.set(null), 3000);
          this.loadUsers();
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

  downloadPdf(user: UserProfileResponse): void {
    this.adminService.downloadUserPdf(user.id).subscribe({
      next: (blob) => {
        const link = document.createElement('a');
        link.href = URL.createObjectURL(blob);
        link.download = `user_profile_${user.id}.pdf`;
        link.click();
      },
      error: () => {
        this.errorMessage.set('Failed to download PDF.');
        setTimeout(() => this.errorMessage.set(null), 3000);
      }
    });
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
