import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { ApiService } from '../../../core/services/api.service';
import { MessageService } from '../../../core/services/message.service';

@Component({
  selector: 'app-admin-upload',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatCardModule, MatProgressBarModule],
  templateUrl: './admin-upload.component.html',
  styleUrl: './admin-upload.component.scss'
})
export class AdminUploadComponent {
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);
  private readonly message = inject(MessageService);

  selectedFile: File | null = null;
  loading = false;
  error: string | null = null;

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.selectedFile = input.files?.[0] ?? null;
    this.error = null;
  }

  upload(): void {
    if (!this.selectedFile) {
      this.error = 'Please select a PDF file before uploading.';
      return;
    }

    this.loading = true;
    this.error = null;

    this.api.upload(this.selectedFile).subscribe({
      next: (response) => {
        this.loading = false;
        const id = this.extractId(response);

        if (!id) {
          this.error = 'Upload succeeded but no intake id was returned by backend.';
          return;
        }

        this.message.success('PDF uploaded successfully.');
        void this.router.navigate(['/admin/intake', id]);
      },
      error: () => {
        this.loading = false;
        this.error = 'Upload failed. Please retry.';
      }
    });
  }

  private extractId(response: unknown): string | null {
    if (response && typeof response === 'object' && 'id' in response) {
      const id = (response as { id?: string | number }).id;
      return id !== undefined && id !== null ? String(id) : null;
    }

    return null;
  }
}
