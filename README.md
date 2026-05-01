# Multi-database Spring Boot demo

This repository contains:

- a Spring Boot application with shared `Customer` and `Order` models
- separate example controllers/services/repositories for `MySQL`, `MongoDB`, `Redis`, `Neo4j`, `TimescaleDB`, and `Qdrant`
- one Docker Compose file per database under `docker/<database>/docker-compose.yml`

## Setup

The runtime is split per database.

The application now runs with **one active database backend at a time**, selected by a Spring profile.

Supported profiles:

- `mysql`
- `mongodb`
- `redis`
- `neo4j`
- `timescaledb`
- `qdrant`

If no profile is provided, the app defaults to `mysql`.

## Project layout

- `docker/mysql/docker-compose.yml`
- `docker/mongodb/docker-compose.yml`
- `docker/redis/docker-compose.yml`
- `docker/neo4j/docker-compose.yml`
- `docker/timescaledb/docker-compose.yml`
- `docker/qdrant/docker-compose.yml`
- `src/main/java/org/example/` - Spring Boot app
- `src/main/resources/application.yml` - connection settings and active profile defaults

## Start exactly one database

Then start only the database you want to use.

### MySQL

```powershell
docker compose -f docker/mysql/docker-compose.yml up -d
docker compose -f docker/mysql/docker-compose.yml ps
```

### MongoDB

```powershell
docker compose -f docker/mongodb/docker-compose.yml up -d
docker compose -f docker/mongodb/docker-compose.yml ps
```

### Redis

```powershell
docker compose -f docker/redis/docker-compose.yml up -d
docker compose -f docker/redis/docker-compose.yml ps
```

### Neo4j

```powershell
docker compose -f docker/neo4j/docker-compose.yml up -d
docker compose -f docker/neo4j/docker-compose.yml ps
```

### TimescaleDB

```powershell
docker compose -f docker/timescaledb/docker-compose.yml up -d
docker compose -f docker/timescaledb/docker-compose.yml ps
```

### Qdrant vector database

```powershell
docker compose -f docker/qdrant/docker-compose.yml up -d
docker compose -f docker/qdrant/docker-compose.yml ps
```

## Run the Spring Boot app against the selected database

Use the matching Spring profile.

### IntelliJ IDEA shared run configurations

The project now includes shared IntelliJ run configurations under `.run/`:

- `Databases - MySQL`
- `Databases - MongoDB`
- `Databases - Redis`
- `Databases - Neo4j`
- `Databases - TimescaleDB`
- `Databases - Qdrant`

Open the run configuration dropdown in IntelliJ and select the matching one for the database you started.
These configurations already set the correct Spring profile, so you do not need to add VM options manually.

### Maven

```powershell
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
mvn spring-boot:run -Dspring-boot.run.profiles=mongodb
mvn spring-boot:run -Dspring-boot.run.profiles=redis
mvn spring-boot:run -Dspring-boot.run.profiles=neo4j
mvn spring-boot:run -Dspring-boot.run.profiles=timescaledb
mvn spring-boot:run -Dspring-boot.run.profiles=qdrant
```

### Packaged jar

```powershell
java -jar target/Databases-1.0-SNAPSHOT.jar --spring.profiles.active=mysql
java -jar target/Databases-1.0-SNAPSHOT.jar --spring.profiles.active=mongodb
java -jar target/Databases-1.0-SNAPSHOT.jar --spring.profiles.active=redis
java -jar target/Databases-1.0-SNAPSHOT.jar --spring.profiles.active=neo4j
java -jar target/Databases-1.0-SNAPSHOT.jar --spring.profiles.active=timescaledb
java -jar target/Databases-1.0-SNAPSHOT.jar --spring.profiles.active=qdrant
```

## API behavior

The app exposes:

- `GET /api` - shows the active database and available endpoints
- `GET /api/generateData` - inserts 20 random customers and 200 random orders into the active backend
- `GET /api/examples/active` - shows active example metadata
- `POST /api/examples/active/customers-orders`
- `GET /api/examples/active/customers/{customerId}`

It also exposes the profile-specific controller path for the selected backend only:

- `POST /api/examples/{database}/customers-orders`
- `GET /api/examples/{database}/customers/{customerId}`

Example: if you start the app with profile `redis`, only the Redis-specific controller is registered and `/api/examples/redis/...` is available.

## SQL schema initialization

The SQL backends now use plain JDBC schema initialization on startup:

- `mysql` creates the `customers` and `orders` tables if they do not already exist when the app starts with the `mysql` profile
- `timescaledb` creates the base `customers` and `orders` tables with JDBC, then applies the TimescaleDB extension, hypertable conversion, and supporting index on startup

`MongoDB`, `Redis`, `Neo4j`, and `Qdrant` do not use SQL schema initialization because they use different storage models.

## Sample request body

```json
{
  "customer": {
    "name": "Alice Johnson",
    "email": "alice@example.com"
  },
  "orders": [
    {
      "description": "Starter order",
      "totalAmount": 49.99
    },
    {
      "description": "Renewal order",
      "totalAmount": 19.50
    }
  ]
}
```

## Example call

Run MySQL, then start the app with the `mysql` profile, then:

```powershell
$body = @'
{
  "customer": {
    "name": "Alice Johnson",
    "email": "alice@example.com"
  },
  "orders": [
    {
      "description": "Starter order",
      "totalAmount": 49.99
    },
    {
      "description": "Renewal order",
      "totalAmount": 19.50
    }
  ]
}
'@

Invoke-RestMethod -Method Post -Uri "http://localhost:8081/api/examples/active/customers-orders" -ContentType "application/json" -Body $body
```

Fetch the same customer after replacing the ID:

```powershell
Invoke-RestMethod "http://localhost:8081/api/examples/active/customers/cust-REPLACE_ME"
```

## Default ports

- Spring Boot app: `8081`
- MySQL: `3306`
- MongoDB: `27017`
- Redis: `6379`
- Neo4j Browser: `7474`
- Neo4j Bolt: `7687`
- TimescaleDB: `5432`
- Qdrant HTTP API: `6333`
- Qdrant gRPC: `6334`

## Qdrant note

`Qdrant` is used as the vector database backend in this project.
The example stores customers and orders as vector points with their business fields saved in payloads, and queries them back by ID or `customerId` payload filters over the HTTP API.

## Stop the database you started

Examples:

```powershell
docker compose -f docker/mysql/docker-compose.yml down
docker compose -f docker/mongodb/docker-compose.yml down
docker compose -f docker/redis/docker-compose.yml down
docker compose -f docker/neo4j/docker-compose.yml down
docker compose -f docker/timescaledb/docker-compose.yml down
docker compose -f docker/qdrant/docker-compose.yml down
```

To remove persisted data too, add `-v`.

