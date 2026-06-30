import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AnalyticsSummary, Transaction } from '../models/transaction';

@Injectable({ providedIn: 'root' })
export class StatementService {
  private readonly baseUrl = '/api';

  constructor(private readonly http: HttpClient) {}

  uploadStatement(file: File): Observable<{ message: string; transactionsCreated: number }> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<{ message: string; transactionsCreated: number }>(`${this.baseUrl}/statements/upload`, formData);
  }

  getTransactions(): Observable<Transaction[]> {
    return this.http.get<Transaction[]>(`${this.baseUrl}/transactions`);
  }

  getAnalytics(): Observable<AnalyticsSummary> {
    return this.http.get<AnalyticsSummary>(`${this.baseUrl}/analytics`);
  }
}
