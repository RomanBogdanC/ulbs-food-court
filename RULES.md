# Project Rules (STRICT - DO NOT VIOLATE)

1. **Code Style:** Write simple, clean, straightforward Java code matching a 3rd-year Computer Science student level. Avoid over-engineering, complex design patterns, unnecessary interfaces, Lombok, or MapStruct.
2. **Package Structure (exact match with course labs):**
    - `com.ulbs.foodcourt.entities` -> JPA `@Entity` classes
    - `com.ulbs.foodcourt.common` -> DTO classes (plain fields, constructor, getters only)
    - `com.ulbs.foodcourt.ejb` -> `@Stateless` and `@Stateful` EJBs
    - `com.ulbs.foodcourt.servlets` -> `@WebServlet` controllers (grouped in subpackages: `customer`, `admin`, `kitchen`, `auth`)
    - `com.ulbs.foodcourt.filters` -> `AuthFilter`
    - `src/main/webapp/WEB-INF/tags/pageTemplate.tag` -> base layout with Bootstrap 5 CDN
    - `src/main/webapp/WEB-INF/pages/` -> JSP pages (never directly accessible via URL)
3. **Golden EJB Rule:** EJBs NEVER return or accept `@Entity` objects in public methods used by Servlets. Always use DTOs from `common`.
4. **Jakarta EE Namespace:** Always use `jakarta.*` imports (NEVER `javax.*`).
5. **Authentication:** Manual `HttpSession` + `AuthFilter` (NOT GlassFish JDBCRealm). Passwords hashed with SHA-256 via `PasswordBean`.
6. **Frontend:** JSP + JSTL (`jakarta.tags.core` or `http://java.sun.com/jsp/jstl/core`) + Bootstrap 5 CDN. Keep pages minimal and easy to read.
7. **Database:** MySQL via JNDI `jdbc/FoodCourtResource` in `persistence.xml` with `create-or-extend-tables`.
8. **Testing:** Follow `JakartaEE Testing`: JUnit 5, Mockito (`5.14.2`), `cdi-test-core` & `cdi-test-jee` (`4.3.0`), Hibernate + H2 in-memory DB (`test-persistence`), and `PersistenceSetup` helper.
9. **Progress Tracking:** After completing any task, ALWAYS update `PROGRESS.md` with what was created/changed and what is next.