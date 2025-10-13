# Localization Guide

## Overview

The Travel Manager application uses Portuguese-Portugal (pt-PT) formatting standards while maintaining an English language interface.

## Formatting Standards

### Currency Formatting
- **Format**: Euro (€) with pt-PT locale
- **Examples**:
  - `100.50` → `100,50 €`
  - `1,234.56` → `1234,56 €`
  - `10,000.00` → `10 000,00 €`

### Number Formatting
- **Format**: Portuguese-Portugal (pt-PT) number format
- **Examples**:
  - `1234.56` → `1234,56`
  - `10000` → `10 000`

### Date Formatting
- **Format**: DD/MM/YYYY
- **Examples**:
  - `2024-03-15` → `15/03/2024`
  - `2024-12-31` → `31/12/2024`
  - `2024-01-01` → `01/01/2024`

### Time Formatting
- **Format**: HH:mm (24-hour format)
- **Examples**:
  - `2:30 PM` → `14:30`
  - `9:05 AM` → `09:05`
  - `11:59 PM` → `23:59`

## Implementation

### Centralized Formatters

All formatting functions are located in `frontend/src/utils/formatters.js`:

```javascript
import { formatCurrency, formatDate, formatTime, formatDateTime, formatNumber } from '../utils/formatters';
```

### Usage in Components

#### ExpenseList Component
- Uses `formatCurrency()` for expense amounts
- Uses `formatDate()` for expense dates

Example:
```javascript
<Typography variant="h6" color="secondary">
  {formatCurrency(expense.amount)}
</Typography>
<Typography variant="body2" color="text.secondary">
  <strong>Date:</strong> {formatDate(expense.expenseDate)}
</Typography>
```

#### TravelList Component
- Uses `formatDate()` for start and end dates

Example:
```javascript
<Typography variant="body2" color="text.secondary">
  <strong>Dates:</strong> {formatDate(travel.startDate)} - {formatDate(travel.endDate)}
</Typography>
```

## Testing

Unit tests are available in `frontend/src/utils/formatters.test.js` to verify all formatting functions work correctly.

Run tests with:
```bash
cd frontend
npm test -- formatters.test.js
```

## Requirements Compliance

✅ **App in English**: Interface labels and text remain in English  
✅ **Number format in pt-PT**: Uses Portuguese-Portugal number formatting  
✅ **Currency €**: All amounts displayed in Euros  
✅ **Date format DD/MM/YYYY**: Dates formatted in European standard  
✅ **Hour format HH:mm**: Time displayed in 24-hour format  

## Browser Support

The formatting utilities use the JavaScript `Intl` API, which is supported by all modern browsers:
- Chrome 24+
- Firefox 29+
- Safari 10+
- Edge 12+
- Opera 15+
