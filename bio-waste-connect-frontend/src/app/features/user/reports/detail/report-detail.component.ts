import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { RequestService } from '../../../../core/services/request.service';
import { ToastService } from '../../../../core/services/toast.service';
import { PickupRequestResponse } from '../../../../core/models/api.models';

@Component({
  selector: 'app-report-detail',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <div class="max-w-4xl mx-auto py-4 animate-fade-in space-y-6">
      <!-- Back Navigation -->
      <a [routerLink]="isVendor() ? '/vendor/reports' : '/user/reports'" class="inline-flex items-center gap-1.5 text-sm font-semibold text-muted-foreground hover:text-foreground transition-colors">
        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="h-4 w-4"><line x1="19" y1="12" x2="5" y2="12"/><polyline points="12 19 5 12 12 5"/></svg>
        Back to Reports
      </a>

      @if (isLoading()) {
        <div class="flex items-center justify-center min-h-[300px] flex-col gap-3">
          <span class="animate-spin rounded-full h-8 w-8 border-b-2 border-primary"></span>
          <p class="text-sm text-muted-foreground">Generating certificate details...</p>
        </div>
      } @else {
        @if (errorMessage()) {
          <div class="p-4 rounded-xl bg-destructive/10 border border-destructive/20 text-destructive text-sm flex items-center gap-2">
            <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="h-4 w-4"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>
            <span>{{ errorMessage() }}</span>
          </div>
        } @else {
          <!-- Professional Certificate Layout -->
          <div class="rounded-2xl border border-border bg-card shadow-lg p-8 md:p-12 relative overflow-hidden flex flex-col justify-between min-h-[600px] print:border-none print:shadow-none print:p-0">
            <!-- Decorative Green/Teal Header Bar -->
            <div class="absolute top-0 left-0 right-0 h-2 bg-gradient-to-r from-primary to-secondary"></div>
            
            <div class="space-y-8">
              <!-- Certificate Logo & Title -->
              <div class="flex flex-col md:flex-row md:items-start justify-between gap-4 border-b border-border/80 pb-6">
                <div class="space-y-1">
                  <div class="text-xs font-bold text-primary uppercase tracking-widest">BIOWASTE CONNECT</div>
                  <h1 class="text-2xl font-extrabold text-foreground tracking-tight">SAFE DISPOSAL CERTIFICATE</h1>
                  <p class="text-xs text-muted-foreground">Certified Environmental Compliance Document</p>
                </div>
                <div class="text-right md:text-right text-xs">
                  <div class="text-muted-foreground font-semibold">REPORT NO:</div>
                  <div class="font-mono font-bold text-foreground text-sm">
                    {{ request()?.requestId?.replace('BWC-', 'RPT-')?.replace('REQ-', 'RPT-') }}-{{ request()?.disposalDate?.replace('-', '') || '2026' }}
                  </div>
                  <div class="text-muted-foreground font-semibold mt-1">ISSUED DATE:</div>
                  <div class="font-bold text-foreground">{{ request()?.updatedAt | date:'dd/MM/yyyy' }}</div>
                </div>
              </div>

              <!-- Statement of Certification -->
              <div class="text-center py-4 px-4 bg-muted/20 rounded-xl leading-relaxed">
                <p class="text-sm font-semibold text-foreground">
                  This document serves to certify that the specified bio-hazardous or recyclable waste collected from the generator named below has been safely transported, processed, and disposed of in strict accordance with national ecological regulations and safety guidelines.
                </p>
              </div>

              <!-- Details Grid -->
              <div class="grid grid-cols-1 md:grid-cols-2 gap-8 text-xs pt-2">
                <!-- Left: Generator Details -->
                <div class="space-y-3">
                  <h3 class="font-bold uppercase tracking-wider text-muted-foreground border-b pb-1">1. WASTE GENERATOR</h3>
                  <div>
                    <span class="text-muted-foreground block font-medium">Facility / Company:</span>
                    <span class="font-bold text-foreground text-sm">{{ request()?.userName }}</span>
                  </div>
                  <div>
                    <span class="text-muted-foreground block font-medium">Collection Site Address:</span>
                    <span class="font-bold text-foreground leading-relaxed">{{ request()?.pickupLocation }}</span>
                  </div>
                  <div>
                    <span class="text-muted-foreground block font-medium">Contact Person:</span>
                    <span class="font-bold text-foreground">{{ request()?.contactPerson }}</span>
                  </div>
                </div>

                <!-- Right: Disposal & Vendor Details -->
                <div class="space-y-3">
                  <h3 class="font-bold uppercase tracking-wider text-muted-foreground border-b pb-1">2. CERTIFIED DISPOSAL METHOD</h3>
                  <div>
                    <span class="text-muted-foreground block font-medium">Certified Partner:</span>
                    <span class="font-bold text-foreground text-sm">{{ request()?.vendorName }}</span>
                  </div>
                  <div>
                    <span class="text-muted-foreground block font-medium">Disposal Facility:</span>
                    <span class="font-bold text-foreground">{{ request()?.disposalFacility || 'EcoCycle Waste Treatment Hub' }}</span>
                  </div>
                  <div class="grid grid-cols-2 gap-4">
                    <div>
                      <span class="text-muted-foreground block font-medium">Disposal Method:</span>
                      <span class="font-bold text-foreground capitalize">{{ request()?.disposalMethod?.toLowerCase() || 'incineration' }}</span>
                    </div>
                    <div>
                      <span class="text-muted-foreground block font-medium">Disposal Date:</span>
                      <span class="font-bold text-foreground">{{ request()?.disposalDate | date:'dd/MM/yyyy' }}</span>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Waste Details Table -->
              <div class="border border-border/80 rounded-xl overflow-hidden pt-2">
                <div class="bg-muted/40 px-4 py-2 border-b border-border/80 font-bold uppercase tracking-wider text-[10px] text-muted-foreground">3. SPECIFICATIONS</div>
                <div class="p-4 grid grid-cols-2 md:grid-cols-4 gap-4 text-xs">
                  <div>
                    <span class="text-muted-foreground block font-medium">Request ID:</span>
                    <span class="font-mono font-bold text-foreground">{{ request()?.requestId }}</span>
                  </div>
                  <div>
                    <span class="text-muted-foreground block font-medium">Waste Category:</span>
                    <span class="font-bold text-foreground">{{ request()?.category }}</span>
                  </div>
                  <div>
                    <span class="text-muted-foreground block font-medium">Sub Category:</span>
                    <span class="font-bold text-foreground">{{ request()?.subCategory || 'None' }}</span>
                  </div>
                  <div>
                    <span class="text-muted-foreground block font-medium">Net Quantity:</span>
                    <span class="font-bold text-foreground">{{ request()?.quantity }} {{ request()?.unit === 'KILOGRAMS' ? 'Kg' : (request()?.unit | titlecase) }}</span>
                  </div>
                </div>
              </div>

              <!-- Evidence Preview (if any) -->
              @if (request()?.disposalEvidencePath) {
                <div class="border border-border/80 rounded-xl overflow-hidden pt-2 print:hidden">
                  <div class="bg-muted/40 px-4 py-2 border-b border-border/80 font-bold uppercase tracking-wider text-[10px] text-muted-foreground">4. DISPOSAL EVIDENCE</div>
                  <div class="p-4">
                    <div class="max-w-[200px] border rounded overflow-hidden shadow-sm bg-muted/10">
                      <img [src]="'/api/files/' + request()?.disposalEvidencePath" alt="Disposal Evidence" class="w-full object-cover max-h-48" />
                    </div>
                  </div>
                </div>
              }
            </div>

            <!-- Footer Seal & Actions -->
            <div class="mt-8 border-t border-border/80 pt-6 flex flex-col sm:flex-row justify-between items-center gap-4">
              <div class="text-xs text-muted-foreground leading-normal max-w-sm">
                This document is generated digitally through BioWaste Connect. For authentication verification, contact our compliance dispatch board.
              </div>
              <div class="flex items-center gap-3 print:hidden">
                <button (click)="downloadReport()" class="inline-flex items-center justify-center rounded-lg bg-primary px-5 py-2 text-xs font-semibold text-primary-foreground shadow hover:bg-primary/95 transition-colors">
                  <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" class="h-3.5 w-3.5 mr-2"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/></svg>
                  Export PDF
                </button>
              </div>
            </div>
          </div>
        }
      }
    </div>
  `,
  styles: []
})
export class ReportDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private requestService = inject(RequestService);
  private toastService = inject(ToastService);

  request = signal<PickupRequestResponse | null>(null);
  isLoading = signal(true);
  errorMessage = signal<string | null>(null);
  isVendor = signal(false);

  ngOnInit(): void {
    this.isVendor.set(this.router.url.includes('/vendor'));
    this.loadReportDetail();
  }

  loadReportDetail(): void {
    this.isLoading.set(true);
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!id) {
      this.router.navigate([this.isVendor() ? '/vendor/reports' : '/user/reports']);
      return;
    }

    const requestDetail$ = this.isVendor()
      ? this.requestService.getVendorRequestDetail(id)
      : this.requestService.getRequestDetail(id);

    requestDetail$.subscribe({
      next: (res) => {
        this.isLoading.set(false);
        if (res.success && res.data) {
          this.request.set(res.data);
        } else {
          this.errorMessage.set(res.message || 'Failed to load report.');
        }
      },
      error: (err) => {
        this.isLoading.set(false);
        this.errorMessage.set(err.error?.message || 'Error occurred while loading report details.');
      }
    });
  }

  downloadReport(): void {
    const req = this.request();
    if (!req) return;

    this.toastService.info('Downloading certificate PDF...');
    const download$ = this.isVendor()
      ? this.requestService.downloadVendorReport(req.id)
      : this.requestService.downloadUserReport(req.id);

    download$.subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `safe_disposal_certificate_${req.requestId}.pdf`;
        a.click();
        window.URL.revokeObjectURL(url);
        this.toastService.success('Certificate downloaded successfully!');
      },
      error: () => {
        this.toastService.error('Disposal report PDF download failed.');
      }
    });
  }
}
