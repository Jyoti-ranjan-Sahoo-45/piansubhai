import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { MasterDataService } from '../../../core/services/master-data.service';
import { RequestService } from '../../../core/services/request.service';
import { ProfileService } from '../../../core/services/profile.service';
import { ToastService } from '../../../core/services/toast.service';
import { HttpClient } from '@angular/common/http';
import { WasteCategory, ApiResponse, VendorSelectResponse, State, District, City } from '../../../core/models/api.models';

@Component({
  selector: 'app-request-new',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './request-new.component.html',
  styleUrls: ['./request-new.component.css']
})
export class RequestNewComponent implements OnInit {
  private masterDataService = inject(MasterDataService);
  private requestService = inject(RequestService);
  private profileService = inject(ProfileService);
  private toastService = inject(ToastService);
  private http = inject(HttpClient);
  private router = inject(Router);

  // Form selections
  categories = signal<WasteCategory[]>([]);
  vendors = signal<VendorSelectResponse[]>([]);
  
  categoryId: number | null = null;
  customCategory = '';
  subCategory = '';
  quantity: number | null = null;
  unit = 'KILOGRAMS';
  
  // Location cascading signals
  states = signal<State[]>([]);
  districts = signal<District[]>([]);
  cities = signal<City[]>([]);
  
  selectedStateId: number | null = null;
  selectedDistrictId: number | null = null;
  selectedCityId: number | null = null;

  pickupAddress = '';
  pincode = '';
  
  pickupDate = '';
  pickupTime = '';
  contactPerson = '';
  alternateContact = '';
  specialInstructions = '';
  remarks = '';
  selectedVendorId: number | null = null;
  wasteImages: string[] = [];

  // Reactive Filters for Vendor Discovery (signals)
  vendorSearch = signal('');
  vendorCategoryFilter = signal('');
  vendorRatingFilter = signal('');

  // Toggle layout & pagination
  vendorViewMode = signal<'tile' | 'table'>('tile');
  vendorPage = signal(0);
  vendorPageSize = 5;

  // Local helper states
  isUploading = signal(false);
  isSubmitting = signal(false);
  errorMessage = signal<string | null>(null);

  // Computed filtered vendors matching UI filters
  filteredVendors = computed(() => {
    let list = this.vendors();
    const searchVal = this.vendorSearch().trim();
    if (searchVal) {
      const q = searchVal.toLowerCase();
      list = list.filter(v => v.name.toLowerCase().includes(q));
    }
    
    const cat = this.vendorCategoryFilter();
    if (cat) {
      list = list.filter(v => v.preferredCategories && v.preferredCategories.includes(cat));
    }
    
    const ratingVal = this.vendorRatingFilter();
    if (ratingVal) {
      const minRating = parseFloat(ratingVal);
      if (!isNaN(minRating)) {
        list = list.filter(v => v.rating >= minRating);
      }
    }
    
    return list;
  });

  // Paginated vendor list
  paginatedVendors = computed(() => {
    const pageIndex = this.vendorPage();
    const start = pageIndex * this.vendorPageSize;
    return this.filteredVendors().slice(start, start + this.vendorPageSize);
  });

  vendorTotalPages = computed(() => {
    return Math.max(1, Math.ceil(this.filteredVendors().length / this.vendorPageSize));
  });

  ngOnInit(): void {
    this.loadCategories();
    this.loadStates();
    this.loadUserProfile();
    this.loadVendors();
  }

  loadCategories(): void {
    this.masterDataService.getWasteCategories().subscribe({
      next: (res) => {
        if (res.success) {
          // Sort alphabetically, but keep 'Others' at the bottom
          const sorted = [...res.data].sort((a, b) => {
            if (a.name.toLowerCase() === 'others') return 1;
            if (b.name.toLowerCase() === 'others') return -1;
            return a.name.localeCompare(b.name);
          });
          this.categories.set(sorted);
        }
      }
    });
  }

  loadStates(): void {
    this.masterDataService.getStates().subscribe({
      next: (res) => {
        if (res.success) {
          this.states.set(res.data);
        }
      }
    });
  }

  onStateChange(): void {
    this.selectedDistrictId = null;
    this.selectedCityId = null;
    this.districts.set([]);
    this.cities.set([]);
    this.selectedVendorId = null;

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
    this.selectedVendorId = null;

    if (this.selectedDistrictId) {
      this.masterDataService.getCities(this.selectedDistrictId).subscribe({
        next: (res) => {
          if (res.success) this.cities.set(res.data);
        }
      });
    }
  }

  loadUserProfile(): void {
    this.profileService.getUserProfile().subscribe({
      next: (res) => {
        if (res.success && res.data) {
          const profile = res.data;
          this.contactPerson = profile.name || '';
          // Address fields are left empty by default per requirement 12.
          this.pickupAddress = '';
          this.selectedStateId = null;
          this.selectedDistrictId = null;
          this.selectedCityId = null;
          this.pincode = '';
        }
      }
    });
  }

