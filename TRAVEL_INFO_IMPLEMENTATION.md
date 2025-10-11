# Travel Information Feature Implementation

## Overview
This document describes the implementation of enhanced travel information features, including country/city selection, Wikipedia links, currency, and official language display.

## Changes Summary

### Backend Changes

#### 1. Database Schema (New Migration)
**File:** `backend/src/main/resources/db/changelog/changes/04-add-travel-info-fields.yaml`

Added new fields to the `travels` table:
- `country` (VARCHAR 255) - Country name
- `city` (VARCHAR 255) - City name
- `wikipedia_link` (VARCHAR 500) - Wikipedia URL for the city
- `currency` (VARCHAR 100) - Country currency information
- `official_language` (VARCHAR 255) - Country's official language

#### 2. Entity Updates
**File:** `backend/src/main/java/com/travelmanager/entity/Travel.java`

Added new fields to the Travel entity:
```java
private String country;
private String city;
@Column(name = "wikipedia_link")
private String wikipediaLink;
private String currency;
@Column(name = "official_language")
private String officialLanguage;
```

#### 3. DTO Updates
**File:** `backend/src/main/java/com/travelmanager/dto/TravelDTO.java`

Updated TravelDTO to include the new fields for API communication.

#### 4. New Services

**WikipediaService** (`backend/src/main/java/com/travelmanager/service/WikipediaService.java`)
- Searches for Wikipedia pages using the Wikipedia OpenSearch API
- Automatically finds and stores Wikipedia links for cities
- Handles API failures gracefully (returns null if unavailable)

**CountryInfoService** (`backend/src/main/java/com/travelmanager/service/CountryInfoService.java`)
- Fetches country information from the REST Countries API
- Retrieves currency information (name and symbol)
- Retrieves official language
- Handles API failures gracefully

#### 5. Service Updates
**File:** `backend/src/main/java/com/travelmanager/service/TravelService.java`

Updated TravelService to:
- Integrate WikipediaService and CountryInfoService
- Automatically fetch Wikipedia links when a city is provided
- Automatically fetch currency and language when a country is provided
- Update these fields on travel creation and modification

#### 6. Unit Tests
Added comprehensive unit tests for the new services:
- `WikipediaServiceTest.java` - Tests Wikipedia link lookup
- `CountryInfoServiceTest.java` - Tests country information retrieval

### Frontend Changes

#### 1. Countries Data
**File:** `frontend/src/data/countries.js`

Created a comprehensive list of 195+ countries for the dropdown selector.

#### 2. TravelList Component Updates
**File:** `frontend/src/components/TravelList.js`

Major enhancements to the travel list component:

**Form Updates:**
- Replaced plain text "Destination" field with searchable country dropdown using Material-UI Autocomplete
- Added new "City" text field
- Kept legacy "Destination" field for backward compatibility (marked as deprecated)

**Display Enhancements:**
- **Country Flag Display**: Added `getCountryFlag()` function that converts country names to flag emojis
- **Wikipedia Links**: Display clickable Wikipedia link icon next to city names
- **Currency Display**: Shows currency information when available
- **Language Display**: Shows official language when available

**Mobile View (Card):**
- Country displayed with flag emoji
- City with Wikipedia link icon (if available)
- Currency and language information
- Maintains backward compatibility with legacy destination field

**Desktop View (Table):**
- Reorganized columns to show "Country/City" and "Info" (currency/language)
- Country flag displayed inline with country name
- Wikipedia link icon next to city name
- All information properly formatted and aligned

#### 3. Dependencies
Added Material-UI components:
- `Autocomplete` - For searchable country dropdown
- `Link` - For Wikipedia links
- `LinkIcon` - Icon for Wikipedia links

## API Integration

### External APIs Used

1. **Wikipedia OpenSearch API**
   - Endpoint: `https://en.wikipedia.org/w/api.php`
   - Used to find Wikipedia pages for cities
   - Returns URL to the Wikipedia article

2. **REST Countries API**
   - Endpoint: `https://restcountries.com/v3.1`
   - Used to fetch country information
   - Returns currency and language information

Both services handle API failures gracefully and return null if the data is unavailable.

## Features Implemented

### ✅ Creating a Travel
1. User selects country from searchable dropdown
2. User enters city name
3. System automatically:
   - Fetches Wikipedia link for the city
   - Fetches currency information for the country
   - Fetches official language for the country
4. All information is stored in the database

### ✅ Displaying Travels
1. Country flag is displayed (using flag emoji)
2. Wikipedia link is shown as a clickable icon next to the city name
3. Currency information is displayed
4. Official language is displayed
5. Works on both mobile (card view) and desktop (table view)

### ✅ Editing a Travel
1. Country dropdown pre-populated with existing value
2. City field pre-populated with existing value
3. On save, Wikipedia link, currency, and language are refreshed

## Backward Compatibility

- Legacy "destination" field is retained in both database and UI
- Existing travels without country/city data will continue to work
- New field "destination (legacy)" is marked as deprecated in the form

## Testing

### Backend Tests
- ✅ All existing tests pass (except 1 pre-existing E2E test failure unrelated to our changes)
- ✅ New unit tests for WikipediaService
- ✅ New unit tests for CountryInfoService
- ✅ Backend compiles successfully

### Frontend Tests
- ✅ Frontend builds successfully without errors
- ✅ All React components compile correctly
- ✅ Material-UI integration verified

## Database Migration

The database migration is handled automatically by Liquibase when the application starts. The new fields are added as nullable columns to maintain backward compatibility.

To apply the migration:
```bash
# Start the backend application
cd backend
mvn spring-boot:run
```

## Usage Example

### Creating a new travel:
1. Click "Add Travel"
2. Enter travel name (e.g., "Summer Vacation")
3. Select country from dropdown (e.g., "France")
4. Enter city (e.g., "Paris")
5. Select dates and other information
6. Click "Create"

Result:
- Travel is created with country: France
- City: Paris
- Wikipedia link: https://en.wikipedia.org/wiki/Paris
- Currency: Euro (€)
- Official Language: French
- Flag: 🇫🇷 displayed next to country name

## Known Limitations

1. External API calls may fail if:
   - APIs are down or blocked
   - Network connectivity issues
   - Rate limiting is applied
   
   In these cases, the fields will be null, but the travel creation will still succeed.

2. Wikipedia links are only for English Wikipedia
3. Country flag emojis depend on browser/system support

## Future Enhancements

Potential improvements for future versions:
- Cache API responses to reduce external calls
- Support multiple languages for Wikipedia links
- Add city autocomplete with suggestions
- Add more country information (capital, timezone, etc.)
- Add validation for city names against a database
