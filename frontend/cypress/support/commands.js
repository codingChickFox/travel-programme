// ***********************************************
// This example commands.js shows you how to
// create various custom commands and overwrite
// existing commands.
//
// For more comprehensive examples of custom
// commands please read more here:
// https://on.cypress.io/custom-commands
// ***********************************************

// Custom command to clear API data (if needed)
Cypress.Commands.add('resetDatabase', () => {
  // This could be implemented to call a test endpoint to reset the database
  // For now, we'll assume the database is reset between test runs
  cy.log('Database reset (mock)')
})

// Custom command to wait for API response
Cypress.Commands.add('waitForApi', (apiPath) => {
  cy.intercept(apiPath).as('apiCall')
  cy.wait('@apiCall')
})
