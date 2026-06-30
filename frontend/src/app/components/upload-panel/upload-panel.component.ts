import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Output } from '@angular/core';
import { StatementService } from '../../services/statement.service';

@Component({
  selector: 'app-upload-panel',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './upload-panel.component.html',
  styleUrls: ['./upload-panel.component.css']
})
export class UploadPanelComponent {
  @Output() uploadCompleted = new EventEmitter<void>();
  @Output() uploadFailed = new EventEmitter<string>();
  @Output() uploadSucceeded = new EventEmitter<{ message: string; transactionsCreated: number }>();

  selectedFile: File | null = null;
  isUploading = false;

  constructor(private readonly statementService: StatementService) {}

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.selectedFile = input.files?.[0] ?? null;
  }

  upload(): void {
    if (!this.selectedFile) {
      this.uploadFailed.emit('Please choose a statement file first.');
      return;
    }

    this.isUploading = true;
    this.statementService.uploadStatement(this.selectedFile).subscribe({
      next: (response) => {
        this.isUploading = false;
        this.uploadSucceeded.emit(response);
        this.uploadCompleted.emit();
      },
      error: (error) => {
        this.isUploading = false;
        const message = error?.error?.message || 'Upload failed.';
        this.uploadFailed.emit(message);
      }
    });
  }
}
