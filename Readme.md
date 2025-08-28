# Todo API (Spring Boot 3 + JPA + MySQL)

Simple RESTful API for managing todo items. Supports create, read, update, delete (CRUD), pagination/sorting, optional full-text search over title/description, and JPA auditing for createdAt/updatedAt.

Features
- CRUD endpoints under /api/v1/todos
- Pagination and sorting (Spring Data Pageable)
- Optional search by title/description (?search=)
- Validation on inputs (title required, max lengths)
- Auditing fields: createdAt, updatedAt
- 80%+ unit test coverage with JUnit 5, Mockito, MockMvc, JaCoCo

Tech stack
- Java 17+, Spring Boot 3, Spring Web
- Spring Data JPA (Hibernate)
- MySQL (H2 for tests)
- Jakarta Validation
- Lombok (optional)
- JUnit 5, Mockito, Spring Test (MockMvc)
- JaCoCo for coverage

Prerequisites
- Java 17 (or 21)
- Maven 3.9+
- MySQL 8+ or Docker (to run MySQL via docker-compose)
- Optional: IDE with annotation processing enabled if you use Lombok

Project setup
1) Clone and build
- mvn clean package

2) Configure database (development)
- The app reads DB settings from environment variables with sensible defaults:
    - DB_HOST (default: localhost)
    - DB_PORT (default: 3306)
    - DB_NAME (default: tododb)
    - DB_USERNAME (default: todo)
    - DB_PASSWORD (default: todo)
- See src/main/resources/application.properties for full configuration.

3) Start a local MySQL (option A: Docker)
- Create docker-compose.yml in the project root with:
  version: "3.8"
  services:
  mysql:
  image: mysql:8.0
  container_name: todo-mysql
  environment:
  MYSQL_DATABASE: tododb
  MYSQL_USER: todo
  MYSQL_PASSWORD: todo
  MYSQL_ROOT_PASSWORD: root
  ports:
  - "3306:3306"
  healthcheck:
  test: ["CMD", "mysqladmin", "ping", "-h", "127.0.0.1", "-u", "root", "-proot"]
  interval: 5s
  timeout: 5s
  retries: 10
- Start:
  docker compose up -d

3) Start a local MySQL (option B: existing MySQL)
- Create the database and user if needed:
  CREATE DATABASE tododb;
  CREATE USER 'todo'@'%' IDENTIFIED BY 'todo';
  GRANT ALL PRIVILEGES ON tododb.* TO 'todo'@'%';
  FLUSH PRIVILEGES;

Run the application
- Optionally export env vars (if not using defaults):
  export DB_HOST=localhost
  export DB_PORT=3306
  export DB_NAME=tododb
  export DB_USERNAME=todo
  export DB_PASSWORD=todo
- Start the app:
  mvn spring-boot:run
- The API will be available at:
  http://localhost:8080/api/v1/todos

API usage (curl examples)
- Create a todo
  curl -i -X POST http://localhost:8080/api/v1/todos \
  -H "Content-Type: application/json" \
  -d '{ "title": "Buy milk", "description": "2% organic" }'
- Get by id
  curl -s http://localhost:8080/api/v1/todos/1
- List with pagination/sorting (defaults: page=0, size=20, sort=createdAt,desc)
  curl -s "http://localhost:8080/api/v1/todos?page=0&size=10&sort=title,asc"
- List with search
  curl -s "http://localhost:8080/api/v1/todos?search=milk&page=0&size=5"
- Update
  curl -s -X PUT http://localhost:8080/api/v1/todos/1 \
  -H "Content-Type: application/json" \
  -d '{ "title": "Buy oat milk", "description": "Unsweetened" }'
- Delete
  curl -i -X DELETE http://localhost:8080/api/v1/todos/1

Testing and coverage
- Tests use an in-memory H2 database via a test profile to avoid connecting to MySQL.
- Ensure you have:
    - H2 test dependency in pom.xml
    - src/test/resources/application-test.properties with H2 settings
    - @ActiveProfiles("test") on the SpringBootTest (contextLoads) if present
- Run tests and generate coverage report:
  mvn clean verify
- Open the HTML report:
  target/site/jacoco/index.html

Common scripts
- Build jar:
  mvn clean package
- Run jar:
  java -jar target/todo-api-0.0.1-SNAPSHOT.jar
- Run only unit tests:
  mvn -Dtest='*Test' test

Configuration notes
- application.properties defaults to:
    - spring.jpa.hibernate.ddl-auto=update (development convenience)
    - Show SQL in logs (dev). Turn off in production.
- For production:
    - Prefer database migrations (e.g., Flyway)
    - Set ddl-auto=validate or none
    - Use strong DB credentials via environment variables or a secrets manager
    - Configure connection pool sizes and timeouts appropriately

Troubleshooting
- MySQL connection errors (Communications link failure, Cannot create PoolableConnectionFactory):
    - Ensure MySQL is running and reachable on DB_HOST:DB_PORT
    - Verify credentials and DB_NAME exist
    - If using Docker on macOS/Windows, confirm port 3306 is not in use
- Context test fails with Hibernate errors:
    - Use the test profile with H2 as described above
- Validation errors on POST/PUT:
    - Ensure title is provided and within 255 characters

License
- MIT or your preferred license (add a LICENSE file if needed)


- Was it easy to complete the task using AI?

Fairly easy
- How long did task take you to complete? (Please be honest, we need it to gather anonymized statistics)  
close to the 1:30 hour mark
- Was the code ready to run after generation? What did you have to change to make it usable?  
had to ask for a regeneration of a test that was faulty
- Which challenges did you face during completion of the task?  
Using Epam DIAL, the code boxes did not wrap the code correctly most of the time, so had to manually copy from the chat.log file, that was better organized. Otherwise, there was no setback at any point except for a small error on a test
- Which specific prompts you learned as a good practice to complete the task?  
Using a prompt for chatGPT to plan its own course of action is quite useful, in that way the LLM did not lose focus or context at any point