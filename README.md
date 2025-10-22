# Crewmeister FX Backend Coding Challenge - Solution by Emna Ben Jazia

## Overview

This project implements a **foreign exchange rate microservice** as part of the Crewmeister Java Coding Challenge.

It is built with **Java 11** and **Spring Boot 2.4**, and provides a clean, layered architecture to load, store, and serve historical exchange rate data from the **Deutsche Bundesbank**.

At startup, the system ingests local CSV files containing historical exchange rates into an in-memory H2 database, then exposes a REST API that allows:

- Listing all available currencies.
- Retrieving all available rates for a certain date.
- Retrieving all available rates for all available currencies and all available dates.
- Retrieving exchange rate for a given currency and date.
- Converting amounts to EUR or between currencies for a particular day.

## Getting Started

**1. Clone the repository**

```
git clone https://github.com/emnaxbenjazia/Crewmeister-BE-Challenge-Solution-EmnaBenJazia.git
```

**2. Build and run the application**

`mvn clean spring-boot:run`

**3. Access the service**

Base URL:

[http://localhost:8080/api](http://localhost:8080/api)

**4. Access the H2 in-memory database**

URL: [http://localhost:8080/h2](http://localhost:8080/h2)

JDBC URL: jdbc:h2:mem:fxdb

Username: sa

Password: (leave blank)

## Architecture

### Features

- Clean architecture, SOLID-compliant
- DTO mapping → no entity leakage in API
- BigDecimal math with `MathContext(18)` precision
- Automatic data ingestion and update on startup
- Ready for future live API updates or scheduled refresh

### Controller Layer

**Class:** `CurrencyController`

**Package:** `com.crewmeister.cmcodingchallenge.controller`

The controller exposes the public REST endpoints under `/api/**`.

It delegates all business logic to service classes and focuses on input validation and response formatting.

### Service Layer

**Packages:**

`service` : interfaces defining core business operations.

`service.impl` : concrete implementations with transactional logic.

**Currency Service:**

- Handles currency ingestion and listing.
- Ensures no duplicate currencies are saved.

**CurrencyRate Service:**

- Core of the rate-handling logic:
    - Ingests parsed rates into H2.
    - Retrieves rates by date or currency.
    - Fetches new/missing data via Bundesbank API.
- Handles conversion operations.

### Provider Layer

**provider.api:**

**BundesbankApiClient:** interface defining methods for live updates. **BundesbankApiClientImpl:** HTTP client implementation; fetches CSVs from Bundesbank REST endpoints and triggers parsing via `BundesbankCsvParser`.

**provider.csv:**

**BundesbankCsvParser:** shared parser for both historical (local) and live (API) data. **BundesbankDataProvider:** orchestrates initial data loading from the /resources/data/ directory at application startup.

**provider.model:**

**ParsedCurrencyData**, **ParsedRateData:** immutable POJOs representing intermediate parsed data before persistence.

### Database Layer

- In-memory H2, PostgreSQL mode
- ORM: Spring Data JPA + Hibernate
- Auto-seeded with official ECB exchange-rate data on startup
- **Entities**:
    - Currency: stores ISO 3-letter code and description (country + latest date of update for the currencies no longer available)
    - CurrencyRate: Stores the exchange rate for a specific date and currency.
- **Repositories**:
    - CurrencyRepository: handles CRUD on currency entities.
    - CurrencyRateRepository: providers custom queries for fetching rates.

Data is initially loaded from CSV files (`/src/main/resources/data/`) via the `DataLoader` component, then persisted into H2 for fast in-memory access. After local data ingestion, the DataLoader triggers the data updating process by fetching recent rates from the Bundesbank API directly.

## **Endpoints Implemented**

- **GET /api/currencies**
    
    Returns a list of all supported currencies.
    
    Response: Array of currency objects (code, description).
    
- **GET /api/rates**
    
    Returns all exchange rates for a specific date or the latest available date if none is provided.
    
    Parameters:
    
    • date (optional, format: YYYY-MM-DD)
    
- **GET /api/rates/{currencyCode}**
    
    Returns the exchange rate for a specific currency on a given date.
    
    Parameters:
    
    • currencyCode (path parameter, “USD”)
    
    • date (optional, format: YYYY-MM-DD, defaults to latest)
    
- **GET /api/rates/all**
    
    Returns all stored exchange rates across all available dates.
    
    Useful for bulk data queries or debugging.
    
- **GET /api/convert**
    
    Converts an amount between two currencies.
    
    Parameters:
    
    • from (required) – source currency code
    
    • to (optional) – target currency code (defaults to EUR if omitted)
    
    • amount (required) – amount to convert
    
    • date (optional, format: YYYY-MM-DD, defaults to latest available date)
    
    Response: A numeric value representing the converted amount.
    

## Tests:

- **BundesbankCsvParserTest**
    
    Verifies correct parsing of Bundesbank CSV files and rate data.
    
    Ensures that currency metadata and exchange rate values are extracted accurately from CSV content and that invalid lines are skipped gracefully.
    
- **CurrencyServiceImplTest**
    
    Tests the currency ingestion and retrieval logic.
    
    Confirms that new currencies are saved only once and that listing all currencies throws an exception if none are found.
    
- **CurrencyRateServiceImplTest**
    
    Validates all major business logic related to exchange rates.
    
    Tests include rate ingestion, conversion accuracy, rate retrieval by date, and proper handling of invalid or missing parameters (e.g., empty currency codes or negative amounts).
    
- **CurrencyControllerTest**
    
    Simulates API requests to verify controller-to-service interactions.
    
    Checks that all endpoints (`/currencies`, `/rates`, `/rates/all`, `/rates/{currency}`, `/convert`) return expected results and handle errors correctly.
    

**Running the Tests:**

mvn -Dtest=BundesbankCsvParserTest test

mvn -Dtest=CurrencyServiceImplTest test

mvn -Dtest=CurrencyRateServiceImplTest test

mvn -Dtest=CurrencyControllerTest test

## **SOLID Principles Implementation**

**S - Single Responsibility Principle (SRP)**

Each class has exactly **one defined responsibility**, and the data flow is handled by independent components.

The provider layer is a good example for this:

- `BundesbankDataProvider` is responsible **only for providing** local CSV data.
- `BundesbankCsvParser` is responsible **only for parsing** those CSV files into structured objects.
- `BundesbankApiClientImpl` is responsible **only for fetching** new or missing exchange rate data from the Bundesbank API.
- Controllers, services, repositories, and mappers each handle a single layer of logic — API, business, persistence, and transformation respectively.

### **O - Open/Closed Principle (OCP)**

The system is **open for extension, but closed for modification.**

- For example, if we want to ingest data in another format (JSON instead of CSV), a new parser class such as `BundesbankJsonParser` could be added **without modifying** existing service logic.

### **L - Liskov Substitution Principle (LSP)**

All interfaces can be replaced by any compatible implementation **without breaking the system.**

- Controllers depend on service interfaces (`CurrencyService`, `CurrencyRateService`).
- Services depend on repository interfaces (`CurrencyRepository`, `CurrencyRateRepository`) and provider interfaces (`BundesbankApiClient`).

This ensures that if new implementations are introduced, the system will behave correctly as long as they respect the same contracts.

### **I - Interface Segregation Principle (ISP)**

Each interface defines **only the methods relevant to its domain.**

- `CurrencyService` focuses exclusively on currency operations.
- `CurrencyRateService` handles rate and conversion logic.
- `BundesbankApiClient` defines only API-fetching methods.

### **D - Dependency Inversion Principle (DIP)**

High-level modules depend on **abstractions**, not concrete classes.

- Controllers depend on abstract service interfaces, not their implementations.
- Services depend on provider interfaces.
- All dependencies are injected through constructors rather than being instantiated manually.

## **Design Patterns Used**

1. **Singleton Pattern:** Spring manages all beans (@Service, @Repository, @Controller, @Component) as singletons by default → Each component is instantiated once per application context and shared across the system. This provides global consistency for services and repositories without manual singleton implementation.
2. **Repository Pattern:** Data access is abstracted through dedicated repository interfaces (`CurrencyRepository`, `CurrencyRateRepository`) that extend `JpaRepository`. This isolates database logic from the business layer, allowing developers to swap or modify the persistence layer without affecting other parts of the system.
3. **Mapper Pattern:** Mapper classes (`CurrencyMapper`, `CurrencyRateMapper`) act as **adapters** between internal JPA entities and external DTOs.
4.  **DTO Pattern:** DTOs (`CurrencyDto`, `CurrencyRateDto`) encapsulate data for transfer between layers, separating the **domain model** from the **presentation layer**.
5. **Builder Pattern:** Lombok’s `@Builder` annotation implements the **Builder pattern** for entities like `Currency` and `CurrencyRate`.

## Future Improvements

- Add integration tests using `@SpringBootTest` with the H2 database to validate end-to-end data flow.
- Extend the provider layer to support alternative data formats (JSON or XML) from Bundesbank.
- Enable users to visualize the historical progression of a specific currency’s exchange rate against the Euro.
- Add caching for frequently requested rates to improve performance.

## Thank you for the opportunity :)