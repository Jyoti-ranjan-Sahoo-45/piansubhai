import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiResponse, UserProfileResponse, VendorProfileResponse } from '../models/api.models';

export interface SubscriptionStatusDetails {
  status: string;
  expiry: string | null;
  cycleStart?: string | null;
  cycleEnd?: string | null;
  planName?: string;
  pendingApproval?: boolean;
  pendingPlan?: string;
  pendingAmount?: number;
  pendingSince?: string;
}

@Injectable({
  providedIn: 'root'
})
export class ProfileService {
  private http = inject(HttpClient);

  getUserProfile(): Observable<ApiResponse<UserProfileResponse>> {
    return this.http.get<ApiResponse<UserProfileResponse>>('/api/users/profile');
  }

  getVendorProfile(): Observable<ApiResponse<VendorProfileResponse>> {
    return this.http.get<ApiResponse<VendorProfileResponse>>('/api/vendors/profile');
  }

  getSubscriptionStatus(): Observable<ApiResponse<SubscriptionStatusDetails>> {
    return this.http.get<ApiResponse<SubscriptionStatusDetails>>('/api/vendors/subscription/status');
  }

  initiateSubscription(screenshot: File, details?: { planName?: string; amount?: number; billingCycle?: string; transactionRef?: string }): Observable<ApiResponse<void>> {
    const formData = new FormData();
    formData.append('screenshot', screenshot);
    if (details?.planName) formData.append('planName', details.planName);
    if (details?.amount != null) formData.append('amount', String(details.amount));
    if (details?.billingCycle) formData.append('billingCycle', details.billingCycle);
    if (details?.transactionRef) formData.append('transactionRef', details.transactionRef);
    return this.http.post<ApiResponse<void>>('/api/vendors/subscription/initiate', formData);
  }

  updateVendorProfile(request: { name: string; contact: string; serviceArea: string }): Observable<ApiResponse<VendorProfileResponse>> {
    return this.http.put<ApiResponse<VendorProfileResponse>>('/api/vendors/profile', request);
  }

  updateUserProfile(request: any): Observable<ApiResponse<UserProfileResponse>> {
    return this.http.put<ApiResponse<UserProfileResponse>>('/api/users/profile', request);
  }

  resetDemoData(): Observable<ApiResponse<void>> {
    return this.http.post<ApiResponse<void>>('/api/vendors/reset-data', {});
  }
}
