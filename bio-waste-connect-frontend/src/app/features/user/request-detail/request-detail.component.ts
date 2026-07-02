import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { RequestService } from '../../../core/services/request.service';
import { MasterDataService } from '../../../core/services/master-data.service';
import { ToastService } from '../../../core/services/toast.service';
import { PickupRequestResponse, VendorSelectResponse } from '../../../core/models/api.models';

const DUMMY_REQUEST: PickupRequestResponse = {
  id: 9999,
  requestId: 'REQ-DUMMY-88',
  userName: 'Apollo Hospital',
  vendorName: 'EcoCycle Disposal',
  category: 'Biomedical Waste',
  customCategory: '',
  subCategory: 'Pathological Waste',
  quantity: 120,
  unit: 'KILOGRAMS',
  pickupLocation: 'Apollo Hospital Pvt Ltd, Mumbai, Maharashtra - 400001',
  pickupDate: '2026-06-29',
  pickupTime: '10:00',
  status: 'AWAITING_PAYMENT',
  vendorCost: 4500,
  platformFee: 225,
  totalAmount: 4725,
  paymentStatus: 'PENDING',
  disposalMethod: 'Autoclaving',
  disposalFacility: 'EcoCycle Waste Treatment Hub',
  disposalDate: '',
  hazardous: true,
  contactPerson: 'Apollo Hospital Representative',
  alternateContact: '9999999999',
  specialInstructions: 'Handle with biohazard care',
  remarks: 'Urgent clearance needed',
  wasteImages: ['https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=500'],
  createdAt: '2026-06-27T10:00:00',
  updatedAt: '2026-06-27T10:30:00'
};

@Component({
  selector: 'app-request-detail',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './request-detail.component.html',
  styleUrls: ['./request-detail.component.css']
})
export class RequestDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private requestService = inject(RequestService);
  private masterDataService = inject(MasterDataService);
  private toastService = inject(ToastService);

  // States
  request = signal<PickupRequestResponse | null>(null);
  vendorDetails = signal<VendorSelectResponse | null>(null);
  isLoading = signal(true);
  isSubmitting = signal(false);
  errorMessage = signal<string | null>(null);
  successMessage = signal<string | null>(null);

  // Payment upload state
  acceptedQuote = signal(false);
  transactionRef = '';
  paymentScreenshot: File | null = null;
  screenshotPreviewUrl: string | null = null;

  ngOnInit(): void {
    this.loadRequestDetail();
  }

  loadRequestDetail(): void {
    this.isLoading.set(true);
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!id) {
      this.router.navigate(['/user/requests']);
      return;
    }

    if (id === 9999) {
      // Simulate dummy data
      setTimeout(() => {
        this.isLoading.set(false);
        this.request.set(DUMMY_REQUEST);
        this.acceptedQuote.set(true);
        this.loadMatchingVendorDetails('EcoCycle Disposal');
      }, 500);
      return;
    }

    this.requestService.getRequestDetail(id).subscribe({
      next: (res) => {
        this.isLoading.set(false);
        if (res.success && res.data) {
          this.request.set(res.data);
          // Once the user has approved the quote the request moves to
          // AWAITING_PAYMENT — surface the payment upload form for that state.
          if (res.data.status === 'AWAITING_PAYMENT' && res.data.paymentStatus === 'PENDING') {
            this.acceptedQuote.set(true);
          }
          if (res.data.vendorName) {
            this.loadMatchingVendorDetails(res.data.vendorName);
          }
        }
      },
      error: () => this.isLoading.set(false)
    });
  }

  loadMatchingVendorDetails(vendorName: string): void {
    this.masterDataService.getAvailableVendors().subscribe({
      next: (res) => {
        if (res.success && res.data) {
          const match = res.data.find(v => v.name.toLowerCase() === vendorName.toLowerCase());
          if (match) {
            this.vendorDetails.set(match);
          }
        }
      }
    });
  }

  handleAcceptQuote(): void {
    const req = this.request();
    if (!req) return;

    this.isSubmitting.set(true);
    this.errorMessage.set(null);

    this.requestService.acceptQuote(req.id).subscribe({
      next: (res) => {
        this.isSubmitting.set(false);
        if (res.success) {
          this.acceptedQuote.set(true);
          this.toastService.success('Quote accepted successfully!');
          this.successMessage.set('Quote accepted. Please upload the transaction details below to verify payment.');
          this.loadRequestDetail();
        } else {
          this.errorMessage.set(res.message);
        }
      },
      error: (err) => {
        this.isSubmitting.set(false);
        this.errorMessage.set(err.error?.message || 'Failed to accept quote.');
      }
    });
  }

  onScreenshotSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      this.paymentScreenshot = file;
      const reader = new FileReader();
      reader.onload = () => {
        this.screenshotPreviewUrl = reader.result as string;
      };
      reader.readAsDataURL(file);
    }
  }

  handlePaymentSubmit(): void {
    const req = this.request();
    if (!req || !this.transactionRef || (!this.paymentScreenshot && req.id !== 9999)) {
      this.errorMessage.set('Please fill in transaction reference and upload payment receipt.');
      return;
    }

    this.isSubmitting.set(true);
    this.errorMessage.set(null);
    this.successMessage.set(null);

    if (req.id === 9999) {
      // Simulate successful payment submission for dummy requests
      setTimeout(() => {
        this.isSubmitting.set(false);
        this.acceptedQuote.set(false);
        this.toastService.success('Payment receipt uploaded successfully!');
        this.successMessage.set('Payment receipt uploaded successfully! Waiting admin validation (simulated).');
        this.request.update(r => r ? { 
          ...r, 
          status: 'PAID', 
          paymentStatus: 'PAID' 
        } : null);
      }, 1000);
      return;
    }

    this.requestService.submitPayment(req.id, this.transactionRef, this.paymentScreenshot!).subscribe({
      next: (res) => {
        this.isSubmitting.set(false);
        if (res.success) {
          this.toastService.success('Payment receipt uploaded successfully!');
          this.successMessage.set('Payment receipt uploaded successfully! Waiting admin validation.');
          this.acceptedQuote.set(false);
          this.loadRequestDetail();
        } else {
          this.errorMessage.set(res.message);
        }
      },
      error: (err) => {
        this.isSubmitting.set(false);
        this.errorMessage.set(err.error?.message || 'Payment submission failed.');
      }
    });
  }

  handleConfirmPickup(): void {
    const req = this.request();
    if (!req) return;

    this.isSubmitting.set(true);
    this.errorMessage.set(null);
    this.successMessage.set(null);

    this.requestService.confirmPickup(req.id).subscribe({
      next: (res) => {
        this.isSubmitting.set(false);
        if (res.success) {
          this.toastService.success('Pickup verified successfully!');
          this.successMessage.set('Pickup verified successfully!');
          this.loadRequestDetail();
        } else {
          this.errorMessage.set(res.message);
        }
      },
      error: (err) => {
        this.isSubmitting.set(false);
        this.errorMessage.set(err.error?.message || 'Failed to confirm pickup.');
      }
    });
  }

  handleDownloadReport(): void {
    const req = this.request();
    if (!req) return;

    this.toastService.info('Downloading certificate...');
    this.requestService.downloadUserReport(req.id).subscribe({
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
      'USER_CONFIRMATION_PENDING': 'Awaiting Your Confirmation',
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