  loadVendors(): void {
    this.masterDataService.getAvailableVendors().subscribe({
      next: (res) => {
        if (res.success && res.data) {
          this.vendors.set(res.data);
        }
      }
    });
  }

  selectVendor(vendorId: number): void {
    this.selectedVendorId = vendorId;
  }

  onFilterChange(val: string, type: 'search' | 'category' | 'rating'): void {
    if (type === 'search') this.vendorSearch.set(val);
    if (type === 'category') this.vendorCategoryFilter.set(val);
    if (type === 'rating') this.vendorRatingFilter.set(val);
    this.vendorPage.set(0);
  }

  changeVendorPage(newPage: number): void {
    if (newPage >= 0 && newPage < this.vendorTotalPages()) {
      this.vendorPage.set(newPage);
    }
  }

  setVendorViewMode(mode: 'tile' | 'table'): void {
    this.vendorViewMode.set(mode);
  }

  getMin(a: number, b: number): number {
    return Math.min(a, b);
  }

  isOthersSelected(): boolean {
    if (!this.categoryId) return false;
    const cat = this.categories().find(c => c.id === Number(this.categoryId));
    return cat ? cat.name.toLowerCase() === 'others' : false;
  }

  onFileSelected(event: any): void {
    const files: FileList = event.target.files;
    if (files.length === 0) return;

    this.isUploading.set(true);
    this.errorMessage.set(null);

    const fileUploads: Promise<string>[] = Array.from(files).map(file => {
      const formData = new FormData();
      formData.append('file', file);
      return new Promise<string>((resolve, reject) => {
        this.http.post<ApiResponse<Record<string, string>>>('/api/files/upload', formData).subscribe({
          next: (res) => {
            if (res.success && res.data?.['path']) {
              resolve(res.data['path']);
            } else {
              reject(res.message);
            }
          },
          error: (err) => reject(err.error?.message || 'File upload failed')
        });
      });
    });

    Promise.all(fileUploads).then(paths => {
      this.wasteImages.push(...paths);
      this.isUploading.set(false);
      this.toastService.success('Images uploaded successfully.');
    }).catch(err => {
      this.isUploading.set(false);
      this.errorMessage.set(err);
      this.toastService.error(err);
    });
  }

  removeImage(index: number): void {
    this.wasteImages.splice(index, 1);
  }

  onSubmit(isDraft: boolean = false): void {
    if (!this.categoryId || !this.quantity || !this.pickupAddress || !this.selectedStateId || !this.selectedDistrictId || !this.selectedCityId || !this.pickupDate || !this.pickupTime) {
      this.errorMessage.set('Please fill in all required fields.');
      return;
    }

    if (!isDraft && !this.selectedVendorId) {
      this.errorMessage.set('Please select a vendor.');
      return;
    }

    this.isSubmitting.set(true);
    this.errorMessage.set(null);

    // Get names from signal selections
    const stateName = this.states().find(s => s.id === Number(this.selectedStateId))?.name || '';
    const districtName = this.districts().find(d => d.id === Number(this.selectedDistrictId))?.name || '';
    const cityName = this.cities().find(c => c.id === Number(this.selectedCityId))?.name || '';

    // Concatenate address components into single pickupLocation string
    const pickupLocation = `${this.pickupAddress}, ${cityName}, ${districtName}, ${stateName} - ${this.pincode}`;

    const payload = {
      categoryId: this.categoryId,
      customCategory: this.categoryId === 8 || this.categories().find(c => c.id === this.categoryId)?.name.toLowerCase() === 'others' ? this.customCategory : null,
      subCategory: this.subCategory,
      quantity: this.quantity,
      unit: this.unit,
      pickupLocation: pickupLocation,
      pickupDate: this.pickupDate,
      pickupTime: this.pickupTime + (this.pickupTime.length === 5 ? ':00' : ''),
      contactPerson: this.contactPerson,
      alternateContact: this.alternateContact,
      specialInstructions: this.specialInstructions,
      remarks: this.remarks,
      vendorId: this.selectedVendorId,
      isDraft: isDraft,
      wasteImages: this.wasteImages
    };

    this.requestService.createRequest(payload).subscribe({
      next: (res) => {
        this.isSubmitting.set(false);
        if (res.success) {
          this.toastService.success('Pickup request submitted successfully!');
          this.router.navigate(['/user/requests']);
        } else {
          this.errorMessage.set(res.message);
        }
      },
      error: (err) => {
        this.isSubmitting.set(false);
        this.errorMessage.set(err.error?.message || 'Failed to create request.');
      }
    });
  }
}
