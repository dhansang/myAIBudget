import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { StatementService } from '../../services/statement.service';
import { AnalyticsSummary, Transaction } from '../../models/transaction';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  transactions: Transaction[] = [];
  analytics: AnalyticsSummary | null = null;
  isLoading = false;

  constructor(private readonly statementService: StatementService) {}

  ngOnInit(): void {
    this.refresh();
  }

  refresh(): void {
    this.isLoading = true;
    this.statementService.getTransactions().subscribe({
      next: (transactions) => {
        this.transactions = transactions;
        this.statementService.getAnalytics().subscribe({
          next: (analytics) => {
            this.analytics = analytics;
            this.isLoading = false;
          },
          error: () => {
            this.isLoading = false;
          }
        });
      },
      error: () => {
        this.isLoading = false;
      }
    });
  }
}
