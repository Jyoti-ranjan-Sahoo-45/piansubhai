import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { DashboardService } from '../../../core/services/dashboard.service';
import { UserKpiResponse, UserAnalyticsResponse } from '../../../core/models/api.models';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration, ChartOptions, ChartType } from 'chart.js';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-user-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, BaseChartDirective],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class UserDashboardComponent implements OnInit {
  private dashboardService = inject(DashboardService);
  authService = inject(AuthService);

  kpis = signal<UserKpiResponse | null>(null);
  analytics = signal<UserAnalyticsResponse | null>(null);
  isLoading = signal(true);

  // Common Chart Options for Eco Glassmorphism
  private baseChartOptions: ChartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        position: 'bottom',
        labels: {
          color: '#3d5a4c',
          font: { family: "'DM Sans', sans-serif", size: 11 }
        }
      },
      tooltip: {
        backgroundColor: 'rgba(10, 22, 16, 0.85)',
        titleFont: { family: "'DM Sans', sans-serif", size: 13 },
        bodyFont: { family: "'DM Sans', sans-serif", size: 12 },
        padding: 10,
        cornerRadius: 8,
        displayColors: true
      }
    }
  };

  // 1. Waste by Category Donut Chart
  wasteCategoryChartData = computed<any>(() => {
    const data = this.analytics()?.wasteByCategory;
    if (!data) return { labels: [], datasets: [] };
    
    return {
      labels: Object.keys(data),
      datasets: [{
        data: Object.values(data),
        backgroundColor: [
          '#14b8a6', // teal
          '#0d9488', // dark teal
          '#f59e0b', // amber
          '#10b981', // emerald
          '#ef4444'  // red
        ],
        borderWidth: 0,
        hoverOffset: 4
      }]
    };
  });

  wasteCategoryChartOptions: any = {
    ...this.baseChartOptions,
    cutout: '75%'
  };

  // 2. Combined Line Chart: Monthly Disposal Trend (Quantity + Spend)
  combinedTrendChartData = computed<any>(() => {
    const qtyData = this.analytics()?.monthlyTrend || [];
    const spendData = this.analytics()?.spendTrend || [];
    
    const labelsSet = new Set<string>();
    qtyData.forEach(d => labelsSet.add(d.label));
    spendData.forEach(d => labelsSet.add(d.label));
    const sortedLabels = Array.from(labelsSet).sort();
    
    const qtyValues = sortedLabels.map(label => {
      const match = qtyData.find(d => d.label === label);
      return match ? match.value : 0;
    });
    
    const spendValues = sortedLabels.map(label => {
      const match = spendData.find(d => d.label === label);
      return match ? match.value : 0;
    });

    const displayLabels = sortedLabels.map(l => {
      try {
        const parts = l.split('-');
        if (parts.length === 2) {
          const date = new Date(parseInt(parts[0]), parseInt(parts[1]) - 1, 1);
          return date.toLocaleString('default', { month: 'short' });
        }
      } catch (e) {}
      return l;
    });

    return {
      labels: displayLabels,
      datasets: [
        {
          label: 'Quantity (kg)',
          data: qtyValues,
          borderColor: '#14b8a6',
          backgroundColor: 'rgba(20, 184, 166, 0.05)',
          borderWidth: 2,
          fill: true,
          tension: 0.35,
          pointBackgroundColor: '#14b8a6',
          yAxisID: 'y'
        },
        {
          label: 'Spend (₹)',
          data: spendValues,
          borderColor: '#f59e0b',
          backgroundColor: 'transparent',
          borderWidth: 2,
          fill: false,
          tension: 0.35,
          pointBackgroundColor: '#f59e0b',
          yAxisID: 'y1'
        }
      ]
    };
  });

  combinedTrendChartOptions: any = {
    ...this.baseChartOptions,
    scales: {
      y: {
        type: 'linear',
        display: true,
        position: 'left',
        grid: { color: 'rgba(0,100,60,0.04)' },
        ticks: { color: '#7a9a89' }
      },
      y1: {
        type: 'linear',
        display: true,
        position: 'right',
        grid: { drawOnChartArea: false },
        ticks: { color: '#7a9a89' }
      },
      x: {
        grid: { display: false },
        ticks: { color: '#7a9a89' }
      }
    }
  };

  // 3. Request Status Distribution Bar Chart
  statusDistributionChartData = computed<any>(() => {
    const data = this.analytics()?.statusDistribution;
    if (!data) return { labels: [], datasets: [] };

    const rawLabels = Object.keys(data);
    const displayLabels = rawLabels.map(l => {
      return l.split('_').map(w => w.charAt(0).toUpperCase() + w.slice(1).toLowerCase()).join(' ');
    });

    return {
      labels: displayLabels,
      datasets: [{
        label: 'Requests',
        data: Object.values(data),
        backgroundColor: '#0d9488',
        borderRadius: 4,
        barPercentage: 0.5
      }]
    };
  });

  statusDistributionChartOptions: any = {
    ...this.baseChartOptions,
    scales: {
      y: { 
        beginAtZero: true, 
        grid: { color: 'rgba(0,100,60,0.04)' }, 
        ticks: { color: '#7a9a89', stepSize: 1 } 
      },
      x: { 
        grid: { display: false }, 
        ticks: { color: '#7a9a89' } 
      }
    }
  };

  ngOnInit(): void {
    this.loadDashboardData();
  }

  loadDashboardData(): void {
    this.isLoading.set(true);
    this.dashboardService.getUserKpis().subscribe({
      next: (kpiRes) => {
        if (kpiRes.success) {
          this.kpis.set(kpiRes.data);
        }
        
        this.dashboardService.getUserAnalytics().subscribe({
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
}
