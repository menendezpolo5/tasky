{
  "component": {
    "devServer": {
      "framework": "angular",
      "bundler": "webpack"
    },
    "specPattern": "**/*.cy.ts"
  },
  "e2e": {
    "baseUrl": "http://localhost:4200",
    "specPattern": "cypress/e2e/**/*.cy.{js,jsx,ts,tsx}",
    "supportFile": "cypress/support/e2e.ts",
    "viewportWidth": 1280,
    "viewportHeight": 720,
    "defaultCommandTimeout": 10000,
    "requestTimeout": 10000,
    "responseTimeout": 10000,
    "video": false,
    "screenshotOnRunFailure": true,
    "trashAssetsBeforeRuns": true
  },
  "env": {
    "apiUrl": "http://localhost:8080/api"
  },
  "reporter": "junit",
  "reporterOptions": {
    "mochaFile": "cypress/results/results-[hash].xml",
    "toConsole": true
  }
}
