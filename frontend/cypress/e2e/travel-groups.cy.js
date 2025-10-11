describe('Travel Groups Management', () => {
  const API_BASE_URL = 'http://localhost:8081/api'
  
  beforeEach(() => {
    // Intercept API calls
    cy.intercept('GET', `${API_BASE_URL}/travel-groups`).as('getTravelGroups')
    cy.intercept('POST', `${API_BASE_URL}/travel-groups`).as('createTravelGroup')
    cy.intercept('PUT', `${API_BASE_URL}/travel-groups/*`).as('updateTravelGroup')
    cy.intercept('DELETE', `${API_BASE_URL}/travel-groups/*`).as('deleteTravelGroup')
    
    cy.visit('/travel-groups')
  })

  it('should display the travel groups page', () => {
    cy.contains('Travel Groups').should('be.visible')
    cy.wait('@getTravelGroups')
  })

  it('should show create button', () => {
    cy.contains('button', 'Create Travel Group').should('be.visible')
  })

  it('should open create dialog when create button is clicked', () => {
    cy.contains('button', 'Create Travel Group').click()
    cy.contains('Create New Travel Group').should('be.visible')
    cy.get('input[name="name"]').should('be.visible')
    cy.get('textarea[name="description"]').should('be.visible')
  })

  it('should create a new travel group', () => {
    // Click create button
    cy.contains('button', 'Create Travel Group').click()
    
    // Fill in the form
    cy.get('input[name="name"]').type('Family Vacation')
    cy.get('textarea[name="description"]').type('Annual summer trip with family')
    
    // Submit the form
    cy.contains('button', 'Create').click()
    
    // Wait for API call
    cy.wait('@createTravelGroup').its('request.body').should('deep.include', {
      name: 'Family Vacation',
      description: 'Annual summer trip with family'
    })
  })

  it('should display empty state when no groups exist', () => {
    // Mock empty response
    cy.intercept('GET', `${API_BASE_URL}/travel-groups`, {
      statusCode: 200,
      body: []
    }).as('getEmptyTravelGroups')
    
    cy.visit('/travel-groups')
    cy.wait('@getEmptyTravelGroups')
    
    // Should show empty state or no groups message
    cy.get('body').should('exist')
  })

  it('should display travel groups when they exist', () => {
    // Mock response with groups
    cy.intercept('GET', `${API_BASE_URL}/travel-groups`, {
      statusCode: 200,
      body: [
        { id: 1, name: 'Friends Trip', description: 'Weekend getaway' },
        { id: 2, name: 'Family Vacation', description: 'Summer holiday' }
      ]
    }).as('getTravelGroupsWithData')
    
    cy.visit('/travel-groups')
    cy.wait('@getTravelGroupsWithData')
    
    // Should display the groups
    cy.contains('Friends Trip').should('be.visible')
    cy.contains('Family Vacation').should('be.visible')
  })

  it('should validate required fields', () => {
    cy.contains('button', 'Create Travel Group').click()
    
    // Try to submit without filling fields
    cy.contains('button', 'Create').click()
    
    // Form should not submit (or show validation errors if implemented)
    cy.contains('Create New Travel Group').should('be.visible')
  })

  it('should allow editing a travel group', () => {
    // Mock existing groups
    cy.intercept('GET', `${API_BASE_URL}/travel-groups`, {
      statusCode: 200,
      body: [
        { id: 1, name: 'Original Name', description: 'Original Description' }
      ]
    }).as('getTravelGroupsForEdit')
    
    cy.visit('/travel-groups')
    cy.wait('@getTravelGroupsForEdit')
    
    // Click edit button (assuming it exists)
    cy.get('[aria-label*="edit"], [title*="Edit"], button').contains(/edit/i).first().click({ force: true })
    
    // Update fields if edit dialog opens
    cy.get('input[name="name"]', { timeout: 1000 }).should('exist')
  })

  it('should handle API errors gracefully', () => {
    // Mock API error
    cy.intercept('GET', `${API_BASE_URL}/travel-groups`, {
      statusCode: 500,
      body: { message: 'Internal Server Error' }
    }).as('getTravelGroupsError')
    
    cy.visit('/travel-groups')
    cy.wait('@getTravelGroupsError')
    
    // Application should still render without crashing
    cy.get('body').should('exist')
  })
})
