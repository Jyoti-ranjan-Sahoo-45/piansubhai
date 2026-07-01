import { Component, OnInit, OnDestroy, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';
import { RequestService } from '../../../core/services/request.service';
import { MasterDataService } from '../../../core/services/master-data.service';
import { ToastService } from '../../../core/services/toast.service';
import { PickupRequestResponse, WasteCategory } from '../../../core/models/api.models';

@Component({
  selector: 'app-user-reports',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './reports.component.html',
  styleUrls: ['./reports.component.css']
})
export class UserReportsComponent implements OnInit, OnDestroy {
  private requestService = inject(RequestService);
  private masterDataService = inject(MasterDataService);
  private toastService = inject(ToastService);

  private searchSubject = new Subject<string>();

  // Filters State
  search = '';
  category = '';
  startDate = '';
  endDate = '';
  page = 0;
  size = 10;
  sortBy = 'createdAt';
  sortDir = 'desc';

  // Master Data
  categories = signal<WasteCategory[]>([]);

  // Responses
  requests = signal<PickupRequestResponse[]>([]);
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
    const filterPayload = {
      status: 'CLOSED', // Completed disposals
      search: this.search,
      category: this.category,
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
          this.requests.set(res.data.content);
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
    this.loadRequests();
  }

  changePage(newPage: number): void {
    if (newPage >= 0 && newPage < this.totalPages()) {
      this.page = newPage;
      this.loadRequests();
    }
  }

  downloadReport(reqId: number, requestId: string): void {
    this.toastService.info(`Downloading PDF for ${requestId}...`);
    this.requestService.downloadUserReport(reqId).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `disposal_report_${requestId}.pdf`;
        a.click();
        window.URL.revokeObjectURL(url);
        this.toastService.success(`Report downloaded successfully.`);
      },
      error: () => {
        this.toastService.error('Failed to download report PDF. Ensure disposal has been fully completed.');
      }
    });
  }
}
