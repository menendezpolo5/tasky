describe('Task Management Flow', () => {
  beforeEach(() => {
    cy.login('testuser', 'password123')
  })

  it('should display dashboard with task list', () => {
    cy.get('[data-cy="dashboard-title"]').should('contain', 'Dashboard')
    cy.get('[data-cy="task-list"]').should('be.visible')
    cy.get('[data-cy="add-task-button"]').should('be.visible')
  })

  it('should create a new task', () => {
    const taskTitle = 'New Test Task'
    cy.createTask(taskTitle, 'This is a test task description')
    cy.get('[data-cy="task-list"]').should('contain', taskTitle)
  })

  it('should edit an existing task', () => {
    const originalTitle = 'Original Task'
    const updatedTitle = 'Updated Task'
    
    cy.createTask(originalTitle)
    cy.get('[data-cy="task-list"]').contains(originalTitle).parent().find('[data-cy="edit-task-button"]').click()
    cy.get('[data-cy="task-title-input"]').clear().type(updatedTitle)
    cy.get('[data-cy="save-task-button"]').click()
    cy.get('[data-cy="task-list"]').should('contain', updatedTitle)
    cy.get('[data-cy="task-list"]').should('not.contain', originalTitle)
  })

  it('should delete a task', () => {
    const taskTitle = 'Task to Delete'
    cy.createTask(taskTitle)
    cy.deleteTask(taskTitle)
  })

  it('should filter tasks by status', () => {
    cy.createTask('Pending Task')
    cy.get('[data-cy="status-filter"]').select('PENDING')
    cy.get('[data-cy="task-list"]').should('contain', 'Pending Task')
    
    cy.get('[data-cy="status-filter"]').select('COMPLETED')
    cy.get('[data-cy="task-list"]').should('not.contain', 'Pending Task')
  })

  it('should update task status', () => {
    const taskTitle = 'Status Update Task'
    cy.createTask(taskTitle)
    
    cy.get('[data-cy="task-list"]').contains(taskTitle).parent().find('[data-cy="status-select"]').select('IN_PROGRESS')
    cy.get('[data-cy="task-list"]').contains(taskTitle).parent().should('contain', 'IN_PROGRESS')
    
    cy.get('[data-cy="task-list"]').contains(taskTitle).parent().find('[data-cy="status-select"]').select('COMPLETED')
    cy.get('[data-cy="task-list"]').contains(taskTitle).parent().should('contain', 'COMPLETED')
  })

  it('should display task statistics', () => {
    cy.createTask('Task 1')
    cy.createTask('Task 2')
    
    cy.get('[data-cy="task-statistics"]').should('be.visible')
    cy.get('[data-cy="pending-count"]').should('contain', '2')
    cy.get('[data-cy="completed-count"]').should('contain', '0')
  })

  it('should handle empty task list', () => {
    cy.get('[data-cy="empty-task-message"]').should('be.visible')
    cy.get('[data-cy="add-task-button"]').should('be.visible')
  })

  it('should validate task form fields', () => {
    cy.get('[data-cy="add-task-button"]').click()
    cy.get('[data-cy="save-task-button"]').click()
    cy.get('[data-cy="validation-error"]').should('be.visible')
  })

  it('should search tasks by title', () => {
    cy.createTask('Searchable Task')
    cy.createTask('Another Task')
    
    cy.get('[data-cy="search-input"]').type('Searchable')
    cy.get('[data-cy="task-list"]').should('contain', 'Searchable Task')
    cy.get('[data-cy="task-list"]').should('not.contain', 'Another Task')
  })
})
