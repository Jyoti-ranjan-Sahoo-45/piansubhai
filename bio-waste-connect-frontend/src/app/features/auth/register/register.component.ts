import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { MasterDataService } from '../../../core/services/master-data.service';
import { State, District, City, WasteCategory } from '../../../core/models/api.models';
import { LogoComponent } from '../../../shared/components/logo.component';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, LogoComponent],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent implements OnInit {
  private authService = inject(AuthService);
  private masterDataService = inject(MasterDataService);
  private router = inject(Router);

  // Tab State
  activeTab = signal<'USER' | 'VENDOR'>('USER');

  // Master Data Lists
  states = signal<State[]>([]);
  districts = signal<District[]>([]);
  cities = signal<City[]>([]);
  categories = signal<WasteCategory[]>([]);

  // Form Fields
  name = '';
  email = '';
  password = '';
  mobile = ''; // mapping user contact
  company = '';
  selectedStateId: number | null = null;
  selectedDistrictId: number | null = null;
  selectedCityId: number | null = null;
  pincode = '';

  // Vendor Specific Fields
  selectedCategoryIds = new Set<number>();

  errorMessage = signal<string | null>(null);
  isLoading = signal(false);

  ngOnInit(): void {
    this.loadStates();
    this.loadCategories();
  }

  loadStates(): void {
    this.masterDataService.getStates().subscribe({
      next: (res) => {
        if (res.success) this.states.set(res.data);
      }
    });
  }

  loadCategories(): void {
    this.masterDataService.getWasteCategories().subscribe({
      next: (res) => {
        if (res.success) this.categories.set(res.data);
      }
    });
  }

  onStateChange(): void {
    this.selectedDistrictId = null;
    this.selectedCityId = null;
    this.districts.set([]);
    this.cities.set([]);

    if (this.selectedStateId) {
      this.masterDataService.getDistricts(this.selectedStateId).subscribe({
        next: (res) => {
          if (res.success) this.districts.set(res.data);
        }
      });
    }
  }

  onDistrictChange(): void {
    this.selectedCityId = null;
    this.cities.set([]);

    if (this.selectedDistrictId) {
      this.masterDataService.getCities(this.selectedDistrictId).subscribe({
        next: (res) => {
          if (res.success) this.cities.set(res.data);
        }
      });
    }
  }

  toggleCategory(categoryId: number): void {
    if (this.selectedCategoryIds.has(categoryId)) {
      this.selectedCategoryIds.delete(categoryId);
    } else {
      this.selectedCategoryIds.add(categoryId);
    }
  }

  switchTab(tab: 'USER' | 'VENDOR'): void {
    this.activeTab.set(tab);
    this.errorMessage.set(null);
  }

  onSubmit(): void {
    this.isLoading.set(true);
    this.errorMessage.set(null);

    const commonPayload = {
      name: this.name,
      email: this.email,
      password: this.password,
      company: this.company || null,
      stateId: this.selectedStateId,
      districtId: this.selectedDistrictId,
      cityId: this.selectedCityId,
      pincode: this.pincode
    };

    if (this.activeTab() === 'USER') {
      const userPayload = {
        ...commonPayload,
        mobile: this.mobile
      };

      this.authService.registerUser(userPayload).subscribe({
        next: (res) => {
          this.isLoading.set(false);
          if (res.success) {
            this.router.navigate(['/user/dashboard']);
          } else {
            this.errorMessage.set(res.message);
          }
        },
        error: (err) => {
          this.isLoading.set(false);
          this.errorMessage.set(err.error?.message || 'Registration failed.');
        }
      });
    } else {
      const vendorPayload = {
        ...commonPayload,
        contact: this.mobile,
        preferredCategoryIds: Array.from(this.selectedCategoryIds)
      };

      this.authService.registerVendor(vendorPayload).subscribe({
        next: (res) => {
          this.isLoading.set(false);
          if (res.success) {
            this.router.navigate(['/vendor/dashboard']);
          } else {
            this.errorMessage.set(res.message);
          }
        },
        error: (err) => {
          this.isLoading.set(false);
          this.errorMessage.set(err.error?.message || 'Registration failed.');
        }
      });
    }
  }
}
