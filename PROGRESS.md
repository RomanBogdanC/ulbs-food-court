# Project Progress

## Completed
- [x] Project Charter, Requirements Specification (`REQ-01`..`REQ-18`), UML Diagrams
- [x] IntelliJ Gradle project, MySQL `foodcourt` DB, GlassFish `jdbc/FoodCourtResource`
- [x] **Stage 1 (Setup & Entities)** on branch `feature/stage-1-entities`:
  - Updated `build.gradle` with Jakarta EE 9.1 (`jakarta.jakartaee-api:9.1.0`), JSTL (`3.0.1`), CDI-Test (`4.3.0`), Mockito (`5.14.2`), Hibernate Jakarta (`5.6.15.Final`), H2 (`2.3.232`), and `sourceSets` resourcesDir configuration for CDI-Test
  - Configured `src/main/resources/META-INF/persistence.xml` (`JTA`, `jdbc/FoodCourtResource`, all 6 entity classes, `create-or-extend-tables`)
  - Verified `src/main/resources/META-INF/beans.xml`
  - Created all 6 JPA `@Entity` classes in `com.ulbs.foodcourt.entities`
  - Created all 7 DTO classes in `com.ulbs.foodcourt.common`
  - Created `seed.sql` with sample categories, menu items, academic members, and SHA-256 staff users
  - Verified clean Gradle build (`compileJava`, `war`, and `testRuntimeClasspath` dependency resolution)

## Current Stage
- Next: **Stage 2 (Core EJBs)** — `PasswordBean`, `AuthBean`, `MenuBean`, `DiscountBean`, `CartBean`, `OrderBean`, `StatsBean`

## Created Files & Routes
- **Configuration & Seed Data:**
  - `build.gradle` (updated)
  - `src/main/resources/META-INF/persistence.xml` (updated)
  - `src/main/resources/META-INF/beans.xml` (verified)
  - `seed.sql`
- **Entities (`com.ulbs.foodcourt.entities`):**
  - `src/main/java/com/ulbs/foodcourt/entities/Category.java` (`categories`)
  - `src/main/java/com/ulbs/foodcourt/entities/MenuItem.java` (`menu_items`)
  - `src/main/java/com/ulbs/foodcourt/entities/AcademicMember.java` (`academic_members`)
  - `src/main/java/com/ulbs/foodcourt/entities/StaffUser.java` (`staff_users`)
  - `src/main/java/com/ulbs/foodcourt/entities/Order.java` (`orders`)
  - `src/main/java/com/ulbs/foodcourt/entities/OrderItem.java` (`order_items`)
- **DTOs (`com.ulbs.foodcourt.common`):**
  - `src/main/java/com/ulbs/foodcourt/common/CategoryDto.java`
  - `src/main/java/com/ulbs/foodcourt/common/MenuItemDto.java`
  - `src/main/java/com/ulbs/foodcourt/common/OrderDto.java`
  - `src/main/java/com/ulbs/foodcourt/common/OrderItemDto.java`
  - `src/main/java/com/ulbs/foodcourt/common/CartItemDto.java`
  - `src/main/java/com/ulbs/foodcourt/common/StaffUserDto.java`
  - `src/main/java/com/ulbs/foodcourt/common/AcademicMemberDto.java`
- **Routes:** (None yet — scheduled for Stages 3 & 4)
