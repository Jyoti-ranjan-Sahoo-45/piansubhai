import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AdminService } from '../../../core/services/admin.service';

@Component({
  selector: 'app-admin-audit',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './audit.component.html'
})
export class AdminAuditComponent implements OnInit {
  private adminService = inject(AdminService);

  auditLogsList = signal<any[]>([]);
  isLoading = signal(true);
  searchQuery = signal('');

  // Pagination states
  pageSize = 10;
  currentPage = signal(1);

  filteredLogs = computed(() => {
    const query = this.searchQuery().toLowerCase().trim();
    const list = this.auditLogsList();
    if (!query) return list;
    return list.filter(l => 
      (l.actor && l.actor.toLowerCase().includes(query)) || 
      (l.action && l.action.toLowerCase().includes(query)) || 
      (l.entity && l.entity.toLowerCase().includes(query))
    );
  });

  paginatedLogs = computed(() => {
    const list = this.filteredLogs();
    const start = (this.currentPage() - 1) * this.pageSize;
    const end = start + this.pageSize;
    return list.slice(start, end);
  });

  totalPages = computed(() => {
    return Math.ceil(this.filteredLogs().length / this.pageSize) || 1;
  });

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.isLoading.set(true);
    this.adminService.getAuditLogs().subscribe({
      next: (res) => {
        this.isLoading.set(false);
        if (res.success) {
          this.auditLogsList.set(res.data);
        }
      },
      error: () => this.isLoading.set(false)
    });
  }

  exportCSV(): void {
    const logs = this.filteredLogs();
    if (logs.length === 0) return;

    const headers = ['Timestamp', 'Actor', 'Action', 'Entity'];
    const csvRows = [headers.join(',')];

    for (const l of logs) {
      const row = [
        `"${l.time}"`,
        `"${l.actor || '—'}"`,
        `"${l.action || '—'}"`,
        `"${l.entity || '—'}"`
      ];
      csvRows.push(row.join(','));
    }

    const csvContent = 'data:text/csv;charset=utf-8,' + csvRows.join('\n');
    const encodedUri = encodeURI(csvContent);
    const link = document.createElement('a');
    link.setAttribute('href', encodedUri);
    link.setAttribute('download', 'platform_audit_logs.csv');
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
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
