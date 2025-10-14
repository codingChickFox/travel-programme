# Flight Cost Feature

## Overview

The Flight Cost feature allows users to add flight expenses to a travel and automatically distribute the cost among travelers, either from a travel group or individual travelers. The feature supports manual override of individual costs with automatic adjustment of non-overridden amounts.

## User Stories

### 1. Add Flight Cost to a Travel Group
- **As a user**, I want to add flight cost to a travel group
- The total cost is evenly split among all members of the group
- I can see the split amount for each traveler

### 2. Override Flight Cost per Traveler
- **As a user**, I can override the flight cost for a specific traveler in a group
- When I manually set a traveler's cost, it is marked as "Manual Override"
- The system automatically adjusts the remaining cost among non-overridden travelers

### 3. Add Flight Cost to Individual Travelers
- **As a user**, I want to add flight cost to specific travelers
- I can select individual travelers not in a group
- The cost is evenly split among selected travelers

### 4. Flight Details
- **As a user**, I can specify:
  - Booking reference
  - Flight company name
  - Total amount
  - Expense date

## Technical Implementation

### Backend Changes

#### 1. Database Schema

Added new columns to the `expenses` table:
- `booking_reference` (VARCHAR(100)) - Flight booking reference number
- `flight_company` (VARCHAR(255)) - Name of the airline/flight company
- `travel_group_id` (BIGINT) - Foreign key to travel_groups table

Added new column to the `expense_splits` table:
- `manual_override` (BOOLEAN) - Flag to indicate if the split amount was manually overridden

#### 2. Entity Updates

**Expense.java**:
```java
@Column(name = "booking_reference")
private String bookingReference;

@Column(name = "flight_company")
private String flightCompany;

@ManyToOne
@JoinColumn(name = "travel_group_id")
private TravelGroup travelGroup;
```

**ExpenseSplit.java**:
```java
@Column(name = "manual_override", nullable = false)
private Boolean manualOverride = false;
```

#### 3. New DTOs

**FlightCostDTO.java**:
- Contains flight-specific information
- Includes list of traveler splits with manual override flags
- Supports both travel group and individual traveler assignment

**TravelerSplitDTO** (nested in FlightCostDTO):
- `travelerId`: ID of the traveler
- `amount`: Amount assigned to this traveler
- `manualOverride`: Whether this amount was manually set

#### 4. Service Layer

**ExpenseService.java** - New methods:
- `createFlightCost(FlightCostDTO dto)`: Creates a flight expense with automatic split distribution
- `updateFlightCostSplits(Long expenseId, FlightCostDTO dto)`: Updates splits with manual overrides
- `getFlightCost(Long expenseId)`: Retrieves flight cost details with splits

**Split Distribution Logic**:
1. Collects all travelers (from group and/or individual selection)
2. If no manual splits provided, divides total amount evenly
3. Handles remainder by adding to first traveler
4. When manual overrides exist:
   - Subtracts manual override amounts from total
   - Distributes remaining amount among non-overridden travelers
   - Marks overridden splits with `manualOverride = true`

#### 5. REST API Endpoints

```
POST /api/expenses/flight-costs
- Creates a new flight cost expense
- Body: FlightCostDTO
- Returns: Created FlightCostDTO with splits

PUT /api/expenses/flight-costs/{expenseId}/splits
- Updates the splits for an existing flight cost
- Body: FlightCostDTO with updated splits
- Returns: Updated FlightCostDTO

GET /api/expenses/flight-costs/{expenseId}
- Retrieves flight cost details
- Returns: FlightCostDTO
```

### Frontend Changes

#### 1. API Service (api.js)

Added new API methods:
```javascript
export const createFlightCost = (data) => api.post('/expenses/flight-costs', data);
export const updateFlightCostSplits = (expenseId, data) => api.put(`/expenses/flight-costs/${expenseId}/splits`, data);
export const getFlightCost = (expenseId) => api.get(`/expenses/flight-costs/${expenseId}`);
```

#### 2. FlightCostModal Component

**Features**:
- Form to enter flight details (booking reference, company, amount, date)
- Travel group selection (dropdown)
- Individual traveler selection (multi-select)
- Real-time split calculation preview
- Editable split amounts per traveler
- Visual indication of manual overrides with "Manual" chip
- Automatic re-calculation of non-overridden amounts

