import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AdminService } from '../../../core/services/admin.service';
import { BaseChartDirective } from 'ng2-charts';
import { ChartOptions } from 'chart.js';

@Component({
  selector: 'app-admin-revenue',
  standalone: true,
  imports: [CommonModule, BaseChartDirective],
  templateUrl: './revenue.component.html'
})
export class AdminRevenueComponent implements OnInit {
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
        cornerRadius: 8,
        callbacks: {
          label: (context: any) => {
            let label = context.dataset.label || '';
            if (label) {
              label += ': ';
            }
            if (context.parsed.y !== null) {
              label += '₹' + context.parsed.y.toLocaleString('en-IN');
            }
            return label;
          }
        }
      }
    }
  };

  // Stacked Bar Chart for Revenue Breakdown
  revenueChartData = computed<any>(() => {
    const data = this.chartsData();
    if (!data) return { labels: [], datasets: [] };

    return {
      labels: data.months || [],
      datasets: [
        {
          label: 'Vendor Payouts',
          data: data.payoutsTrend || [],
          backgroundColor: '#10b981', // emerald
          borderRadius: 4,
          stack: 'revenueStack',
          barPercentage: 0.5
        },
        {
          label: 'Platform Fees',
          data: data.feesTrend || [],
          backgroundColor: '#f59e0b', // amber
          borderRadius: 4,
          stack: 'revenueStack',
          barPercentage: 0.5
        }
      ]
    };
  });

  revenueChartOptions: any = {
    ...this.baseChartOptions,
    scales: {
      y: {
        stacked: true,
        beginAtZero: true,
        grid: { color: 'rgba(0,0,0,0.04)' },
        ticks: { 
          color: '#7a9a89',
          callback: (value: any) => '₹' + value.toLocaleString('en-IN')
        }
      },
      x: {
        stacked: true,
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
