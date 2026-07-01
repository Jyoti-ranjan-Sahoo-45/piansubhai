import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiResponse, PickupRequestResponse, PagedResponse } from '../models/api.models';

@Injectable({
  providedIn: 'root'
})
export class RequestService {
  private http = inject(HttpClient);

  // --- User Requests ---
  getUserRequests(filters: any): Observable<ApiResponse<PagedResponse<PickupRequestResponse>>> {
    const params = this.buildParams(filters);
    return this.http.get<ApiResponse<PagedResponse<PickupRequestResponse>>>('/api/users/requests', { params });
  }

  createRequest(request: any): Observable<ApiResponse<PickupRequestResponse>> {
    return this.http.post<ApiResponse<PickupRequestResponse>>('/api/users/requests', request);
  }

  getRequestDetail(id: number): Observable<ApiResponse<PickupRequestResponse>> {
    return this.http.get<ApiResponse<PickupRequestResponse>>(`/api/users/requests/${id}`);
  }

  acceptQuote(id: number): Observable<ApiResponse<PickupRequestResponse>> {
    return this.http.post<ApiResponse<PickupRequestResponse>>(`/api/users/requests/${id}/accept-quote`, {});
  }

  submitPayment(id: number, transactionRef: string, screenshot: File): Observable<ApiResponse<void>> {
    const formData = new FormData();
    formData.append('transactionRef', transactionRef);
    formData.append('screenshot', screenshot);
    return this.http.post<ApiResponse<void>>(`/api/users/requests/${id}/submit-payment`, formData);
  }

  confirmPickup(id: number): Observable<ApiResponse<PickupRequestResponse>> {
    return this.http.post<ApiResponse<PickupRequestResponse>>(`/api/users/requests/${id}/confirm-pickup`, {});
  }

  downloadUserReport(id: number): Observable<Blob> {
    return this.http.get(`/api/users/requests/${id}/report`, { responseType: 'blob' });
  }

  // --- Vendor Requests ---
  getVendorRequests(filters: any): Observable<ApiResponse<PagedResponse<PickupRequestResponse>>> {
    const params = this.buildParams(filters);
    return this.http.get<ApiResponse<PagedResponse<PickupRequestResponse>>>('/api/vendors/requests', { params });
  }

  getVendorRequestDetail(id: number): Observable<ApiResponse<PickupRequestResponse>> {
    return this.http.get<ApiResponse<PickupRequestResponse>>(`/api/vendors/requests/${id}`);
  }

  acceptRequest(id: number, pickupCost: number, disposalMethod: string): Observable<ApiResponse<PickupRequestResponse>> {
    return this.http.post<ApiResponse<PickupRequestResponse>>(`/api/vendors/requests/${id}/accept`, { pickupCost, disposalMethod });
  }

  rejectRequest(id: number, remarks: string): Observable<ApiResponse<PickupRequestResponse>> {
    return this.http.post<ApiResponse<PickupRequestResponse>>(`/api/vendors/requests/${id}/reject`, { remarks });
  }

  completePickup(id: number): Observable<ApiResponse<PickupRequestResponse>> {
    return this.http.post<ApiResponse<PickupRequestResponse>>(`/api/vendors/requests/${id}/complete-pickup`, {});
  }

  disposeRequest(id: number, disposalFacility: string, disposalDate: string): Observable<ApiResponse<PickupRequestResponse>> {
    return this.http.post<ApiResponse<PickupRequestResponse>>(`/api/vendors/requests/${id}/dispose`, { disposalFacility, disposalDate });
  }

  uploadDisposalEvidence(id: number, file: File): Observable<ApiResponse<void>> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<ApiResponse<void>>(`/api/vendors/requests/${id}/dispose-evidence`, formData);
  }

  downloadVendorReport(id: number): Observable<Blob> {
    return this.http.get(`/api/vendors/requests/${id}/report`, { responseType: 'blob' });
  }

  downloadVendorRequestPdf(id: number): Observable<Blob> {
    return this.http.get(`/api/vendors/requests/${id}/details-pdf`, { responseType: 'blob' });
  }

  downloadUserRequestPdf(id: number): Observable<Blob> {
    return this.http.get(`/api/users/requests/${id}/details-pdf`, { responseType: 'blob' });
  }

  // --- Shared Param Builder ---
  private buildParams(filters: any): HttpParams {
    let params = new HttpParams();
    if (!filters) return params;

    Object.keys(filters).forEach(key => {
      const val = filters[key];
      if (val !== undefined && val !== null && val !== '') {
        params = params.set(key, val.toString());
      }
    });

    return params;
  }
}
