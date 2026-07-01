import { Component, OnInit, OnDestroy, inject, signal, computed, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router, NavigationEnd } from '@angular/router';
import { filter } from 'rxjs/operators';
import { AuthService } from '../../../core/services/auth.service';
import { NotificationService } from '../../../core/services/notification.service';
import { NotificationResponse } from '../../../core/models/api.models';
import { LogoComponent } from '../logo.component';
import { ThemeService } from '../../../core/services/theme.service';

/** Maps URL path segments to human-readable page titles */
const PAGE_TITLES: Record<string, string> = {
  'dashboard':    'Dashboard',
  'requests':     'Requests',
  'new':          'Book New Pickup',
  'profile':      'Profile',
  'subscription': 'Subscription',
  'reports':      'Reports',
  'earnings':     'Earnings',
  'settings':     'Settings',
  'payments':     'Payment Verifications',
  'subscriptions':'Subscription Approvals',
};

@Component({
  selector: 'app-layout',
  standalone: true,
  imports: [CommonModule, RouterModule, LogoComponent],
  templateUrl: './layout.component.html',
  styleUrls: ['./layout.component.css']
})
export class LayoutComponent implements OnInit, OnDestroy {
  authService = inject(AuthService);
  private notificationService = inject(NotificationService);
  private router = inject(Router);
  private themeService = inject(ThemeService);

  // Layout UI states
  isSidebarCollapsed = signal(false);
  isNotificationDropdownOpen = signal(false);
  isProfileDropdownOpen = signal(false);
  isDarkMode = this.themeService.isDarkMode;

  // Tracks whether the notification bell has been opened at least once,
  // so we can show a "viewed" indicator on the icon (Bug 2).
  hasOpenedNotifications = signal(false);

  // Role-aware settings link so "Profile Settings" routes to the right space (Bug 22)
  settingsLink = computed(() => {
    const role = this.authService.userRole();
    if (role === 'VENDOR') return '/vendor/settings';
    if (role === 'ADMIN') return '/admin/dashboard';
    return '/user/settings';
  });

  // Dynamic breadcrumbs driven by active route
  breadcrumbs = signal<string[]>([]);

  // Notification states
  notifications = signal<NotificationResponse[]>([]);
  unreadCount = signal(0);
  private pollingInterval: any = null;

  constructor() {

    // Compute breadcrumbs from router events
    this.router.events
      .pipe(filter(e => e instanceof NavigationEnd))
      .subscribe((event: any) => {
        const segments = (event.urlAfterRedirects || event.url)
          .split('/')
          .filter(Boolean);
        this.breadcrumbs.set(segments);
      });

    // Set initial breadcrumbs
    const initSegments = this.router.url.split('/').filter(Boolean);
    this.breadcrumbs.set(initSegments);
  }

  isLastBreadcrumb(index: number): boolean {
    return index === this.breadcrumbs().length - 1;
  }

  toggleNotifications(): void {
    const next = !this.isNotificationDropdownOpen();
    this.isNotificationDropdownOpen.set(next);
    if (next) {
      this.hasOpenedNotifications.set(true);
      // Opening the notifications closes the profile menu
      this.isProfileDropdownOpen.set(false);
    }
  }

  toggleProfileMenu(): void {
    const next = !this.isProfileDropdownOpen();
    this.isProfileDropdownOpen.set(next);
    if (next) {
      this.isNotificationDropdownOpen.set(false);
    }
  }

  /** Close any open header dropdown when clicking outside of it (Bug 2). */
  @HostListener('document:click', ['$event'])
  onDocumentClick(event: MouseEvent): void {
    const target = event.target as HTMLElement;
    if (this.isNotificationDropdownOpen() && !target.closest('[data-dropdown="notifications"]')) {
      this.isNotificationDropdownOpen.set(false);
    }
    if (this.isProfileDropdownOpen() && !target.closest('[data-dropdown="profile"]')) {
      this.isProfileDropdownOpen.set(false);
    }
  }

  ngOnInit(): void {
    if (this.authService.isAuthenticated() && this.authService.userRole() !== 'ADMIN') {
      this.loadNotifications();
      // Poll notifications every 30 seconds
      this.pollingInterval = setInterval(() => this.loadNotifications(), 30000);
    }
  }

  ngOnDestroy(): void {
    if (this.pollingInterval) {
      clearInterval(this.pollingInterval);
    }
  }

  loadNotifications(): void {
    if (!this.authService.isAuthenticated() || this.authService.userRole() === 'ADMIN') {
      return;
    }

    this.notificationService.getNotifications(0, 5).subscribe({
      next: (res) => {
        if (res.success && res.data) {
          this.notifications.set(res.data.content);
        }
      }
    });

    this.notificationService.getUnreadCount().subscribe({
      next: (res) => {
        if (res.success) {
          this.unreadCount.set(res.data);
        }
      }
    });
  }

  markAsRead(notificationId: number, event: MouseEvent): void {
    event.stopPropagation();
    this.notificationService.markAsRead(notificationId).subscribe({
      next: (res) => {
        if (res.success) {
          this.loadNotifications();
        }
      }
    });
  }

  toggleTheme(): void {
    this.themeService.toggleTheme();
  }

  logout(): void {
    this.authService.logout();
  }
}
