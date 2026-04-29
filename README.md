# Playwright Java Project

A Maven-based project for browser automation testing using [Playwright](https://playwright.dev/java/) and Java.

## Prerequisites

- Java 11 or higher
- Maven 3.6.0 or higher
- Git (optional)

## Project Structure

```
.
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── com/playwright/utils/
│   │   │   │   └── PlaywrightUtils.java          (Shared utilities)
│   │   │   └── com/craigslist/pages/
│   │   │       └── HousingPage.java              (Page Object Model)
│   │   └── resources/
│   │       └── logback.xml                       (Logging config)
│   └── test/java/
│       ├── com/playwright/tests/
│       │   └── ExampleTest.java                  (Example test)
│       └── com/craigslist/tests/
│           └── HousingPageSortingTest.java       (CraigsList tests)
├── pom.xml
├── README.md                                     (This file)
└── .gitignore
```

## Setup

### 1. Install Project Dependencies

Run Maven to download all dependencies:

```bash
mvn clean install
```

This will:
- Install Playwright
- Install Chromium, Firefox, and WebKit browsers
- Install testing frameworks (JUnit, TestNG)
- Install logging libraries

### 2. Verify Setup

```bash
mvn test
```

## Running Tests

### Run all tests:
```bash
mvn test
```

### Run a specific test class:
```bash
mvn test -Dtest=ExampleTest
```

### Run a specific test method:
```bash
mvn test -Dtest=ExampleTest#testNavigateToWebsite
```

## Available Browsers

Playwright supports three browsers:

```java
// Chromium
Playwright playwright = Playwright.create();
browser = playwright.chromium().launch();

// Firefox
browser = playwright.firefox().launch();

// WebKit
browser = playwright.webkit().launch();
```

## Configuration

### Launch Options

```java
BrowserType.LaunchOptions options = new BrowserType.LaunchOptions()
    .setHeadless(false)  // Show browser window
    .setSlowMo(100);     // Slow down actions by 100ms

Browser browser = playwright.chromium().launch(options);
```

## Dependencies

- **Playwright**: Browser automation library
- **JUnit 4**: Testing framework
- **TestNG**: Alternative testing framework
- **SLF4J + Logback**: Logging

## Generating Reports

To generate a test report:

```bash
mvn clean test
```

### Running CraigsList Tests

```bash
# Run all CraigsList housing sorting tests
mvn test -Dtest=HousingPageSortingTest

# Run specific test
mvn test -Dtest=HousingPageSortingTest#testDefaultSortOptionsAvailable

# Run with detailed output
mvn test -Dtest=HousingPageSortingTest -e -X
```

### Test Coverage

The test suite validates:
- Default sort options (price ⬆, price ⬇, newest)
- Price ascending sort functionality
- Price descending sort functionality
- Expanded sort options after search (price, upcoming, relevant)

### Architecture

- **Page Object Model**: `com.craigslist.pages.HousingPage`
- **Test Implementation**: `com.craigslist.tests.HousingPageSortingTest`
- **Pattern**: Separates test logic from UI implementation for maintainability

## Troubleshooting

### Browsers not installed
```bash
mvn test
```

This will automatically install the required browsers.

### Port conflicts
Ensure no other applications are using ports 3000-9999 for Playwright.

### Platform-specific issues
- **macOS**: May need to install Xcode Command Line Tools
- **Linux**: May need additional dependencies (see Playwright docs)
- **Windows**: Should work out of the box

## Resources

- [Playwright Java Documentation](https://playwright.dev/java/)
- [Maven Documentation](https://maven.apache.org/)
- [JUnit Documentation](https://junit.org/)