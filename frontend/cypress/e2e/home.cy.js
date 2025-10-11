describe('Home Page', () => {
  beforeEach(() => {
    cy.visit('/')
  })

  it('should load the home page', () => {
    cy.contains('Travel Manager').should('be.visible')
  })

  it('should display welcome message', () => {
    cy.contains('Welcome to Travel Manager').should('be.visible')
  })

  it('should show all main features', () => {
    cy.contains('Travel Groups').should('be.visible')
    cy.contains('Travels').should('be.visible')
    cy.contains('Travelers').should('be.visible')
    cy.contains('Expenses').should('be.visible')
  })

  it('should display feature descriptions', () => {
    cy.contains('Organize travels by groups').should('be.visible')
    cy.contains('Create and manage travel plans').should('be.visible')
    cy.contains('Track personal information').should('be.visible')
    cy.contains('Manage travel expenses').should('be.visible')
  })

  it('should show getting started steps', () => {
    cy.contains('Getting Started').should('be.visible')
    cy.contains('Create a Travel Group').should('be.visible')
    cy.contains('Add a new Travel').should('be.visible')
    cy.contains('Add Travelers').should('be.visible')
    cy.contains('Track Expenses').should('be.visible')
  })
})
