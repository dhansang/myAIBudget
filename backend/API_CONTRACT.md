# Backend API Contract for Frontend Integration

## Base URL
- `/api`

## Endpoints

### 1. Upload a statement
- **POST** `/api/statements/upload`
- **Form field:** `file`
- **Success response:** `200 OK`
- **Body:**
  ```json
  {
    "message": "Statement uploaded successfully",
    "transactionsCreated": 2
  }
  ```
- **Error response:** `400 Bad Request`
  ```json
  {
    "message": "No file uploaded"
  }
  ```

### 2. List transactions
- **GET** `/api/transactions`
- **Success response:** `200 OK`
- **Body:** an array of transaction objects

### 3. Get analytics summary
- **GET** `/api/analytics`
- **Success response:** `200 OK`
- **Body:**
  ```json
  {
    "totalSpent": 9.49,
    "spendingByCategory": {
      "Food": 5.99,
      "Transport": 3.5
    },
    "monthlyTrend": [],
    "unusualTransactions": []
  }
  ```

## Transaction schema
Each transaction object has the following shape:

```json
{
  "id": 1,
  "date": "2026-06-28",
  "description": "Coffee",
  "amount": -5.99,
  "merchant": "Coffee",
  "category": "Food",
  "source": "upload"
}
```

### Field notes
- `id`: unique numeric identifier assigned by the backend
- `date`: transaction date as a string in `YYYY-MM-DD` format
- `description`: normalized description from the uploaded statement
- `amount`: signed monetary amount; negative values represent expenses
- `merchant`: merchant or source label derived from the statement entry
- `category`: normalized category label
- `source`: origin of the transaction, currently `upload`
