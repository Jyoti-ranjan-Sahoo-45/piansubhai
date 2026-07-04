import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { RequestService } from '../../../core/services/request.service';
import { MasterDataService } from '../../../core/services/master-data.service';
import { ToastService } from '../../../core/services/toast.service';
import { PickupRequestResponse, WasteCategory } from '../../../core/models/api.models';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';

@Component({
  selector: 'app-request-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './request-list.component.html',
  styleUrls: ['./request-list.component.css']
})
export class RequestListComponent implements OnInit {
  private requestService = inject(RequestService);
  private masterDataService = inject(MasterDataService);
  private toastService = inject(ToastService);

  private searchSubject = new Subject<string>();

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

  // Master Data list
  categories = signal<WasteCategory[]>([]);

  // Response state
  requestsList = signal<PickupRequestResponse[]>([]);
  totalElements = signal(0);
  totalPages = signal(0);
  isLoading = signal(true);

  ngOnInit(): void {
    this.loadCategories();
    this.loadRequests();

    this.searchSubject.pipe(
      debounceTime(350),
      distinctUntilChanged()
    ).subscribe(val => {
      this.search = val;
      this.applyFilters();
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

    this.requestService.getUserRequests(filterPayload).subscribe({
      next: (res) => {
        this.isLoading.set(false);
        if (res.success && res.data) {
          this.requestsList.set(res.data.content);
          this.totalElements.set(res.data.totalElements);
          this.totalPages.set(res.data.totalPages);
        }
      },
      error: () => this.isLoading.set(false)
    });
  }

  applyFilters(): void {
    this.page = 0;
    this.loadRequests();
  }

  onSearchChange(value: string): void {
    this.searchSubject.next(value);
  }

  toggleSort(column: string): void {
    if (this.sortBy === column) {
      this.sortDir = this.sortDir === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortBy = column;
      this.sortDir = 'asc';
    }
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
    this.toastService.info('Filters have been reset.');
  }

  changePage(newPage: number): void {
    if (newPage >= 0 && newPage < this.totalPages()) {
      this.page = newPage;
      this.loadRequests();
    }
  }

  downloadReport(id: number, requestId: string): void {
    this.toastService.info(`Generating report for ${requestId}...`);
    this.requestService.downloadUserReport(id).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `disposal_report_${requestId}.pdf`;
        a.click();
        window.URL.revokeObjectURL(url);
        this.toastService.success(`Report downloaded successfully.`);
      },
      error: (err) => {
        this.toastService.error('Failed to download report PDF. Ensure disposal is fully completed.');
      }
    });
  }

  confirmPickup(id: number): void {
    this.requestService.confirmPickup(id).subscribe({
      next: (res) => {
        if (res.success) {
          this.toastService.success('Pickup confirmed successfully!');
          this.loadRequests();
        } else {
          this.toastService.error(res.message);
        }
      },
      error: (err) => {
        this.toastService.error(err.error?.message || 'Failed to confirm pickup.');
      }
    });
  }
}
