package com.ulbs.foodcourt.ejb;

import com.ulbs.foodcourt.common.BadgeSalesStatDto;
import com.ulbs.foodcourt.common.CartItemDto;
import com.ulbs.foodcourt.common.CategoryDto;
import com.ulbs.foodcourt.common.ItemSalesStatDto;
import com.ulbs.foodcourt.common.MenuItemDto;
import com.ulbs.foodcourt.entities.AcademicMember;
import de.hilling.junit.cdi.CdiTestJunitExtension;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(CdiTestJunitExtension.class)
class StatsBeanTest {

    @Inject
    private StatsBean statsBean;

    @Inject
    private OrderBean orderBean;

    @Inject
    private MenuBean menuBean;

    @Inject
    private EntityManager entityManager;

    private MenuItemDto burger;
    private MenuItemDto coffee;

    @BeforeEach
    void setUp() {
        entityManager.createQuery("DELETE FROM OrderItem").executeUpdate();
        entityManager.createQuery("DELETE FROM Order").executeUpdate();
        entityManager.createQuery("DELETE FROM MenuItem").executeUpdate();
        entityManager.createQuery("DELETE FROM Category").executeUpdate();
        entityManager.createQuery("DELETE FROM AcademicMember").executeUpdate();
        entityManager.flush();
        entityManager.clear();

        CategoryDto food = menuBean.createCategory("Main Course");
        burger = menuBean.createItem("Classic Burger", "Beef burger", 25.00, 30, null, food.getId());
        coffee = menuBean.createItem("Espresso", "Strong coffee", 10.00, 30, null, food.getId());

        persistAcademicMember("STUD001", "Ion Popescu", "STUDENT");
        persistAcademicMember("PROF001", "Dr. Maria Ionescu", "PROFESSOR");
        entityManager.flush();
    }

    @Test
    void getTotalSalesByDate_sumsFinalTotalsForSelectedDay() {
        // Arrange
        // Order 1: 2 * 25.00 = 50.00, STUDENT 10% discount -> 45.00
        orderBean.placeOrder(
                Collections.singletonList(new CartItemDto(burger.getId(), burger.getName(), burger.getPrice(), 2)),
                "STUD001"
        );
        // Order 2: 2 * 10.00 = 20.00, no badge -> 20.00
        orderBean.placeOrder(
                Collections.singletonList(new CartItemDto(coffee.getId(), coffee.getName(), coffee.getPrice(), 2)),
                null
        );

        // Act
        Double todayTotal = statsBean.getTotalSalesByDate(LocalDate.now());
        Double yesterdayTotal = statsBean.getTotalSalesByDate(LocalDate.now().minusDays(1));

        // Assert
        assertEquals(65.00, todayTotal);
        assertEquals(0.0, yesterdayTotal);
    }

    @Test
    void getSalesByItemAndDate_aggregatesQuantitiesAndRevenue() {
        // Arrange
        orderBean.placeOrder(
                Arrays.asList(
                        new CartItemDto(burger.getId(), burger.getName(), burger.getPrice(), 2),
                        new CartItemDto(coffee.getId(), coffee.getName(), coffee.getPrice(), 1)
                ),
                null
        );
        orderBean.placeOrder(
                Arrays.asList(
                        new CartItemDto(burger.getId(), burger.getName(), burger.getPrice(), 1),
                        new CartItemDto(coffee.getId(), coffee.getName(), coffee.getPrice(), 3)
                ),
                null
        );

        // Act
        List<ItemSalesStatDto> stats = statsBean.getSalesByItemAndDate(LocalDate.now());

        // Assert
        assertEquals(2, stats.size());
        assertEquals("Classic Burger", stats.get(0).getItemName());
        assertEquals(3L, stats.get(0).getTotalQuantity());
        assertEquals(75.00, stats.get(0).getTotalRevenue());

        assertEquals("Espresso", stats.get(1).getItemName());
        assertEquals(4L, stats.get(1).getTotalQuantity());
        assertEquals(40.00, stats.get(1).getTotalRevenue());
    }

    @Test
    void getSalesByBadgeAndDate_groupsSalesByAcademicBadge() {
        // Arrange
        // STUD001: 2 orders of 50.00 each -> 45.00 each -> 90.00 total
        orderBean.placeOrder(
                Collections.singletonList(new CartItemDto(burger.getId(), burger.getName(), burger.getPrice(), 2)),
                "STUD001"
        );
        orderBean.placeOrder(
                Collections.singletonList(new CartItemDto(burger.getId(), burger.getName(), burger.getPrice(), 2)),
                "STUD001"
        );
        // PROF001: 1 order of 50.00 -> 42.50 total
        orderBean.placeOrder(
                Collections.singletonList(new CartItemDto(burger.getId(), burger.getName(), burger.getPrice(), 2)),
                "PROF001"
        );
        // Guest order (no badge) should not appear in badge stats
        orderBean.placeOrder(
                Collections.singletonList(new CartItemDto(coffee.getId(), coffee.getName(), coffee.getPrice(), 1)),
                null
        );

        // Act
        List<BadgeSalesStatDto> badgeStats = statsBean.getSalesByBadgeAndDate(LocalDate.now());

        // Assert
        assertEquals(2, badgeStats.size());
        assertEquals("STUD001", badgeStats.get(0).getBadgeCode());
        assertEquals(2L, badgeStats.get(0).getOrderCount());
        assertEquals(90.00, badgeStats.get(0).getTotalSpent());

        assertEquals("PROF001", badgeStats.get(1).getBadgeCode());
        assertEquals(1L, badgeStats.get(1).getOrderCount());
        assertEquals(42.50, badgeStats.get(1).getTotalSpent());
    }

    private void persistAcademicMember(String badgeCode, String fullName, String memberType) {
        AcademicMember member = new AcademicMember();
        member.setBadgeCode(badgeCode);
        member.setFullName(fullName);
        member.setMemberType(memberType);
        entityManager.persist(member);
    }
}
