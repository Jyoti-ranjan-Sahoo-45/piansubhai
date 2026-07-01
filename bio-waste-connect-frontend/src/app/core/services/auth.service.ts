import { Injectable, signal, computed, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { ApiResponse, AuthResponse } from '../models/api.models';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);

  // Core Authentication Signal
  currentUser = signal<AuthResponse | null>(null);

  // Helper selectors
  isAuthenticated = computed(() => this.currentUser() !== null);
  userRole = computed(() => this.currentUser()?.role || null);
  userName = computed(() => this.currentUser()?.name || '');

  constructor() {
    this.loadSession();
  }

  private loadSession(): void {
    const savedSession = localStorage.getItem('bwc_session');
    if (savedSession) {
      try {
        const sessionData: AuthResponse = JSON.parse(savedSession);
        // Basic check to see if the session contains required fields
        if (sessionData && sessionData.token && sessionData.role) {
          this.currentUser.set(sessionData);
        } else {
          this.clearSession();
        }
      } catch (e) {
        this.clearSession();
      }
    }
  }

  private clearSession(): void {
    localStorage.removeItem('bwc_session');
    this.currentUser.set(null);
  }

  login(credentials: any): Observable<ApiResponse<AuthResponse>> {
    return this.http.post<ApiResponse<AuthResponse>>('/api/auth/login', credentials).pipe(
      tap(res => {
        if (res.success && res.data) {
          localStorage.setItem('bwc_session', JSON.stringify(res.data));
          this.currentUser.set(res.data);
        }
      })
    );
  }

  registerUser(details: any): Observable<ApiResponse<AuthResponse>> {
    return this.http.post<ApiResponse<AuthResponse>>('/api/auth/register/user', details).pipe(
      tap(res => {
        if (res.success && res.data) {
          localStorage.setItem('bwc_session', JSON.stringify(res.data));
          this.currentUser.set(res.data);
        }
      })
    );
  }

  registerVendor(details: any): Observable<ApiResponse<AuthResponse>> {
    return this.http.post<ApiResponse<AuthResponse>>('/api/auth/register/vendor', details).pipe(
      tap(res => {
        if (res.success && res.data) {
          localStorage.setItem('bwc_session', JSON.stringify(res.data));
          this.currentUser.set(res.data);
        }
      })
    );
  }

  logout(): void {
    this.clearSession();
    this.router.navigate(['/login']);
  }

  getToken(): string | null {
    return this.currentUser()?.token || null;
  }
}
