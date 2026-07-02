import { Routes } from '@angular/router';
import { LoginComponent } from './features/auth/login/login.component';
import { RegisterComponent } from './features/auth/register/register.component';
import { LandingComponent } from './features/landing/landing.component';
import { LayoutComponent } from './shared/components/layout/layout.component';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  // Guest Routes
  { path: '', component: LandingComponent, pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },

  // User Routes
  {
    path: 'user',
    component: LayoutComponent,
    canActivate: [authGuard],
    data: { roles: ['USER'] },
    children: [
      {
        path: 'dashboard',
        loadComponent: () => import('./features/user/dashboard/dashboard.component').then(m => m.UserDashboardComponent)
      },
      {
        path: 'requests',
        loadComponent: () => import('./features/user/request-list/request-list.component').then(m => m.RequestListComponent)
      },
      {
        path: 'requests/new',
        loadComponent: () => import('./features/user/request-new/request-new.component').then(m => m.RequestNewComponent)
      },
      {
        path: 'requests/:id',
        loadComponent: () => import('./features/user/request-detail/request-detail.component').then(m => m.RequestDetailComponent)
      },
      {
        path: 'payments',
        loadComponent: () => import('./features/user/payments/payments.component').then(m => m.UserPaymentsComponent)
      },
      {
        path: 'reports',
        loadComponent: () => import('./features/user/reports/reports.component').then(m => m.UserReportsComponent)
      },
      {
        path: 'reports/:id',
        loadComponent: () => import('./features/user/reports/detail/report-detail.component').then(m => m.ReportDetailComponent)
      },
      {
        path: 'profile',
        loadComponent: () => import('./features/user/profile/profile.component').then(m => m.UserProfileComponent)
      },
      {
        path: 'settings',
        loadComponent: () => import('./features/user/profile/profile.component').then(m => m.UserProfileComponent)
      },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },

  // Vendor Routes
  {
    path: 'vendor',
    component: LayoutComponent,
    canActivate: [authGuard],
    data: { roles: ['VENDOR'] },
    children: [
      {
        path: 'dashboard',
        loadComponent: () => import('./features/vendor/dashboard/dashboard.component').then(m => m.VendorDashboardComponent)
      },
      {
        path: 'requests',
        loadComponent: () => import('./features/vendor/request-list/request-list.component').then(m => m.VendorRequestsComponent)
      },
      {
        path: 'requests/:id',
        loadComponent: () => import('./features/vendor/request-detail/request-detail.component').then(m => m.VendorRequestDetailComponent)
      },
      {
        path: 'reports',
        loadComponent: () => import('./features/vendor/reports/reports.component').then(m => m.VendorReportsComponent)
      },
      {
        path: 'reports/:id',
        loadComponent: () => import('./features/user/reports/detail/report-detail.component').then(m => m.ReportDetailComponent)
      },
      {
        path: 'subscription',
        loadComponent: () => import('./features/vendor/subscription/subscription.component').then(m => m.VendorSubscriptionComponent)
      },
      {
        path: 'earnings',
        loadComponent: () => import('./features/vendor/earnings/earnings.component').then(m => m.VendorEarningsComponent)
      },
      {
        path: 'profile',
        loadComponent: () => import('./features/vendor/profile/profile.component').then(m => m.VendorProfileComponent)
      },
      {
        path: 'settings',
        loadComponent: () => import('./features/vendor/profile/profile.component').then(m => m.VendorProfileComponent)
      },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },

  // Admin Routes
  {
    path: 'admin',
    component: LayoutComponent,
    canActivate: [authGuard],
    data: { roles: ['ADMIN'] },
    children: [
      {
        path: 'dashboard',
        loadComponent: () => import('./features/admin/dashboard/dashboard.component').then(m => m.AdminDashboardComponent)
      },
      {
        path: 'users',
        loadComponent: () => import('./features/admin/users/users.component').then(m => m.AdminUsersComponent)
      },
      {
        path: 'users/:id',
        loadComponent: () => import('./features/admin/users/detail/user-detail.component').then(m => m.AdminUserDetailComponent)
      },
      {
        path: 'vendors',
        loadComponent: () => import('./features/admin/vendors/vendors.component').then(m => m.AdminVendorsComponent)
      },
      {
        path: 'vendors/:id',
        loadComponent: () => import('./features/admin/vendors/detail/vendor-detail.component').then(m => m.AdminVendorDetailComponent)
      },
      {
        path: 'requests',
        loadComponent: () => import('./features/admin/requests/requests.component').then(m => m.AdminRequestsComponent)
      },
      {
        path: 'requests/:id',
        loadComponent: () => import('./features/admin/requests/detail/request-detail.component').then(m => m.AdminRequestDetailComponent)
      },
      {
        path: 'subscriptions',
        loadComponent: () => import('./features/admin/subscriptions/subscriptions.component').then(m => m.AdminSubscriptionsComponent)
      },
      {
        path: 'subscriptions/:id',
        loadComponent: () => import('./features/admin/subscriptions/detail/subscription-detail.component').then(m => m.AdminSubscriptionDetailComponent)
      },
      {
        path: 'revenue',
        loadComponent: () => import('./features/admin/revenue/revenue.component').then(m => m.AdminRevenueComponent)
      },
      {
        path: 'audit',
        loadComponent: () => import('./features/admin/audit/audit.component').then(m => m.AdminAuditComponent)
      },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },

  // Fallbacks
  { path: '**', redirectTo: '' }
];
