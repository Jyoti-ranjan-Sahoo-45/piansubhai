import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProfileService } from '../../../core/services/profile.service';
import { ThemeService } from '../../../core/services/theme.service';
import { ToastService } from '../../../core/services/toast.service';
import { VendorProfileResponse } from '../../../core/models/api.models';

@Component({
  selector: 'app-vendor-profile',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.css']
})
export class VendorProfileComponent implements OnInit {
  private profileService = inject(ProfileService);
  private toastService = inject(ToastService);
  themeService = inject(ThemeService);

  profile = signal<VendorProfileResponse | null>(null);
  isLoading = signal(true);
  isSaving = signal(false);
  isResetting = signal(false);
  isEditing = signal(false);

  // Forms state as signals for change tracking
  name = signal('');
  email = signal('');
  contact = signal('');
  serviceArea = signal('');

  hasChanges = computed(() => {
    const prof = this.profile();
    if (!prof) return false;
    return this.name() !== (prof.name || '') ||
           this.contact() !== (prof.contact || '') ||
           this.serviceArea() !== (prof.serviceArea || '');
  });

  isDarkMode = computed(() => this.themeService.isDarkMode());

  ngOnInit(): void {
    this.loadProfile();
  }

  loadProfile(): void {
    this.isLoading.set(true);
    this.profileService.getVendorProfile().subscribe({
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

  private syncFormFields(data: VendorProfileResponse): void {
    this.name.set(data.name || '');
    this.email.set(data.email || '');
    this.contact.set(data.contact || '');
    this.serviceArea.set(data.serviceArea || '');
  }

  toggleEdit(): void {
    if (this.isEditing()) {
      const prof = this.profile();
      if (prof) this.syncFormFields(prof);
      this.isEditing.set(false);
      this.toastService.info('Changes discarded.');
    } else {
      this.isEditing.set(true);
    }
  }

  saveProfile(): void {
    if (!this.name() || !this.contact()) {
      this.toastService.error('Name and Mobile number are required!');
      return;
    }
    
    this.isSaving.set(true);
    this.profileService.updateVendorProfile({
      name: this.name(),
      contact: this.contact(),
      serviceArea: this.serviceArea()
    }).subscribe({
      next: (res) => {
        this.isSaving.set(false);
        if (res.success) {
          this.profile.set(res.data);
          this.syncFormFields(res.data);
          this.isEditing.set(false);
          this.toastService.success('Profile settings saved successfully!');
        } else {
          this.toastService.error(res.message);
        }
      },
      error: () => this.isSaving.set(false)
    });
  }

  setTheme(isDark: boolean): void {
    this.themeService.setTheme(isDark);
    this.toastService.success(`Theme changed to ${isDark ? 'Dark' : 'Light'} mode.`);
  }

  resetDemoData(): void {
    if (!confirm('Are you sure you want to reset all demo data? This will clear recent pickup requests and restore the database to its initial mock state.')) {
      return;
    }
    this.isResetting.set(true);
    this.profileService.resetDemoData().subscribe({
      next: (res) => {
        this.isResetting.set(false);
        if (res.success) {
          this.toastService.success('Demo data has been reset successfully!');
          setTimeout(() => window.location.reload(), 1500);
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
