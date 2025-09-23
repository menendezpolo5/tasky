describe('API Integration Tests', () => {
  let authToken: string

  beforeEach(() => {
    // Login and get auth token
    cy.request('POST', `${Cypress.env('apiUrl')}/auth/login`, {
      usernameOrEmail: 'testuser',
      password: 'password123'
    }).then((response) => {
      expect(response.status).to.eq(200)
      authToken = response.body.token
    })
  })

  it('should authenticate user via API', () => {
    cy.request('POST', `${Cypress.env('apiUrl')}/auth/login`, {
      usernameOrEmail: 'testuser',
      password: 'password123'
    }).then((response) => {
      expect(response.status).to.eq(200)
      expect(response.body).to.have.property('token')
      expect(response.body).to.have.property('type', 'Bearer')
      expect(response.body).to.have.property('username', 'testuser')
    })
  })

  it('should register new user via API', () => {
    const userData = {
      username: 'apitestuser',
      email: 'apitest@example.com',
      password: 'password123'
    }

    cy.request('POST', `${Cypress.env('apiUrl')}/auth/register`, userData).then((response) => {
      expect(response.status).to.eq(201)
      expect(response.body).to.have.property('message', 'User registered successfully')
      expect(response.body).to.have.property('username', 'apitestuser')
    })
  })

  it('should validate JWT token', () => {
    cy.request('POST', `${Cypress.env('apiUrl')}/auth/validate`, {
      token: authToken
    }).then((response) => {
      expect(response.status).to.eq(200)
      expect(response.body).to.have.property('valid', true)
      expect(response.body).to.have.property('username', 'testuser')
    })
  })

  it('should get user tasks via API', () => {
    cy.request({
      method: 'GET',
      url: `${Cypress.env('apiUrl')}/tasks`,
      headers: {
        'Authorization': `Bearer ${authToken}`
      }
    }).then((response) => {
      expect(response.status).to.eq(200)
      expect(response.body).to.have.property('tasks')
      expect(response.body).to.have.property('count')
    })
  })

  it('should create task via API', () => {
    const taskData = {
      title: 'API Test Task',
      description: 'Task created via API test',
      status: 'PENDING',
      assignedUserId: 1
    }

    cy.request({
      method: 'POST',
      url: `${Cypress.env('apiUrl')}/tasks`,
      headers: {
        'Authorization': `Bearer ${authToken}`,
        'Content-Type': 'application/json'
      },
      body: taskData
    }).then((response) => {
      expect(response.status).to.eq(201)
      expect(response.body).to.have.property('title', 'API Test Task')
      expect(response.body).to.have.property('status', 'PENDING')
    })
  })

  it('should update task via API', () => {
    // First create a task
    const taskData = {
      title: 'Task to Update',
      description: 'Original description',
      status: 'PENDING',
      assignedUserId: 1
    }

    cy.request({
      method: 'POST',
      url: `${Cypress.env('apiUrl')}/tasks`,
      headers: {
        'Authorization': `Bearer ${authToken}`,
        'Content-Type': 'application/json'
      },
      body: taskData
    }).then((createResponse) => {
      const taskId = createResponse.body.id
      
      // Then update it
      const updateData = {
        title: 'Updated Task Title',
        description: 'Updated description',
        status: 'IN_PROGRESS',
        assignedUserId: 1
      }

      cy.request({
        method: 'PUT',
        url: `${Cypress.env('apiUrl')}/tasks/${taskId}`,
        headers: {
          'Authorization': `Bearer ${authToken}`,
          'Content-Type': 'application/json'
        },
        body: updateData
      }).then((updateResponse) => {
        expect(updateResponse.status).to.eq(200)
        expect(updateResponse.body).to.have.property('title', 'Updated Task Title')
        expect(updateResponse.body).to.have.property('status', 'IN_PROGRESS')
      })
    })
  })

  it('should delete task via API', () => {
    // First create a task
    const taskData = {
      title: 'Task to Delete',
      description: 'This task will be deleted',
      status: 'PENDING',
      assignedUserId: 1
    }

    cy.request({
      method: 'POST',
      url: `${Cypress.env('apiUrl')}/tasks`,
      headers: {
        'Authorization': `Bearer ${authToken}`,
        'Content-Type': 'application/json'
      },
      body: taskData
    }).then((createResponse) => {
      const taskId = createResponse.body.id
      
      // Then delete it
      cy.request({
        method: 'DELETE',
        url: `${Cypress.env('apiUrl')}/tasks/${taskId}`,
        headers: {
          'Authorization': `Bearer ${authToken}`
        }
      }).then((deleteResponse) => {
        expect(deleteResponse.status).to.eq(200)
        expect(deleteResponse.body).to.have.property('message', 'Task deleted successfully')
      })
    })
  })

  it('should get task statistics via API', () => {
    cy.request({
      method: 'GET',
      url: `${Cypress.env('apiUrl')}/tasks/statistics`,
      headers: {
        'Authorization': `Bearer ${authToken}`
      }
    }).then((response) => {
      expect(response.status).to.eq(200)
      expect(response.body).to.have.property('PENDING')
      expect(response.body).to.have.property('IN_PROGRESS')
      expect(response.body).to.have.property('COMPLETED')
      expect(response.body).to.have.property('CANCELLED')
    })
  })

  it('should handle unauthorized requests', () => {
    cy.request({
      method: 'GET',
      url: `${Cypress.env('apiUrl')}/tasks`,
      failOnStatusCode: false
    }).then((response) => {
      expect(response.status).to.eq(401)
    })
  })

  it('should handle invalid token', () => {
    cy.request({
      method: 'GET',
      url: `${Cypress.env('apiUrl')}/tasks`,
      headers: {
        'Authorization': 'Bearer invalid-token'
      },
      failOnStatusCode: false
    }).then((response) => {
      expect(response.status).to.eq(401)
    })
  })
})
