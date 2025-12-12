# Event Intelligence Engine

A Polyglot Event Intelligence Engine built with **Java**, **Scala**, **Kotlin**, and **Clojure**,
orchestrated by **Spring Boot**.

## Architecture

The system demonstrates a multi-language architecture running on the JVM:

1. **Core (Scala)**: Defines immutable domain events (`UserSignupEvent`, `TransactionEvent`,
   `DeviceReadingEvent`).
2. **Service (Kotlin)**: Provides enrichment logic (scoring, normalization).
3. **Rule Engine (Clojure)**: Evaluates dynamic business rules.
4. **App (Java/Spring Boot)**: Orchestrates the flow and exposes REST APIs.

## Modules

- `core`: Scala module containing domain models (`com.sam.core`).
- `service`: Kotlin module for event enrichment (`com.sam.service`).
- `rule-engine`: Clojure module for rule evaluation (`com.sam.rules`).
- `app`: Spring Boot application and Main entry point (`com.sam.app`).

## Requirements

- Java 21
- Gradle 8+ (Wrapper included)

## Build & Run

### Build

```bash
./gradlew build
```

### Run

```bash
./gradlew bootRun
```

### Docker

```bash
docker build . -t event-engine
docker run -p 8080:8080 event-engine
```

## API Usage

The application exposes endpoints at `http://localhost:8080/events`.

### 1. Signup Event

```bash
curl -X POST -H "Content-Type: application/json" \
  -d '{"signupId":"1", "name":"Sam", "email":"sam@freemail.com", "country":"HighRiskLand"}' \
  http://localhost:8080/events/signup
```

### 2. Transaction Event

```bash
curl -X POST -H "Content-Type: application/json" \
  -d '{"transactionId":"tx123", "amount":1500.0, "currency":"EUR", "merchant":"Uber", "paymentMethod":"CC", "userId":"user1"}' \
  http://localhost:8080/events/transaction
```

### 3. Device Reading

```bash
curl -X POST -H "Content-Type: application/json" \
  -d '{"deviceId":"d1", "readingType":"temp", "numericValue":95.5}' \
  http://localhost:8080/events/device
```
