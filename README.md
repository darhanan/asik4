# Car Rental (Java + JDBC + PostgreSQL)

## Database (pgAdmin)
Your pgAdmin database name is: **car_rental_db**.

Run the schema:
- `resources/schema.sql`

## JDBC config
Update:
`src/main/java/com/jobescape/carrental/utils/DatabaseConnection.java`

```java
private static final String URL = "jdbc:postgresql://localhost:5432/car_rental_db";
private static final String USER = "postgres";
private static final String PASS = "postgres";
```

## Run
```bash
mvn -DskipTests package
java -cp target/car-rental-api-1.0.0.jar com.jobescape.carrental.Main
```

## Fixes included
- Removed illegal multi-catch (subclass + parent).
- Removed ambiguous `Date` imports (`java.util.Date` vs `java.sql.Date`).
- Removed Java text blocks (`"""`) to avoid language-level issues.
