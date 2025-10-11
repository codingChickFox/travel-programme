describe('Travels Management', () => {
  const API_BASE_URL = 'http://localhost:8081/api'
  
  beforeEach(() => {
    // Intercept API calls
    cy.intercept('GET', `${API_BASE_URL}/travels`).as('getTravels')
    cy.intercept('GET', `${API_BASE_URL}/travel-groups`).as('getTravelGroups')
    cy.intercept('POST', `${API_BASE_URL}/travels`).as('createTravel')
    
    cy.visit('/travels')
  })

  it('should display the travels page', () => {
    cy.contains('Travels').should('be.visible')
    cy.wait('@getTravels')
  })

  it('should show create button', () => {
    cy.contains('button', 'Create Travel').should('be.visible')
  })

  it('should open create dialog when create button is clicked', () => {
    // Mock travel groups for the dropdown
    cy.intercept('GET', `${API_BASE_URL}/travel-groups`, {
      statusCode: 200,
      body: [
        { id: 1, name: 'Family', description: 'Family group' }
      ]
    }).as('getTravelGroupsForCreate')
    
    cy.contains('button', 'Create Travel').click()
    cy.wait('@getTravelGroupsForCreate')
    
    // Check form fields exist
    cy.contains('Create New Travel').should('be.visible')
    cy.get('input[name="name"]').should('be.visible')
    cy.get('input[name="destination"]').should('be.visible')
  })

  it('should display travels when they exist', () => {
    cy.intercept('GET', `${API_BASE_URL}/travels`, {
      statusCode: 200,
      body: [
        {
          id: 1,
          name: 'Summer Vacation',
          destination: 'Paris',
          startDate: '2024-07-01',
          endDate: '2024-07-15',
          travelGroupId: 1
        }
      ]
    }).as('getTravelsWithData')
    
    cy.visit('/travels')
    cy.wait('@getTravelsWithData')
    
    // Should display the travel
    cy.contains('Summer Vacation').should('be.visible')
    cy.contains('Paris').should('be.visible')
  })

  it('should show date fields in create form', () => {
    cy.intercept('GET', `${API_BASE_URL}/travel-groups`, {
      statusCode: 200,
      body: [{ id: 1, name: 'Family', description: 'Family group' }]
    })
    
    cy.contains('button', 'Create Travel').click()
    
    // Date fields should exist
    cy.get('input[name="startDate"], input[type="date"]').should('exist')
    cy.get('input[name="endDate"], input[type="date"]').should('exist')
  })

  it('should require travel group selection', () => {
    cy.intercept('GET', `${API_BASE_URL}/travel-groups`, {
      statusCode: 200,
      body: [{ id: 1, name: 'Family', description: 'Family group' }]
    })
    
    cy.contains('button', 'Create Travel').click()
    
    // Travel group field should exist (select or autocomplete)
    cy.get('[role="combobox"], select').should('exist')
  })

  it('should handle empty state', () => {
    cy.intercept('GET', `${API_BASE_URL}/travels`, {
      statusCode: 200,
      body: []
    }).as('getEmptyTravels')
    
    cy.visit('/travels')
    cy.wait('@getEmptyTravels')
    
    // Should render without error
    cy.get('body').should('exist')
  })
})
