import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProfileService, SubscriptionStatusDetails } from '../../../core/services/profile.service';
import { ToastService } from '../../../core/services/toast.service';

interface PlanDef {
  name: string;
  monthly: number;
  yearly: number;
  features: string[];
  popular?: boolean;
}

@Component({
  selector: 'app-vendor-subscription',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './subscription.component.html',
  styleUrls: ['./subscription.component.css']
})
export class VendorSubscriptionComponent implements OnInit {
  private profileService = inject(ProfileService);
  private toastService = inject(ToastService);

  // Bank details displayed in the payment modal
  readonly bank = {
    accountName: 'BioWaste Connect Pvt. Ltd.',
    accountNumber: '1234567890',
    ifsc: 'UTIB0000123',
    bankName: 'Axis Bank',
    upi: 'biowaste.pay@upi'
  };

  readonly plans: PlanDef[] = [
    { name: 'Starter', monthly: 1499, yearly: 14990, features: ['Up to 50 requests/month', 'Basic analytics', 'Email support'] },
    { name: 'Professional', monthly: 4999, yearly: 49990, popular: true, features: ['Up to 500 requests/month', 'Advanced analytics', 'Priority support', 'Compliance reports'] },
    { name: 'Enterprise', monthly: 14999, yearly: 149990, features: ['Unlimited requests', 'Custom integrations', 'Dedicated CSM', 'Multi-region support'] }
  ];

  // States
  status = signal<string>('EXPIRED');
  expiry = signal<string | null>(null);
  cycleStart = signal<string | null>(null);
  cycleEnd = signal<string | null>(null);
  currentPlan = signal<string>('Professional');
  isLoading = signal(true);
  isSubmitting = signal(false);
  errorMessage = signal<string | null>(null);

  // Pending approval state (Bug 15)
  pendingApproval = signal(false);
  pendingPlan = signal<string>('');
  pendingAmount = signal<number>(0);
  pendingSince = signal<string | null>(null);

  // Billing cycle toggle
  isYearly = signal(false);

  // Modal state (Bug 14)
  showModal = signal(false);
  modalPlan = signal<PlanDef | null>(null);

  // Form
  transactionRef = '';
  screenshot: File | null = null;
  previewUrl: string | null = null;

  modalAmount = computed(() => {
    const p = this.modalPlan();
    if (!p) return 0;
    return this.isYearly() ? p.yearly : p.monthly;
  });

  modalCycleLabel = computed(() => this.isYearly() ? '1 Year (12 months)' : '1 Month');

  ngOnInit(): void {
    this.checkSubscription();
  }

  checkSubscription(): void {
    this.isLoading.set(true);
    this.profileService.getSubscriptionStatus().subscribe({
      next: (res) => {
        this.isLoading.set(false);
        if (res.success && res.data) {
          const d: SubscriptionStatusDetails = res.data;
          this.status.set(d.status);
          this.expiry.set(d.expiry);
          this.cycleStart.set(d.cycleStart ?? null);
          this.cycleEnd.set(d.cycleEnd ?? (d.expiry ?? null));
          if (d.planName) this.currentPlan.set(d.planName);

          this.pendingApproval.set(!!d.pendingApproval);
          this.pendingPlan.set(d.pendingPlan ?? '');
          this.pendingAmount.set(d.pendingAmount ?? 0);
          this.pendingSince.set(d.pendingSince ?? null);
        }
      },
      error: () => this.isLoading.set(false)
    });
  }

  toggleBilling(yearly: boolean): void {
    this.isYearly.set(yearly);
  }

  /** Opens the renew/switch modal for the chosen plan (Bug 14). */
  openPlanModal(planName: string): void {
    const plan = this.plans.find(p => p.name === planName);
    if (!plan) return;
    this.modalPlan.set(plan);
    this.transactionRef = '';
    this.screenshot = null;
    this.previewUrl = null;
    this.errorMessage.set(null);
    this.showModal.set(true);
  }

  closeModal(): void {
    this.showModal.set(false);
    this.modalPlan.set(null);
  }

  onFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      this.screenshot = file;
      const reader = new FileReader();
      reader.onload = () => {
        this.previewUrl = reader.result as string;
      };
      reader.readAsDataURL(file);
    }
  }

  submitPayment(): void {
    const plan = this.modalPlan();
    if (!plan) return;
    if (!this.transactionRef.trim()) {
      this.errorMessage.set('Please enter the bank transaction reference / UTR number.');
      return;
    }
    if (!this.screenshot) {
      this.errorMessage.set('Please upload the bank receipt / transaction screenshot.');
      return;
    }

    this.isSubmitting.set(true);
    this.errorMessage.set(null);

    this.profileService.initiateSubscription(this.screenshot, {
      planName: plan.name,
      amount: this.modalAmount(),
      billingCycle: this.isYearly() ? 'yearly' : 'monthly',
      transactionRef: this.transactionRef.trim()
    }).subscribe({
      next: (res) => {
        this.isSubmitting.set(false);
        if (res.success) {
          this.toastService.success('Payment proof submitted. Awaiting admin approval.');
          this.closeModal();
          this.checkSubscription();
        } else {
          this.errorMessage.set(res.message);
        }
      },
      error: (err) => {
        this.isSubmitting.set(false);
        this.errorMessage.set(err.error?.message || 'Failed to submit payment.');
      }
    });
  }
}
