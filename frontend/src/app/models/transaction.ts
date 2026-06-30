export interface Transaction {
  id: number;
  date: string;
  description: string;
  amount: number;
  merchant: string;
  category: string;
  source: string;
}

export interface AnalyticsSummary {
  totalSpent: number;
  spendingByCategory: Record<string, number>;
  monthlyTrend: Array<{ month: string; amount: number }>;
  unusualTransactions: Transaction[];
}
