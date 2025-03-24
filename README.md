# Backend Configuration

This project uses Spring Boot with PostgreSQL as the database and HikariCP as the connection pool.
 - 📌 Database Configuration

The application is configured to connect to a PostgreSQL database using the following environment variables:

spring.datasource.url=jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver

    DB_HOST: PostgreSQL server address

    DB_PORT: PostgreSQL server port (default: 5432)

    DB_NAME: Database name

    DB_USERNAME: PostgreSQL username

    DB_PASSWORD: PostgreSQL password

Using environment variables makes the application more flexible and secure.
 - 🔥 JPA and Hibernate Configuration

The application uses Hibernate for entity management and Object Relational Mapping (ORM).

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

    ddl-auto=update: Automatically updates the database schema based on entity definitions

    show-sql=true: Displays executed SQL queries in the console

    format_sql=true: Formats SQL queries for better readability

    PostgreSQLDialect: Specifies PostgreSQL as the SQL dialect

 - ⚡ Connection Pool Optimization with HikariCP

The application uses HikariCP, a high-performance connection pool, to improve database connection management and performance.

spring.datasource.hikari.minimumIdle=5
spring.datasource.hikari.maximumPoolSize=10
spring.datasource.hikari.auto-commit=true
spring.datasource.hikari.connection-timeout=30000

    minimumIdle=5: Minimum number of idle connections in the pool

    maximumPoolSize=10: Maximum number of simultaneous connections

    auto-commit=true: Enables auto-commit for transactions

    connection-timeout=30000: Connection timeout (30 seconds)

 - 🌍 Server Startup

By default, the server starts on port 8080 and can be accessed at:

http://localhost:8080/

If needed, the port can be changed in application.properties:

server.port=9090
