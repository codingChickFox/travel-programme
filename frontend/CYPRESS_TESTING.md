# Frontend Testing with Cypress

This document describes the Cypress E2E testing strategy for the Travel Manager frontend application.

## Overview

Cypress is used for end-to-end testing of the React frontend application. It provides a comprehensive testing framework that simulates real user interactions and validates the UI behavior.

## Setup

### Installation

Cypress is already installed as a dev dependency:

```bash
npm install --save-dev cypress
```

### Configuration

Cypress configuration is defined in `cypress.config.js`:

```javascript
{
  baseUrl: 'http://localhost:3000',
  specPattern: 'cypress/e2e/**/*.cy.{js,jsx,ts,tsx}',
  video: false,
  screenshotOnRunFailure: true,
  viewportWidth: 1280,
  viewportHeight: 720
}
```

## Running Tests

### Prerequisites

Before running Cypress tests, ensure:
1. Backend API is running on `http://localhost:8081/api`
2. Frontend dev server is running on `http://localhost:3000`

Start the backend:
```bash
cd backend
mvn spring-boot:run
```

Start the frontend:
```bash
cd frontend
npm start
```

### Run Cypress Tests

**Interactive Mode (Cypress Test Runner)**:
```bash
npm run cypress:open
```

**Headless Mode**:
```bash
npm run cypress:run
# or
npm run test:e2e
```

**Headed Mode (see browser)**:
```bash
npm run test:e2e:headed
```

**Run Specific Test File**:
```bash
npx cypress run --spec "cypress/e2e/home.cy.js"
```

## Test Structure

```
frontend/
├── cypress/
│   ├── e2e/                      # E2E test files
│   │   ├── home.cy.js           # Home page tests
│   │   ├── navigation.cy.js     # Navigation tests
│   │   ├── travel-groups.cy.js  # Travel groups CRUD tests
│   │   └── travels.cy.js        # Travels management tests
│   ├── fixtures/                 # Test data files
│   └── support/                  # Custom commands and configuration
│       ├── commands.js          # Custom Cypress commands
│       └── e2e.js              # Global configuration
└── cypress.config.js             # Cypress configuration
```

## Test Coverage

### 1. Home Page Tests (`home.cy.js`)

Tests the landing page functionality:
- Page loads correctly
- Welcome message is displayed
- All main features are shown
- Feature descriptions are visible
- Getting started steps are present

**Example**:
```javascript
it('should load the home page', () => {
  cy.visit('/')
  cy.contains('Travel Manager').should('be.visible')
})
```

### 2. Navigation Tests (`navigation.cy.js`)

Tests application routing and navigation:
- Navigate between pages using links
- URL changes correctly
- Page reloads maintain state
- Responsive navigation works
- Browser back/forward buttons work
- Active navigation highlighting

**Example**:
```javascript
it('should navigate between pages', () => {
  cy.visit('/')
  cy.contains('a', 'Travel Groups').click()
  cy.url().should('include', '/travel-groups')
})
```

### 3. Travel Groups Tests (`travel-groups.cy.js`)

Tests travel groups management functionality:
- Display travel groups page
- Show create button
- Open create dialog
- Create new travel group with API mocking
- Display empty state
- Display groups when they exist
- Validate required fields
- Edit travel groups
- Handle API errors gracefully

**Example**:
```javascript
it('should create a new travel group', () => {
  cy.contains('button', 'Create Travel Group').click()
  cy.get('input[name="name"]').type('Family Vacation')
  cy.get('textarea[name="description"]').type('Annual summer trip')
  cy.contains('button', 'Create').click()
  cy.wait('@createTravelGroup')
})
```

### 4. Travels Tests (`travels.cy.js`)

Tests travel management functionality:
- Display travels page
- Show create button
- Open create dialog with travel groups
- Display travels when they exist
- Date field validation
- Travel group selection requirement
- Handle empty state

**Example**:
```javascript
it('should display travels when they exist', () => {
  cy.intercept('GET', '/api/travels', {
    body: [{ id: 1, name: 'Summer Trip', destination: 'Paris' }]
  })
  cy.visit('/travels')
  cy.contains('Summer Trip').should('be.visible')
})
```

## API Mocking

Cypress provides powerful API mocking capabilities using `cy.intercept()`:

### Mock GET Request
```javascript
cy.intercept('GET', 'http://localhost:8081/api/travel-groups', {
  statusCode: 200,
  body: [
    { id: 1, name: 'Family', description: 'Family group' }
  ]
}).as('getTravelGroups')
```

