import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiResponse, City, District, State, WasteCategory, VendorSelectResponse } from '../models/api.models';

@Injectable({
  providedIn: 'root'
})
export class MasterDataService {
  private http = inject(HttpClient);

  getStates(): Observable<ApiResponse<State[]>> {
    return this.http.get<ApiResponse<State[]>>('/api/master/states');
  }

  getDistricts(stateId: number): Observable<ApiResponse<District[]>> {
    const params = new HttpParams().set('stateId', stateId.toString());
    return this.http.get<ApiResponse<District[]>>('/api/master/districts', { params });
  }

  getCities(districtId: number): Observable<ApiResponse<City[]>> {
    const params = new HttpParams().set('districtId', districtId.toString());
    return this.http.get<ApiResponse<City[]>>('/api/master/cities', { params });
  }

  getWasteCategories(): Observable<ApiResponse<WasteCategory[]>> {
    return this.http.get<ApiResponse<WasteCategory[]>>('/api/master/waste-categories');
  }

  getAvailableVendors(stateId?: number, districtId?: number, categoryId?: number): Observable<ApiResponse<VendorSelectResponse[]>> {
    let params = new HttpParams();
    if (stateId) params = params.set('stateId', stateId.toString());
    if (districtId) params = params.set('districtId', districtId.toString());
    if (categoryId) params = params.set('categoryId', categoryId.toString());

    return this.http.get<ApiResponse<VendorSelectResponse[]>>('/api/master/vendors/available', { params });
  }
}
