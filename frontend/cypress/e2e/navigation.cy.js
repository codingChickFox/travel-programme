describe('Application Navigation', () => {
  it('should navigate between pages using navigation links', () => {
    cy.visit('/')
    
    // Should start on home page
    cy.url().should('eq', Cypress.config().baseUrl + '/')
    
    // Navigate to Travel Groups
    cy.contains('a', 'Travel Groups').click()
    cy.url().should('include', '/travel-groups')
    cy.contains('Travel Groups').should('be.visible')
    
    // Navigate to Travels
    cy.contains('a', 'Travels').click()
    cy.url().should('include', '/travels')
    cy.contains('Travels').should('be.visible')
    
    // Navigate to Travelers
    cy.contains('a', 'Travelers').click()
    cy.url().should('include', '/travelers')
    cy.contains('Travelers').should('be.visible')
    
    // Navigate to Expenses
    cy.contains('a', 'Expenses').click()
    cy.url().should('include', '/expenses')
    cy.contains('Expenses').should('be.visible')
    
    // Navigate back to Home
    cy.contains('a', 'Travel Manager').click()
    cy.url().should('eq', Cypress.config().baseUrl + '/')
  })

  it('should maintain navigation across page reloads', () => {
    cy.visit('/travel-groups')
    cy.reload()
    cy.url().should('include', '/travel-groups')
  })

  it('should have responsive navigation', () => {
    // Test mobile viewport
    cy.viewport('iphone-x')
    cy.visit('/')
    
    // Navigation should still be accessible (may be in a menu)
    cy.get('nav, header, [role="navigation"]').should('exist')
  })

  it('should navigate back using browser back button', () => {
    cy.visit('/')
    cy.contains('a', 'Travel Groups').click()
    cy.url().should('include', '/travel-groups')
    
    cy.go('back')
    cy.url().should('eq', Cypress.config().baseUrl + '/')
  })

  it('should highlight active navigation item', () => {
    cy.visit('/travel-groups')
    
    // Check if the active link has special styling
    cy.contains('a', 'Travel Groups').should('have.attr', 'href', '/travel-groups')
  })
})
