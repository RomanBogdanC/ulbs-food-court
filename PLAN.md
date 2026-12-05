# Implementation Plan - ULBS Food Court Self-Pickup

## Database Entities (`com.ulbs.foodcourt.entities`)
1. `Category` (id, name) -> `@OneToMany` MenuItem
2. `MenuItem` (id, name, description, price, stock, imageUrl, category)
3. `AcademicMember` (id, badgeCode, fullName, memberType [STUDENT | PROFESSOR])
4. `StaffUser` (id, username, password [SHA-256], role [MANAGER | KITCHEN])
5. `Order` (id, orderDate, subtotal, discountAmount, finalTotal, badgeCode, status [NEW | PREPARING | READY | PICKED_UP]) -> `@OneToMany` OrderItem
6. `OrderItem` (id, order, menuItem [nullable], itemName, unitPrice, quantity)

## Stages
- **Stage 1 (Setup & Entities):** Configure `build.gradle` (Jakarta EE, JSTL, test dependencies + `sourceSets`), `persistence.xml`, `beans.xml`, all 6 Entities, DTOs, `seed.sql` (sample categories, items, staff `admin`/`admin` & `kitchen`/`kitchen`, members `STUD001` & `PROF001`).
- **Stage 2 (Core EJBs):** `PasswordBean`, `AuthBean`, `MenuBean` (CRUD categories & items), `DiscountBean` (10% STUDENT, 15% PROFESSOR), `CartBean` (`@Stateful @SessionScoped`), `OrderBean` (placeOrder + stock decrement + status update + paginated/filtered list), `StatsBean` (total sales/date, sales by item/date, sales by badgeId/date).
- **Stage 3 (Customer UI - Public):** `pageTemplate.tag`, `menu.jsp`, `footer.jsp`, public menu grouped by categories, item details page, shopping cart (add/update/remove + badge ID input), simulated payment page, printable receipt (`window.print()`).
- **Stage 4 (Auth, Kitchen & Admin UI):** `LoginServlet`, `LogoutServlet`, `AuthFilter` (protects `/admin/*` and `/kitchen/*`), Kitchen orders view (update status), Admin CRUD for categories & items, Admin paginated orders list (sort by datetime, filter by day), Admin statistics page.
- **Stage 5 (Automated Tests):** Unit test (`DiscountBeanTest` without dependencies) + Integration tests with `cdi-test` + H2 (`MenuBeanTest`, `OrderBeanTest`, `StatsBeanTest`) + Mockito test.