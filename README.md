# Spring Boot annotations with JPA

A Java 17 / Spring Boot example application that demonstrates the annotations in this guide with working endpoints and beans. It provides a book CRUD API backed by Spring Data JPA and an in-memory H2 database.

## Run it

With Java 17+ and Maven installed:

```bash
mvn spring-boot:run
```

The database starts empty and is cleared when the application stops. The H2 console is available at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:booksdb`, user: `sa`, blank password).

To activate the development-only greeting bean:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Run the integration tests with `mvn test`.

## Examples

### Book API

```text
GET    /api/books                    List books
GET    /api/books/{id}               Get one book
GET    /api/books/by-author?author=  Search authors (case-insensitive, partial match)
POST   /api/books                    Create a book
PUT    /api/books/{id}               Replace a book's fields
PATCH  /api/books/{id}/title         Change only its title
DELETE /api/books/{id}               Delete a book
```

POST and PUT accept:

```json
{
  "title": "Dune",
  "author": "Frank Herbert",
  "isbn": "9780441013593"
}
```

PATCH accepts `{"title":"Dune Messiah"}`. Blank or overlong fields receive `400 Bad Request`; duplicate ISBNs receive `409 Conflict`; unknown IDs receive `404 Not Found`. API errors are returned as JSON by the centralized advice.

### Other annotation demonstrations

- `GET /about` renders an HTML template through an MVC `@Controller`.
- `GET /api/demo/format?text=hello` uses `@Qualifier` to select the uppercase formatter.
- `GET /api/demo/format/default?text=hello` uses the `@Primary` formatter.
- `GET /api/demo/configuration` shows the `@Value`, `@ConfigurationProperties`, `@Bean`, and profile-specific bean examples.

## Annotation guide

### Startup and configuration

| Annotation | Example | What it does |
| --- | --- | --- |
| `@SpringBootApplication` | `AnnotationsApplication` | Marks the main application class and combines `@SpringBootConfiguration`, `@EnableAutoConfiguration`, and `@ComponentScan`. It sets up configuration, Boot's automatic configuration, and component discovery. |
| `@Configuration` | `DemoConfiguration` | Declares a class that provides Spring bean definitions. |
| `@Bean` | `DemoConfiguration.applicationClock()` | Registers the method's returned object (`Clock`) as a Spring-managed bean. |
| `@Value` | `DemoController` constructor | Injects one property value; this example also supplies a fallback value. |
| `@ConfigurationProperties` | `CatalogProperties` | Binds related `catalog.*` settings into one typed record. |
| `@ConfigurationPropertiesScan` | `AnnotationsApplication` | Finds and registers configuration-properties classes such as `CatalogProperties`. |
| `@Profile` | `DevelopmentGreeting`, `DefaultGreeting` | Restricts a bean to matching profiles. The `dev` profile gets one greeting; `!dev` supplies the default for other profiles. |

The settings `catalog.welcome-message` and `catalog.max-page-size` in `application.properties` bind to `CatalogProperties`. `demo.banner` is injected separately with `@Value`.

### Components and dependency injection

| Annotation | Example | What it does |
| --- | --- | --- |
| `@Component` | `PlainMessageFormatter`, `UpperCaseMessageFormatter`, greetings | Registers a general-purpose class as a Spring bean. |
| `@Service` | `BookService` | Registers business logic as a bean; the stereotype communicates the class's role. |
| `@Repository` | `BookRepository` | Marks the data-access repository. Spring Data creates the implementation from `JpaRepository`. |
| `@Autowired` | `DemoController` constructor and test fields | Requests dependency injection. A single-constructor class can omit it; it is shown explicitly here for learning. |
| `@Primary` | `PlainMessageFormatter` | Makes a bean the default when multiple beans satisfy the same dependency type. |
| `@Qualifier` | `DemoController` constructor | Selects the named `upperCaseFormatter` bean when more than one formatter is available. |
| `@Override` | Formatter and greeting implementations | Java's compiler checks that these methods implement or replace a method declared by a parent type. |

### Web and validation

| Annotation | Example | What it does |
| --- | --- | --- |
| `@RestController` | `BookController`, `DemoController` | Defines a web controller whose return values are written to the response body, typically as JSON. |
| `@Controller` | `AboutPageController` | Defines an MVC controller; returning `"about"` resolves the Thymeleaf view `templates/about.html`. |
| `@RequestMapping` | Book and demo controllers | Sets a shared base URL for a controller's routes. |
| `@GetMapping` | Book, demo, and about controllers | Maps an HTTP GET route. |
| `@PostMapping` | `BookController` | Maps book creation to HTTP POST. |
| `@PutMapping` | `BookController` | Maps full book updates to HTTP PUT. |
| `@PatchMapping` | `BookController` | Maps a partial title update to HTTP PATCH. |
| `@DeleteMapping` | `BookController` | Maps book deletion to HTTP DELETE. |
| `@PathVariable` | `BookController` | Binds an `{id}` segment from the route to a method parameter. |
| `@RequestParam` | `BookController`, `DemoController` | Binds a query parameter such as `?author=Herbert` or `?text=hello`. |
| `@RequestBody` | `BookController` | Deserializes a JSON request body into a Java request record. |
| `@Valid` | `BookController` | Runs Bean Validation constraints on the request before invoking the endpoint. |
| `@RestControllerAdvice` | `ApiExceptionHandler` | Applies centralized exception handling to REST controllers. |
| `@ExceptionHandler` | `ApiExceptionHandler` | Maps validation and HTTP-status exceptions to a consistent JSON error response. |

### JPA and transactions

| Annotation | Example | What it does |
| --- | --- | --- |
| `@Entity` | `Book` | Declares a class whose instances are persisted as database rows. |
| `@Table` | `Book` | Maps the entity to the `books` table. |
| `@Id` | `Book` | Marks the primary-key field. |
| `@GeneratedValue` | `Book` | Lets the database generate the key; `IDENTITY` uses an identity column. |
| `@Column` | `Book` | Configures column constraints such as nullability, length, and unique ISBN. |
| `@Transactional` | `BookService` | Runs a service operation in a transaction, so its database changes commit together or roll back together. The read methods are marked `readOnly = true`. By default, Spring rolls back on unchecked exceptions (`RuntimeException` and `Error`), not checked exceptions; use `rollbackFor` to include checked exceptions. |

`BookRepository` extends `JpaRepository<Book, Long>`, so Spring Data supplies its implementation and common CRUD operations.

The request records also use `@NotBlank` to reject null, empty, or whitespace-only values and `@Size` to enforce each field's maximum length.

### Test annotations

| Annotation | Example | What it does |
| --- | --- | --- |
| `@SpringBootTest` | `BookControllerTest` | Loads the application context for integration testing. |
| `@AutoConfigureMockMvc` | `BookControllerTest` | Configures `MockMvc` so tests can exercise HTTP endpoints without a real server. |
| `@Autowired` | `BookControllerTest` | Injects the test's Spring-managed dependencies. |
| `@BeforeEach` | `BookControllerTest` | Clears the database before each test. |
| `@Test` | `BookControllerTest` | Marks a JUnit test method. |

`@Entity` and the mapping annotations are from Jakarta Persistence. `@Valid`, `@NotBlank`, and `@Size` use Jakarta Bean Validation. The remaining annotations are supplied by Spring or Spring Boot.

## Production note

This is a learning example. It uses an in-memory database and Hibernate's `ddl-auto=update` for convenience; use a managed database and schema migrations for production.
