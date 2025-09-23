describe('User Authentication Flow', () => {
  beforeEach(() => {
    cy.visit('/')
  })

  it('should redirect to login page when not authenticated', () => {
    cy.url().should('include', '/login')
    cy.get('[data-cy="login-title"]').should('be.visible')
  })

  it('should display login form with required fields', () => {
    cy.get('[data-cy="username-input"]').should('be.visible')
    cy.get('[data-cy="password-input"]').should('be.visible')
    cy.get('[data-cy="login-button"]').should('be.visible')
    cy.get('[data-cy="register-link"]').should('be.visible')
  })

  it('should show validation errors for empty fields', () => {
    cy.get('[data-cy="login-button"]').click()
    cy.get('[data-cy="error-message"]').should('be.visible')
  })

  it('should show error for invalid credentials', () => {
    cy.get('[data-cy="username-input"]').type('invaliduser')
    cy.get('[data-cy="password-input"]').type('wrongpassword')
    cy.get('[data-cy="login-button"]').click()
    cy.get('[data-cy="error-message"]').should('contain', 'Invalid')
  })

  it('should successfully login with valid credentials', () => {
    cy.login('testuser', 'password123')
    cy.url().should('include', '/dashboard')
    cy.get('[data-cy="dashboard-title"]').should('contain', 'Dashboard')
  })

  it('should navigate to registration page', () => {
    cy.get('[data-cy="register-link"]').click()
    cy.url().should('include', '/register')
    cy.get('[data-cy="register-title"]').should('be.visible')
  })

  it('should register a new user successfully', () => {
    cy.get('[data-cy="register-link"]').click()
    cy.get('[data-cy="username-input"]').type('newuser')
    cy.get('[data-cy="email-input"]').type('newuser@example.com')
    cy.get('[data-cy="password-input"]').type('password123')
    cy.get('[data-cy="confirm-password-input"]').type('password123')
    cy.get('[data-cy="register-button"]').click()
    cy.get('[data-cy="success-message"]').should('contain', 'registered')
  })

  it('should show error for duplicate username', () => {
    cy.get('[data-cy="register-link"]').click()
    cy.get('[data-cy="username-input"]').type('testuser')
    cy.get('[data-cy="email-input"]').type('different@example.com')
    cy.get('[data-cy="password-input"]').type('password123')
    cy.get('[data-cy="confirm-password-input"]').type('password123')
    cy.get('[data-cy="register-button"]').click()
    cy.get('[data-cy="error-message"]').should('contain', 'already taken')
  })

  it('should logout successfully', () => {
    cy.login()
    cy.logout()
    cy.url().should('include', '/login')
  })
})