### Mock POST Request
```javascript
cy.intercept('POST', 'http://localhost:8081/api/travel-groups', {
  statusCode: 201,
  body: { id: 1, name: 'New Group', description: 'Description' }
}).as('createTravelGroup')
```

### Wait for API Call
```javascript
cy.wait('@getTravelGroups')
```

### Verify Request Body
```javascript
cy.wait('@createTravelGroup').its('request.body').should('deep.include', {
  name: 'Family Vacation',
  description: 'Annual summer trip'
})
```

## Custom Commands

Custom Cypress commands are defined in `cypress/support/commands.js`:

### resetDatabase
```javascript
cy.resetDatabase() // Reset test data between tests
```

### waitForApi
```javascript
cy.waitForApi('/travel-groups') // Wait for specific API call
```

## Best Practices

### 1. Use Data Attributes for Selectors
```javascript
// Good
cy.get('[data-testid="create-button"]').click()

// Avoid
cy.get('.btn-primary').click() // Too brittle
```

### 2. Wait for Elements Before Interacting
```javascript
cy.get('input[name="name"]').should('be.visible').type('Test')
```

### 3. Use Aliases for Repeated Selectors
```javascript
cy.get('.travel-group-list').as('groupList')
cy.get('@groupList').should('have.length', 3)
```

### 4. Mock API Calls for Reliability
```javascript
cy.intercept('GET', '/api/travel-groups', { fixture: 'travel-groups.json' })
```

### 5. Clean Up Between Tests
```javascript
beforeEach(() => {
  cy.visit('/')
  cy.intercept('GET', '/api/*').as('apiCall')
})
```

### 6. Use Descriptive Test Names
```javascript
// Good
it('should create a new travel group with valid data', () => {})

// Bad
it('test 1', () => {})
```

### 7. Test User Workflows, Not Implementation
```javascript
// Good - tests user behavior
it('should allow user to create and view a travel group', () => {
  cy.visit('/')
  cy.contains('Travel Groups').click()
  cy.contains('Create Travel Group').click()
  cy.get('input[name="name"]').type('New Group')
  cy.contains('button', 'Save').click()
  cy.contains('New Group').should('be.visible')
})

// Avoid - tests implementation details
it('should call createTravelGroup service method', () => {})
```

## Debugging Tests

### Open DevTools
Press `F12` or right-click and select "Inspect" in the Cypress Test Runner.

### Use cy.debug()
```javascript
cy.get('button').debug().click()
```

### Use cy.pause()
```javascript
cy.visit('/')
cy.pause() // Pause test execution
cy.contains('button').click()
```

### Take Screenshots
```javascript
cy.screenshot('my-screenshot')
```

### Enable Logging
```javascript
cy.log('About to click submit button')
cy.get('button[type="submit"]').click()
```

## Continuous Integration

For CI/CD pipelines, run tests in headless mode:

```bash
# In CI environment
npm run test:e2e
```

### Example GitHub Actions Configuration
```yaml
- name: Run Cypress Tests
  run: |
    npm run start & 
    npx wait-on http://localhost:3000
    npm run test:e2e
```

## Common Issues and Solutions

### Issue: "baseUrl" is not accessible
**Solution**: Ensure the frontend dev server is running before starting tests.

### Issue: Tests timing out
**Solution**: Increase timeout in test or use `cy.wait()` appropriately.

```javascript
cy.get('button', { timeout: 10000 }).should('be.visible')
```

### Issue: Element not interactable
**Solution**: Wait for element to be visible and stable:

```javascript
cy.get('button').should('be.visible').should('not.be.disabled').click()
```

### Issue: API calls failing
**Solution**: Mock API calls or ensure backend is running:

```javascript
cy.intercept('GET', '/api/travel-groups', { body: [] })
```

## Test Maintenance

- Review and update tests when features change
- Remove obsolete tests
- Keep tests independent and isolated
- Use fixtures for test data
- Regular cleanup of screenshots and videos

## Resources

- [Cypress Documentation](https://docs.cypress.io)
- [Best Practices](https://docs.cypress.io/guides/references/best-practices)
- [API Testing](https://docs.cypress.io/guides/guides/network-requests)
- [Cypress Examples](https://example.cypress.io)

## Test Metrics

Current test coverage:
- **Home Page**: 6 tests
- **Navigation**: 5 tests
- **Travel Groups**: 9 tests
- **Travels**: 7 tests
- **Total E2E Tests**: 27+ tests

## Next Steps

- [ ] Add tests for Travelers management
- [ ] Add tests for Expenses management
- [ ] Add visual regression testing
- [ ] Add accessibility testing
- [ ] Integrate with CI/CD pipeline
- [ ] Add code coverage reporting
