# Happy Hour API

A Spring Boot backend API for managing restaurants and their happy hour offerings. This application helps users find nearby restaurants with active happy hour promotions.

## Features

- Restaurant management (CRUD operations)
- Happy Hour management (CRUD operations)
- Find restaurants by location (using geocoding)
- Find restaurants with active happy hours
- Filter happy hours by type (discount, two-for-one) and target (food, drinks, both)
- Time zone awareness for global restaurants

## Technology Stack

- **Language**: Kotlin
- **Framework**: Spring Boot 3.x
- **Database**: PostgreSQL
- **ORM**: Spring Data JPA
- **Database Migration**: Flyway
- **API Documentation**: Swagger/OpenAPI 3
- **Testing**: JUnit 5, Mockito
- **Geocoding**: Google Maps API
- **Build Tool**: Gradle (Kotlin DSL)

## Architecture

The application follows a three-layer architecture with Domain-Driven Design principles:

- **Domain Layer**: Contains the core business logic, entities, and repository interfaces
- **Application Layer**: Contains DTOs, controllers, and application services
- **Infrastructure Layer**: Contains repository implementations, external service integrations, and configurations

## Getting Started

### Prerequisites

- JDK 17+
- PostgreSQL 12+
- Gradle 7.6+

### Configuration

Edit the `application.properties` file in the `src/main/resources` directory:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/happyhour
spring.datasource.username=your_username
spring.datasource.password=your_password
google.maps.api.key=your_google_maps_api_key
```

### Building and Running

```bash
# Build the project
./gradlew build

# Run the application
./gradlew bootRun
```

The application will start on http://localhost:8080 by default.

### API Documentation

Once the application is running, you can access the Swagger UI documentation at:

```
http://localhost:8080/swagger-ui.html
```

## Testing

The application includes both unit tests and integration tests:

```bash
# Run all tests
./gradlew test

# Run unit tests only
./gradlew test --tests "com.jg.happyhour.domain.*"

# Run integration tests only
./gradlew test --tests "com.jg.happyhour.application.controller.*IntegrationTest"
```

## Database Schema

The database schema is managed through Flyway migrations. The initial schema creates the following tables:

- `restaurants`: Stores restaurant information
- `restaurant_working_hours`: Stores restaurant working hours
- `happy_hours`: Stores happy hour promotions
- `happy_hour_schedules`: Stores happy hour time schedules

## API Endpoints

### Restaurants

- `GET /api/restaurants`: Get all restaurants
- `GET /api/restaurants/{id}`: Get restaurant by ID
- `POST /api/restaurants`: Create a new restaurant
- `PUT /api/restaurants/{id}`: Update an existing restaurant
- `DELETE /api/restaurants/{id}`: Delete a restaurant
- `GET /api/restaurants/nearby`: Get nearby restaurants
- `GET /api/restaurants/happy-hours`: Get restaurants with active happy hours
- `GET /api/restaurants/nearby-happy-hours`: Get nearby restaurants with active happy hours

### Happy Hours

- `GET /api/happy-hours`: Get all happy hours
- `GET /api/happy-hours/{id}`: Get happy hour by ID
- `GET /api/happy-hours/restaurant/{restaurantId}`: Get happy hours by restaurant
- `POST /api/happy-hours`: Create a new happy hour
- `PUT /api/happy-hours/{id}`: Update an existing happy hour
- `DELETE /api/happy-hours/{id}`: Delete a happy hour
- `GET /api/happy-hours/active`: Get active happy hours
- `GET /api/happy-hours/restaurant/{restaurantId}/active`: Get active happy hours for a restaurant
- `GET /api/happy-hours/filter`: Filter happy hours by offer type and target

## License

This project is licensed under the Apache License 2.0. 