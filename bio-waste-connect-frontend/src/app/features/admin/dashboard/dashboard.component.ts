import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { AdminService } from '../../../core/services/admin.service';
import { BaseChartDirective } from 'ng2-charts';
import { ChartOptions } from 'chart.js';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, BaseChartDirective],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class AdminDashboardComponent implements OnInit {
  private adminService = inject(AdminService);

  isLoading = signal(true);
  stats = signal<any>(null);
  chartsData = signal<any>(null);

  // Common Chart Options
  private baseChartOptions: ChartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        position: 'bottom',
        labels: {
          color: '#3d5a4c',
          font: { family: "'Inter', sans-serif", size: 11 }
        }
      },
      tooltip: {
        backgroundColor: 'rgba(10, 22, 16, 0.85)',
        titleFont: { family: "'Inter', sans-serif", size: 13 },
        bodyFont: { family: "'Inter', sans-serif", size: 12 },
        padding: 10,
        cornerRadius: 8
      }
    }
  };

  // 1. Monthly Revenue & Fees Line Chart
  revenueChartData = computed<any>(() => {
    const data = this.chartsData();
    if (!data) return { labels: [], datasets: [] };

    return {
      labels: data.months || [],
      datasets: [
        {
          label: 'Revenue',
          data: data.revenueTrend || [],
          borderColor: '#0d9488', // teal
          backgroundColor: 'rgba(13, 148, 136, 0.05)',
          borderWidth: 2,
          fill: true,
          tension: 0.35,
          pointBackgroundColor: '#0d9488'
        },
        {
          label: 'Platform Fees',
          data: data.feesTrend || [],
          borderColor: '#f59e0b', // amber
          backgroundColor: 'rgba(245, 158, 11, 0.05)',
          borderWidth: 2,
          fill: true,
          tension: 0.35,
          pointBackgroundColor: '#f59e0b'
        }
      ]
    };
  });

  revenueChartOptions: any = {
    ...this.baseChartOptions,
    scales: {
      y: {
        beginAtZero: true,
        grid: { color: 'rgba(0,0,0,0.04)' },
        ticks: { color: '#7a9a89' }
      },
      x: {
        grid: { display: false },
        ticks: { color: '#7a9a89' }
      }
    }
  };

  // 2. Requests by Status Bar Chart
  requestsChartData = computed<any>(() => {
    const data = this.chartsData();
    if (!data || !data.statusDistribution) return { labels: [], datasets: [] };

    const dist = data.statusDistribution;
    return {
      labels: Object.keys(dist),
      datasets: [
        {
          label: 'Requests',
          data: Object.values(dist),
          backgroundColor: '#0d9488', // teal
          borderRadius: 4,
          barPercentage: 0.4
        }
      ]
    };
  });

  requestsChartOptions: any = {
    ...this.baseChartOptions,
    scales: {
      y: {
        beginAtZero: true,
        grid: { color: 'rgba(0,0,0,0.04)' },
        ticks: { color: '#7a9a89', stepSize: 1 }
      },
      x: {
        grid: { display: false },
        ticks: { color: '#7a9a89' }
      }
    }
  };

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.isLoading.set(true);
    this.adminService.getDashboardStats().subscribe({
      next: (statsRes) => {
        if (statsRes.success) {
          this.stats.set(statsRes.data);
        }
        this.adminService.getDashboardCharts().subscribe({
          next: (chartsRes) => {
            if (chartsRes.success) {
              this.chartsData.set(chartsRes.data);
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
