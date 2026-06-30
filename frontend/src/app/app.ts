import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { UploadPanelComponent } from './components/upload-panel/upload-panel.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, UploadPanelComponent, DashboardComponent],
  template: `
    <main class="app-shell">
      <h1>MyAIBudget</h1>
      <app-upload-panel (uploadCompleted)="dashboard.refresh()" (uploadFailed)="status = $event" (uploadSucceeded)="status = $event.message"></app-upload-panel>
      <p class="status" *ngIf="status">{{ status }}</p>
      <app-dashboard #dashboard></app-dashboard>
    </main>
  `,
  styles: [
    `:host { display: block; font-family: Arial, sans-serif; background: #f8fafc; min-height: 100vh; }`,
    `.app-shell { max-width: 1100px; margin: 0 auto; padding: 24px; display: flex; flex-direction: column; gap: 16px; }`,
    `h1 { margin: 0; }`,
    `.status { margin: 0; color: #1d4ed8; }`
  ]
})
export class AppComponent {
  status: string | null = null;
}
