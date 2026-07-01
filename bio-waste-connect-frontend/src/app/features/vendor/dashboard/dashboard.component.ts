import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { DashboardService } from '../../../core/services/dashboard.service';
import { ProfileService } from '../../../core/services/profile.service';
import { AuthService } from '../../../core/services/auth.service';
import { VendorKpiResponse, VendorAnalyticsResponse } from '../../../core/models/api.models';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration, ChartOptions, ChartType } from 'chart.js';

@Component({
  selector: 'app-vendor-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, BaseChartDirective],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class VendorDashboardComponent implements OnInit {
  private dashboardService = inject(DashboardService);
  private profileService = inject(ProfileService);
  authService = inject(AuthService);
  private router = inject(Router);

  // Gating state
  isSubscribed = signal<boolean>(true);
  subscriptionStatus = signal<string>('ACTIVE');

  // Metrics
  kpis = signal<VendorKpiResponse | null>(null);
  analytics = signal<VendorAnalyticsResponse | null>(null);
  isLoading = signal(true);

  // Common Chart Options
  private baseChartOptions: ChartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        position: 'bottom',
        labels: { color: '#3d5a4c', font: { family: "'DM Sans', sans-serif", size: 12 } }
      },
      tooltip: {
        backgroundColor: 'rgba(10, 22, 16, 0.85)',
        titleFont: { family: "'DM Sans', sans-serif", size: 13 },
        bodyFont: { family: "'DM Sans', sans-serif", size: 12 },
        padding: 10, cornerRadius: 8, displayColors: true
      }
    }
  };

  // Earnings Trend
  earningsTrendChartData = computed<any>(() => {
    const data = this.analytics()?.earningsTrend;
    if (!data) return { labels: [], datasets: [] };
    return {
      labels: data.map(d => d.label),
      datasets: [{
        label: 'Earnings (₹)',
        data: data.map(d => d.value),
        backgroundColor: 'hsla(174, 62%, 38%, 0.8)',
        borderRadius: 6,
        barPercentage: 0.6
      }]
    };
  });

  earningsTrendChartOptions: any = {
    ...this.baseChartOptions,
    scales: {
      y: { beginAtZero: true, grid: { color: 'rgba(0,100,60,0.06)' }, ticks: { color: '#7a9a89' } },
      x: { grid: { display: false }, ticks: { color: '#7a9a89' } }
    }
  };

  // Quantity by Category
  quantityCategoryChartData = computed<any>(() => {
    const data = this.analytics()?.quantityByCategory;
    if (!data) return { labels: [], datasets: [] };
    return {
      labels: Object.keys(data),
      datasets: [{
        data: Object.values(data),
        backgroundColor: [
          'hsl(142, 68%, 38%)', 'hsl(174, 62%, 38%)', 'hsl(42, 90%, 55%)', 'hsl(207, 70%, 45%)', 'hsl(350, 70%, 42%)'
        ],
        borderWidth: 0,
        hoverOffset: 4
      }]
    };
  });

  quantityCategoryChartOptions: any = {
    ...this.baseChartOptions,
    cutout: '70%'
  };

  // Cycle Time Trend
  cycleTimeChartData = computed<any>(() => {
    const data = this.analytics()?.cycleTime;
    if (!data) return { labels: [], datasets: [] };
    return {
      labels: data.map(d => d.label),
      datasets: [{
        label: 'Avg Cycle Time (Days)',
        data: data.map(d => d.value),
        backgroundColor: 'hsla(42, 90%, 55%, 0.8)',
        borderRadius: 6,
        barPercentage: 0.6
      }]
    };
  });

  ngOnInit(): void {
    this.checkGating();
  }

  checkGating(): void {
    this.isLoading.set(true);
    this.profileService.getSubscriptionStatus().subscribe({
      next: (res) => {
        if (res.success && res.data) {
          this.subscriptionStatus.set(res.data.status);
          if (res.data.status !== 'ACTIVE') {
            this.isSubscribed.set(false);
            this.isLoading.set(false);
          } else {
            this.isSubscribed.set(true);
            this.loadDashboardData();
          }
        } else {
          this.isSubscribed.set(false);
          this.isLoading.set(false);
        }
      },
      error: () => {
        this.isSubscribed.set(false);
        this.isLoading.set(false);
      }
    });
  }

  loadDashboardData(): void {
    this.dashboardService.getVendorKpis().subscribe({
      next: (kpiRes) => {
        if (kpiRes.success) {
          this.kpis.set(kpiRes.data);
        }
        
        this.dashboardService.getVendorAnalytics().subscribe({
          next: (analyticsRes) => {
            if (analyticsRes.success) {
              this.analytics.set(analyticsRes.data);
            }
            this.isLoading.set(false);
          },
          error: () => this.isLoading.set(false)
        });
      },
      error: () => this.isLoading.set(false)
    });
  }

  getMaxValue(data: { label: string; value: number }[]): number {
    return Math.max(...data.map(d => d.value), 1);
  }
}
