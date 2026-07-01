import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiResponse, UserProfileResponse, VendorProfileResponse } from '../models/api.models';

@Injectable({
  providedIn: 'root'
})
export class AdminService {
  private http = inject(HttpClient);

  getDashboardStats(): Observable<ApiResponse<any>> {
    return this.http.get<ApiResponse<any>>('/api/admin/dashboard/stats');
  }

  getDashboardCharts(): Observable<ApiResponse<any>> {
    return this.http.get<ApiResponse<any>>('/api/admin/dashboard/charts');
  }

  getAllUsers(): Observable<ApiResponse<UserProfileResponse[]>> {
    return this.http.get<ApiResponse<UserProfileResponse[]>>('/api/admin/users');
  }

  toggleUserActive(id: number): Observable<ApiResponse<void>> {
    return this.http.put<ApiResponse<void>>(`/api/admin/users/${id}/toggle-active`, {});
  }

  deleteUser(id: number): Observable<ApiResponse<void>> {
    return this.http.delete<ApiResponse<void>>(`/api/admin/users/${id}`);
  }

  getAllVendors(): Observable<ApiResponse<VendorProfileResponse[]>> {
    return this.http.get<ApiResponse<VendorProfileResponse[]>>('/api/admin/vendors');
  }

  toggleVendorActive(id: number): Observable<ApiResponse<void>> {
    return this.http.put<ApiResponse<void>>(`/api/admin/vendors/${id}/toggle-active`, {});
  }

  deleteVendor(id: number): Observable<ApiResponse<void>> {
    return this.http.delete<ApiResponse<void>>(`/api/admin/vendors/${id}`);
  }

  getPendingPayments(): Observable<ApiResponse<any[]>> {
    return this.http.get<ApiResponse<any[]>>('/api/admin/payments/pending');
  }

  verifyPayment(paymentId: number, adminRemarks: string): Observable<ApiResponse<void>> {
    return this.http.put<ApiResponse<void>>('/api/admin/payments/verify', { paymentId, adminRemarks });
  }

  rejectPayment(paymentId: number, adminRemarks: string): Observable<ApiResponse<void>> {
    return this.http.put<ApiResponse<void>>('/api/admin/payments/reject', { paymentId, adminRemarks });
  }

  getPendingSubscriptions(): Observable<ApiResponse<any[]>> {
    return this.http.get<ApiResponse<any[]>>('/api/admin/subscriptions/pending');
  }

  activateSubscription(subscriptionId: number): Observable<ApiResponse<void>> {
    return this.http.put<ApiResponse<void>>('/api/admin/subscriptions/activate', { subscriptionId });
  }

  getAllRequests(): Observable<ApiResponse<any[]>> {
    return this.http.get<ApiResponse<any[]>>('/api/admin/requests');
  }

  getAllSubscriptions(): Observable<ApiResponse<any[]>> {
    return this.http.get<ApiResponse<any[]>>('/api/admin/subscriptions');
  }

  getAuditLogs(): Observable<ApiResponse<any[]>> {
    return this.http.get<ApiResponse<any[]>>('/api/admin/audit-logs');
  }

  getUserById(id: number): Observable<ApiResponse<UserProfileResponse>> {
    return this.http.get<ApiResponse<UserProfileResponse>>(`/api/admin/users/${id}`);
  }

  downloadUserPdf(id: number): Observable<Blob> {
    return this.http.get(`/api/admin/users/${id}/download`, { responseType: 'blob' });
  }

  getVendorById(id: number): Observable<ApiResponse<VendorProfileResponse>> {
    return this.http.get<ApiResponse<VendorProfileResponse>>(`/api/admin/vendors/${id}`);
  }

  downloadVendorPdf(id: number): Observable<Blob> {
    return this.http.get(`/api/admin/vendors/${id}/download`, { responseType: 'blob' });
  }

  getRequestById(id: number): Observable<ApiResponse<any>> {
    return this.http.get<ApiResponse<any>>(`/api/admin/requests/${id}`);
  }

  downloadRequestPdf(id: number): Observable<Blob> {
    return this.http.get(`/api/admin/requests/${id}/download`, { responseType: 'blob' });
  }

  getSubscriptionById(id: number): Observable<ApiResponse<any>> {
    return this.http.get<ApiResponse<any>>(`/api/admin/subscriptions/${id}`);
  }

  downloadSubscriptionPdf(id: number): Observable<Blob> {
    return this.http.get(`/api/admin/subscriptions/${id}/download`, { responseType: 'blob' });
  }
}
