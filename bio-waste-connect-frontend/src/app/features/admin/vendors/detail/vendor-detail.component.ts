import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { AdminService } from '../../../../core/services/admin.service';
import { VendorProfileResponse } from '../../../../core/models/api.models';

@Component({
  selector: 'app-admin-vendor-detail',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './vendor-detail.component.html'
})
export class AdminVendorDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private adminService = inject(AdminService);

  vendorId = signal<number | null>(null);
  vendor = signal<VendorProfileResponse | null>(null);
  isLoading = signal(true);
  isUpdating = signal(false);
  successMessage = signal<string | null>(null);
  errorMessage = signal<string | null>(null);

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.vendorId.set(+idParam);
      this.loadVendor();
    } else {
      this.router.navigate(['/admin/vendors']);
    }
  }

  loadVendor(): void {
    const id = this.vendorId();
    if (!id) return;

    this.isLoading.set(true);
    this.adminService.getVendorById(id).subscribe({
      next: (res) => {
        this.isLoading.set(false);
        if (res.success) {
          this.vendor.set(res.data);
        } else {
          this.errorMessage.set(res.message);
        }
      },
      error: (err) => {
        this.isLoading.set(false);
        this.errorMessage.set(err.error?.message || 'Failed to load vendor details.');
      }
    });
  }

  toggleVendorStatus(): void {
    const v = this.vendor();
    if (!v) return;

    this.isUpdating.set(true);
    this.adminService.toggleVendorActive(v.id).subscribe({
      next: (res) => {
        this.isUpdating.set(false);
        if (res.success) {
          this.successMessage.set(`Status updated successfully.`);
          setTimeout(() => this.successMessage.set(null), 3000);
          this.loadVendor();
        } else {
          this.errorMessage.set(res.message);
        }
      },
      error: (err) => {
        this.isUpdating.set(false);
        this.errorMessage.set(err.error?.message || 'Failed to update status.');
      }
    });
  }

  downloadPdf(): void {
    const id = this.vendorId();
    if (!id) return;

    this.adminService.downloadVendorPdf(id).subscribe({
      next: (blob) => {
        const link = document.createElement('a');
        link.href = URL.createObjectURL(blob);
        link.download = `vendor_profile_${id}.pdf`;
        link.click();
      },
      error: () => {
        this.errorMessage.set('Failed to download PDF.');
        setTimeout(() => this.errorMessage.set(null), 3000);
      }
    });
  }
}
