import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { RequestService } from '../../../core/services/request.service';
import { ToastService } from '../../../core/services/toast.service';
import { PickupRequestResponse } from '../../../core/models/api.models';

@Component({
  selector: 'app-vendor-request-detail',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './request-detail.component.html',
  styleUrls: ['./request-detail.component.css']
})
export class VendorRequestDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private requestService = inject(RequestService);
  private toastService = inject(ToastService);

  // States
  request = signal<PickupRequestResponse | null>(null);
  isLoading = signal(true);
  isSubmitting = signal(false);
  errorMessage = signal<string | null>(null);
  successMessage = signal<string | null>(null);

  clientLocation = computed(() => {
    const loc = this.request()?.pickupLocation;
    if (!loc) return 'Bhubaneswar';
    const parts = loc.split(',');
    return parts.length > 1 ? parts[1].trim() : parts[0].trim();
  });

  // Bidding Form
  pickupCost: number | null = null;
  disposalMethod = 'Recycling';
  rejectRemarks = '';
  showRejectForm = signal(false);

  // Disposal Form
  disposalFacility = '';
  disposalDate = '';
  disposalEvidence: File | null = null;
  evidencePreviewUrl: string | null = null;
  isUploadingEvidence = signal(false);

  ngOnInit(): void {
    this.loadRequestDetail();
  }

  loadRequestDetail(): void {
    this.isLoading.set(true);
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!id) {
      this.router.navigate(['/vendor/requests']);
      return;
    }

    this.requestService.getVendorRequestDetail(id).subscribe({
      next: (res) => {
        this.isLoading.set(false);
        if (res.success) {
          this.request.set(res.data);
        }
      },
      error: () => this.isLoading.set(false)
    });
  }

  submitQuote(): void {
    const req = this.request();
    if (!req || !this.pickupCost || !this.disposalMethod) {
      this.errorMessage.set('Please specify collection quote amount and planned disposal method.');
      return;
    }

    this.isSubmitting.set(true);
    this.errorMessage.set(null);

    this.requestService.acceptRequest(req.id, this.pickupCost, this.disposalMethod).subscribe({
      next: (res) => {
        this.isSubmitting.set(false);
        if (res.success) {
          this.toastService.success('Quote submitted successfully!');
          this.successMessage.set('Quote provided successfully!');
          this.loadRequestDetail();
        } else {
          this.errorMessage.set(res.message);
        }
      },
      error: (err) => {
        this.isSubmitting.set(false);
        this.errorMessage.set(err.error?.message || 'Failed to submit quote.');
      }
    });
  }

  submitReject(): void {
    const req = this.request();
    if (!req || !this.rejectRemarks) {
      this.errorMessage.set('Please provide a reason for rejecting the request.');
      return;
    }

    this.isSubmitting.set(true);
    this.errorMessage.set(null);

    this.requestService.rejectRequest(req.id, this.rejectRemarks).subscribe({
      next: (res) => {
        this.isSubmitting.set(false);
        if (res.success) {
          this.toastService.success('Request rejected successfully.');
          this.successMessage.set('Request rejected successfully.');
          this.showRejectForm.set(false);
          this.loadRequestDetail();
        } else {
          this.errorMessage.set(res.message);
        }
      },
      error: (err) => {
        this.isSubmitting.set(false);
        this.errorMessage.set(err.error?.message || 'Rejection failed.');
      }
    });
  }

  markCollected(): void {
    const req = this.request();
    if (!req) return;

    this.isSubmitting.set(true);
    this.errorMessage.set(null);

    this.requestService.completePickup(req.id).subscribe({
      next: (res) => {
        this.isSubmitting.set(false);
        if (res.success) {
          this.toastService.success('Collection completed successfully!');
          this.successMessage.set('Collection completed! Awaiting client confirmation.');
          this.loadRequestDetail();
        } else {
          this.errorMessage.set(res.message);
        }
      },
      error: (err) => {
        this.isSubmitting.set(false);
        this.errorMessage.set(err.error?.message || 'Failed to complete collection.');
      }
    });
  }

  onEvidenceSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      this.disposalEvidence = file;
      const reader = new FileReader();
      reader.onload = () => {
        this.evidencePreviewUrl = reader.result as string;
      };
      reader.readAsDataURL(file);
    }
  }

  submitDisposalDetails(): void {
    const req = this.request();
    if (!req || !this.disposalFacility || !this.disposalDate) {
      this.errorMessage.set('Please fill in disposal facility and date.');
      return;
    }

    this.isSubmitting.set(true);
    this.errorMessage.set(null);

    const proceedToDispose = () => {
      this.requestService.disposeRequest(req.id, this.disposalFacility, this.disposalDate).subscribe({
        next: (disposeRes) => {
          this.isSubmitting.set(false);
          if (disposeRes.success) {
            this.toastService.success('Waste marked as Disposed Off. Certificate generated.');
            this.successMessage.set('Waste marked as Disposed Off. Disposal certificate PDF generated.');
            this.loadRequestDetail();
          } else {
            this.errorMessage.set(disposeRes.message);
          }
        },
        error: (err) => {
          this.isSubmitting.set(false);
          this.errorMessage.set(err.error?.message || 'Disposal recording failed.');
        }
      });
    };

    if (this.disposalEvidence) {
      this.isUploadingEvidence.set(true);
      this.requestService.uploadDisposalEvidence(req.id, this.disposalEvidence).subscribe({
        next: (res) => {
          this.isUploadingEvidence.set(false);
          proceedToDispose();
        },
        error: (err) => {
          this.isSubmitting.set(false);
          this.isUploadingEvidence.set(false);
          this.errorMessage.set(err.error?.message || 'Evidence file upload failed.');
        }
      });
    } else {
      proceedToDispose();
    }
  }

  downloadReport(): void {
    const req = this.request();
    if (!req) return;

    this.toastService.info('Downloading certificate...');
    this.requestService.downloadVendorReport(req.id).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `disposal_report_${req.requestId}.pdf`;
        a.click();
        window.URL.revokeObjectURL(url);
        this.toastService.success('Certificate downloaded successfully!');
      },
      error: () => {
        this.toastService.error('Disposal report PDF download failed.');
        this.errorMessage.set('Disposal report PDF download failed.');
      }
    });
  }

  statusLabel(status: string | undefined | null): string {
    if (!status) return '';
    const map: Record<string, string> = {
      'AWAITING_USER_APPROVAL': 'Awaiting Quotation Approval',
      'AWAITING_PAYMENT': 'Awaiting Payment',
      'USER_CONFIRMATION_PENDING': 'Awaiting Client Confirmation',
      'PICKUP_IN_PROGRESS': 'Pickup In Progress',
      'PICKUP_COMPLETED': 'Pickup Completed',
      'DISPOSED_OFF': 'Disposed Off'
    };
    return map[status] || status.replaceAll('_', ' ');
  }

  isStageCompleted(stage: number): boolean {
    const status = this.request()?.status;
    if (!status) return false;
    
    const sequence = [
      ['SUBMITTED', 'VENDOR_REVIEW'],
      ['ACCEPTED', 'QUOTE_SUBMITTED', 'AWAITING_USER_APPROVAL'],
      ['AWAITING_PAYMENT'],
      ['PAID', 'SCHEDULED'],
      ['PICKUP_IN_PROGRESS', 'PICKUP_COMPLETED'],
      ['USER_CONFIRMATION_PENDING', 'CONFIRMED'],
      ['DISPOSED_OFF', 'CLOSED']
    ];

    const currentGroupIdx = sequence.findIndex(group => group.includes(status));
    if (currentGroupIdx === -1) {
      if (status === 'REJECTED') return false;
      return false;
    }
    
    return currentGroupIdx >= stage;
  }

  isStageActive(stage: number): boolean {
    const status = this.request()?.status;
    if (!status) return false;
    
    const sequence = [
      ['SUBMITTED', 'VENDOR_REVIEW'],
      ['ACCEPTED', 'QUOTE_SUBMITTED', 'AWAITING_USER_APPROVAL'],
      ['AWAITING_PAYMENT'],
      ['PAID', 'SCHEDULED'],
      ['PICKUP_IN_PROGRESS', 'PICKUP_COMPLETED'],
      ['USER_CONFIRMATION_PENDING', 'CONFIRMED'],
      ['DISPOSED_OFF', 'CLOSED']
    ];

    return sequence[stage - 1]?.includes(status) || false;
  }
}
