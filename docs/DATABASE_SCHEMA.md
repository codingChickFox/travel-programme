# Database Schema

The Travel Manager application uses PostgreSQL as its database and manages schema changes through Liquibase migrations.

## Main Entities

The application uses the following main entities:

### TravelGroup

Groups for organizing travels (friends, family, same household, etc.)

**Key Fields:**
- `id` - Primary key
- `name` - Group name (e.g., "Friends", "Family")
- `description` - Optional description

### Travel

Travel plans with dates and destinations

**Key Fields:**
- `id` - Primary key
- `name` - Travel name (e.g., "Barcelona 2025")
- `destination` - Travel destination
- `startDate` - Start date of the travel
- `endDate` - End date of the travel
- `travelGroupId` - Foreign key to TravelGroup

### Traveler

Personal information and travel documents

**Key Fields:**
- `id` - Primary key
- `firstName` - Traveler's first name
- `lastName` - Traveler's last name
- `email` - Email address (encrypted)
- `phoneNumber` - Phone number (encrypted)
- `dateOfBirth` - Date of birth
- `passportNumber` - Passport number (encrypted)
- `passportExpiryDate` - Passport expiry date
- `idCardNumber` - ID card number (encrypted)
- `idCardExpiryDate` - ID card expiry date
- `travelId` - Foreign key to Travel

**Note**: Sensitive fields (email, phoneNumber, passportNumber, idCardNumber) are automatically encrypted at rest using AES-256 encryption. See [ENCRYPTION.md](ENCRYPTION.md) for more details.

### Expense

Travel expenses with categories

**Key Fields:**
- `id` - Primary key
- `description` - Expense description
- `amount` - Expense amount
- `category` - Expense category (FLIGHT, HOTEL, CAR_RENTAL, FOOD, ACTIVITY, OTHER)
- `expenseDate` - Date of the expense
- `travelId` - Foreign key to Travel

### ExpenseSplit

Cost splitting among travelers

**Key Fields:**
- `id` - Primary key
- `expenseId` - Foreign key to Expense
- `travelerId` - Foreign key to Traveler
- `amount` - Split amount for this traveler

## Entity Relationships

```
TravelGroup (1) ──< (many) Travel
Travel (1) ──< (many) Traveler
Travel (1) ──< (many) Expense
Expense (1) ──< (many) ExpenseSplit
Traveler (1) ──< (many) ExpenseSplit
```

## Database Migrations

The application uses Liquibase for database schema management. Migrations are automatically applied on application startup.

### Migration Files

Migration files are located in `backend/src/main/resources/db/changelog/`

### Creating a New Migration

1. Create a new changeset file in `backend/src/main/resources/db/changelog/changes/`
2. Add the changeset to `db.changelog-master.yaml`
3. Start the application - Liquibase will automatically apply the new migration

For more details, see [DATABASE_MIGRATIONS.md](DATABASE_MIGRATIONS.md)

## Database Configuration

The application uses PostgreSQL 15 with the following default configuration:

- **Database**: `travelmanager`
- **Port**: 5432
- **User**: `postgres`
- **Password**: `postgres` (change in production!)

Configuration is managed in `backend/src/main/resources/application.yml` and can be overridden with environment variables.

## Data Encryption

Personal and sensitive data is encrypted at rest:

- Email addresses
- Phone numbers
- Passport numbers
- ID card numbers

Encryption is performed automatically by JPA converters using AES-256 encryption. See [ENCRYPTION.md](ENCRYPTION.md) for complete documentation.

## Security Considerations

- Change default database credentials in production
- Set `ENCRYPTION_SECRET_KEY` environment variable for data encryption
- Enable SSL connections to the database in production
- Regular database backups are recommended
- Consider implementing database access audit logging for compliance
