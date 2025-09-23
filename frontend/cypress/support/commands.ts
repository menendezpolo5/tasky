// ***********************************************
// This example commands.ts shows you how to
// create various custom commands and overwrite
// existing commands.
//
// For more comprehensive examples of custom
// commands please read more here:
// https://on.cypress.io/custom-commands
// ***********************************************

// Custom command for user login
Cypress.Commands.add('login', (username = 'testuser', password = 'password123') => {
  cy.visit('/login')
  cy.get('[data-cy="username-input"]').type(username)
  cy.get('[data-cy="password-input"]').type(password)
  cy.get('[data-cy="login-button"]').click()
  cy.url().should('include', '/dashboard')
  cy.get('[data-cy="dashboard-title"]').should('be.visible')
})

// Custom command for user logout
Cypress.Commands.add('logout', () => {
  cy.get('[data-cy="logout-button"]').click()
  cy.url().should('include', '/login')
})

// Custom command for creating a task
Cypress.Commands.add('createTask', (title: string, description = 'Test task description') => {
  cy.get('[data-cy="add-task-button"]').click()
  cy.get('[data-cy="task-title-input"]').type(title)
  cy.get('[data-cy="task-description-input"]').type(description)
  cy.get('[data-cy="save-task-button"]').click()
  cy.get('[data-cy="task-list"]').should('contain', title)
})

// Custom command for deleting a task
Cypress.Commands.add('deleteTask', (title: string) => {
  cy.get('[data-cy="task-list"]').contains(title).parent().find('[data-cy="delete-task-button"]').click()
  cy.get('[data-cy="confirm-delete-button"]').click()
  cy.get('[data-cy="task-list"]').should('not.contain', title)
})

// Custom command for API testing
Cypress.Commands.add('apiRequest', (method: string, endpoint: string, body?: any) => {
  return cy.request({
    method,
    url: `${Cypress.env('apiUrl')}${endpoint}`,
    body,
    headers: {
      'Content-Type': 'application/json'
    }
  })
})
