import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { ProfileService } from '../../../core/services/profile.service';
import { ThemeService } from '../../../core/services/theme.service';
import { ToastService } from '../../../core/services/toast.service';
import { UserProfileResponse, ApiResponse } from '../../../core/models/api.models';

@Component({
  selector: 'app-user-profile',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.css']
})
export class UserProfileComponent implements OnInit {
  private profileService = inject(ProfileService);
  private toastService = inject(ToastService);
  private http = inject(HttpClient);
  themeService = inject(ThemeService);

  // Profile fields matching backend UserProfile entity
  profile = signal<UserProfileResponse | null>(null);
  isLoading = signal(true);
  isSaving = signal(false);
  isEditing = signal(false);
  isResetting = signal(false);

  // Forms state as signals for change tracking (excluding address as it is not in the entity)
  name = signal('');
  contact = signal('');
  company = signal('');
  state = signal('');
  district = signal('');
  city = signal('');
  pincode = signal('');

  hasChanges = computed(() => {
    const prof = this.profile();
    if (!prof) return false;
    return this.name() !== (prof.name || '') ||
           this.contact() !== (prof.mobile || '') ||
           this.company() !== (prof.company || '') ||
           this.state() !== (prof.state || '') ||
           this.district() !== (prof.district || '') ||
           this.city() !== (prof.city || '') ||
           this.pincode() !== (prof.pincode || '');
  });

  isDarkMode = computed(() => this.themeService.isDarkMode());

  ngOnInit(): void {
    this.loadProfile();
  }

  loadProfile(): void {
    this.isLoading.set(true);
    this.profileService.getUserProfile().subscribe({
      next: (res) => {
        this.isLoading.set(false);
        if (res.success && res.data) {
          this.profile.set(res.data);
          this.syncFormFields(res.data);
        }
      },
      error: () => this.isLoading.set(false)
    });
  }

  private syncFormFields(data: UserProfileResponse): void {
    this.name.set(data.name || '');
    this.contact.set(data.mobile || '');
    this.company.set(data.company || '');
    this.state.set(data.state || '');
    this.district.set(data.district || '');
    this.city.set(data.city || '');
    this.pincode.set(data.pincode || '');
  }

  toggleEdit(): void {
    if (this.isEditing()) {
      // Revert changes on cancel
      const prof = this.profile();
      if (prof) this.syncFormFields(prof);
      this.isEditing.set(false);
      this.toastService.info('Changes discarded.');
    } else {
      this.isEditing.set(true);
    }
  }

  saveProfile(): void {
    this.isSaving.set(true);

    const payload = {
      name: this.name(),
      mobile: this.contact(),
      company: this.company(),
      state: this.state(),
      district: this.district(),
      city: this.city(),
      pincode: this.pincode()
    };

    this.profileService.updateUserProfile(payload).subscribe({
      next: (res) => {
        this.isSaving.set(false);
        if (res.success) {
          this.profile.set(res.data);
          this.syncFormFields(res.data);
          this.isEditing.set(false);
          this.toastService.success('Profile updated successfully!');
        } else {
          this.toastService.error(res.message);
        }
      },
      error: () => this.isSaving.set(false)
    });
  }

  setTheme(dark: boolean): void {
    this.themeService.setTheme(dark);
    this.toastService.success(`Theme changed to ${dark ? 'Dark' : 'Light'} mode.`);
  }

  resetDemoData(): void {
    if (!confirm('Are you sure you want to reset all demo data? This will clear recent pickup requests and restore the database to its mock state.')) {
      return;
    }
    this.isResetting.set(true);
    this.http.post<ApiResponse<any>>('/api/master-data/reset-demo', {}).subscribe({
      next: (res) => {
        this.isResetting.set(false);
        if (res.success) {
          this.toastService.success('Demo data reset successfully.');
          this.loadProfile();
        } else {
          this.toastService.error(res.message);
        }
      },
      error: () => {
        this.isResetting.set(false);
        this.toastService.error('Failed to reset demo data.');
      }
    });
  }
}
