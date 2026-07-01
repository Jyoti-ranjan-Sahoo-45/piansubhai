import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiResponse, UserKpiResponse, UserAnalyticsResponse, VendorKpiResponse, VendorAnalyticsResponse } from '../models/api.models';

@Injectable({
  providedIn: 'root'
})
export class DashboardService {
  private http = inject(HttpClient);

  getUserKpis(): Observable<ApiResponse<UserKpiResponse>> {
    return this.http.get<ApiResponse<UserKpiResponse>>('/api/dashboard/user/kpis');
  }

  getUserAnalytics(): Observable<ApiResponse<UserAnalyticsResponse>> {
    return this.http.get<ApiResponse<UserAnalyticsResponse>>('/api/dashboard/user/analytics');
  }

  getVendorKpis(): Observable<ApiResponse<VendorKpiResponse>> {
    return this.http.get<ApiResponse<VendorKpiResponse>>('/api/dashboard/vendor/kpis');
  }

  getVendorAnalytics(): Observable<ApiResponse<VendorAnalyticsResponse>> {
    return this.http.get<ApiResponse<VendorAnalyticsResponse>>('/api/dashboard/vendor/analytics');
  }
}