**User Workflow**:
1. Click "Add Flight Cost" button
2. Fill in flight details (reference, company, amount, date)
3. Select either:
   - A travel group (all members included automatically)
   - Individual travelers (multi-select)
   - Both (group members + additional individuals)
4. View the calculated split per traveler in a table
5. (Optional) Click edit icon on any traveler row to manually override their amount
6. System automatically adjusts other non-overridden amounts
7. Submit to create the flight expense

**Component Structure**:
```
FlightCostModal/
├── Form fields for flight details
├── Travel group selector
├── Individual travelers multi-select
└── Split preview table
    ├── Traveler name
    ├── Amount (editable)
    ├── Override indicator chip
    └── Edit/Save actions
```

#### 3. TravelDetail Component Integration

- Added "Add Flight Cost" button with flight icon
- Integrated FlightCostModal component
- Fetches travel groups and travelers for modal
- Refreshes travel details after successful creation

### Testing

#### Unit Tests (FlightCostServiceTest.java)

**Test Cases**:
1. `testCreateFlightCostWithEvenSplit`: Verifies even distribution among group members
2. `testCreateFlightCostWithIndividualTravelers`: Tests individual traveler selection
3. `testCreateFlightCostWithManualOverrides`: Validates manual override functionality
4. `testCreateFlightCostWithInvalidTravel`: Tests error handling for invalid travel ID
5. `testCreateFlightCostWithInvalidTravelGroup`: Tests error handling for invalid group ID

## Usage Examples

### Example 1: Add Flight Cost to a Travel Group

**Scenario**: Family trip with 3 members, total flight cost €600

**Request**:
```json
{
  "bookingReference": "AB123456",
  "flightCompany": "TAP Air Portugal",
  "totalAmount": 600.00,
  "expenseDate": "2025-12-15",
  "travelId": 1,
  "travelGroupId": 2
}
```

**Result**: Each traveler gets €200.00

### Example 2: Manual Override One Traveler

**Scenario**: Override child's ticket to €150 (discounted), adults split remaining

**Initial Split**:
- Adult 1: €200.00
- Adult 2: €200.00
- Child: €200.00

**After Manual Override**:
- Adult 1: €225.00 (auto-adjusted)
- Adult 2: €225.00 (auto-adjusted)
- Child: €150.00 (manual override)

**Request**:
```json
{
  "totalAmount": 600.00,
  "travelerSplits": [
    { "travelerId": 1, "amount": 225.00, "manualOverride": false },
    { "travelerId": 2, "amount": 225.00, "manualOverride": false },
    { "travelerId": 3, "amount": 150.00, "manualOverride": true }
  ]
}
```

### Example 3: Mixed Group and Individual Travelers

**Scenario**: 2 travelers from "Family" group + 1 additional friend

**Request**:
```json
{
  "bookingReference": "CD789012",
  "flightCompany": "Ryanair",
  "totalAmount": 450.00,
  "expenseDate": "2025-12-20",
  "travelId": 1,
  "travelGroupId": 2,
  "travelerIds": [5]
}
```

**Result**: 3 travelers total, each gets €150.00

## Database Migration

Migration file: `08-add-flight-cost-fields.yaml`

**Changes**:
1. Add `booking_reference` column to `expenses`
2. Add `flight_company` column to `expenses`
3. Add `travel_group_id` column to `expenses`
4. Add `manual_override` column to `expense_splits`
5. Add foreign key constraint from `expenses.travel_group_id` to `travel_groups.id`

**Rollback Support**: Full rollback provided in migration file

## Future Enhancements

1. **Accommodation Costs**: Similar feature for hotels/accommodation
2. **Bulk Import**: Import flight costs from CSV/Excel
3. **Currency Conversion**: Automatic conversion when flight is in different currency
4. **Split History**: Track changes to splits over time
5. **Email Notifications**: Notify travelers of their assigned costs
6. **Payment Tracking**: Track who has paid their share
7. **Multi-leg Flights**: Support for connecting flights with different costs
8. **Group Discounts**: Apply percentage discounts to group bookings

## Notes

- The feature uses BigDecimal for precise financial calculations
- Remainder handling ensures total always matches (added to first traveler)
- Manual overrides are persistent and survive recalculations
- All monetary amounts are stored with 2 decimal places
- The feature integrates with existing expense and expense split system
- Travel group membership is determined at creation time (not dynamic)
