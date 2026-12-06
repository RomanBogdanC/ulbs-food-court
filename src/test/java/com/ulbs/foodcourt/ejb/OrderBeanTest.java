package com.ulbs.foodcourt.ejb;

import com.ulbs.foodcourt.common.CartItemDto;
import com.ulbs.foodcourt.common.CategoryDto;
import com.ulbs.foodcourt.common.MenuItemDto;
import com.ulbs.foodcourt.common.OrderDto;
import com.ulbs.foodcourt.entities.AcademicMember;
import de.hilling.junit.cdi.CdiTestJunitExtension;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(CdiTestJunitExtension.class)
class OrderBeanTest {

    @Inject
    private OrderBean orderBean;

    @Inject
    private MenuBean menuBean;

    @Inject
    private EntityManager entityManager;

    private MenuItemDto burger;

    @BeforeEach
    void setUp() {
        entityManager.createQuery("DELETE FROM OrderItem").executeUpdate();
        entityManager.createQuery("DELETE FROM Order").executeUpdate();
        entityManager.createQuery("DELETE FROM MenuItem").executeUpdate();
        entityManager.createQuery("DELETE FROM Category").executeUpdate();
        entityManager.createQuery("DELETE FROM AcademicMember").executeUpdate();
        entityManager.flush();
        entityManager.clear();

        CategoryDto burgers = menuBean.createCategory("Burgers");
        burger = menuBean.createItem("Classic Burger", "Beef burger", 25.00, 10, null, burgers.getId());

        persistAcademicMember("STUD001", "Ion Popescu", "STUDENT");
        persistAcademicMember("PROF001", "Dr. Maria Ionescu", "PROFESSOR");
        entityManager.flush();
    }

    @Test
    void placeOrder_appliesStudentDiscountAndDecrementsStock() {
        // Arrange
        List<CartItemDto> cart = Collections.singletonList(
                new CartItemDto(burger.getId(), burger.getName(), burger.getPrice(), 2)
        );

        // Act
        OrderDto order = orderBean.placeOrder(cart, "STUD001");
        MenuItemDto updatedBurger = menuBean.findItemById(burger.getId());

        // Assert
        assertNotNull(order.getId());
        assertEquals("NEW", order.getStatus());
        assertEquals(50.00, order.getSubtotal());
        assertEquals(5.00, order.getDiscountAmount());
        assertEquals(45.00, order.getFinalTotal());
        assertEquals("STUD001", order.getBadgeCode());
        assertEquals(8, updatedBurger.getStock());
    }

    @Test
    void placeOrder_appliesProfessorDiscount() {
        // Arrange
        List<CartItemDto> cart = Collections.singletonList(
                new CartItemDto(burger.getId(), burger.getName(), burger.getPrice(), 4)
        );

        // Act
        OrderDto order = orderBean.placeOrder(cart, "PROF001");
        MenuItemDto updatedBurger = menuBean.findItemById(burger.getId());

        // Assert
        assertEquals("NEW", order.getStatus());
        assertEquals(100.00, order.getSubtotal());
        assertEquals(15.00, order.getDiscountAmount());
        assertEquals(85.00, order.getFinalTotal());
        assertEquals(6, updatedBurger.getStock());
    }

    @Test
    void updateOrderStatus_changesOrderStatus() {
        // Arrange
        List<CartItemDto> cart = Collections.singletonList(
                new CartItemDto(burger.getId(), burger.getName(), burger.getPrice(), 1)
        );
        OrderDto order = orderBean.placeOrder(cart, null);

        // Act
        orderBean.updateOrderStatus(order.getId(), "PREPARING");
        entityManager.flush();
        OrderDto updated = orderBean.findOrderById(order.getId());

        // Assert
        assertNotNull(updated);
        assertEquals("PREPARING", updated.getStatus());
    }

    @Test
    void findOrdersPaginated_returnsRequestedPageAndFiltersByDate() {
        // Arrange
        List<CartItemDto> cart = Collections.singletonList(
                new CartItemDto(burger.getId(), burger.getName(), burger.getPrice(), 1)
        );
        orderBean.placeOrder(cart, null);
        orderBean.placeOrder(cart, null);
        orderBean.placeOrder(cart, null);

        // Act
        List<OrderDto> firstPage = orderBean.findOrdersPaginated(LocalDate.now(), "DESC", 1, 2);
        List<OrderDto> secondPage = orderBean.findOrdersPaginated(LocalDate.now(), "DESC", 2, 2);
        List<OrderDto> yesterdayOrders = orderBean.findOrdersPaginated(LocalDate.now().minusDays(1), "DESC", 1, 10);

        // Assert
        assertEquals(3L, orderBean.countOrders(LocalDate.now()));
        assertEquals(2, firstPage.size());
        assertEquals(1, secondPage.size());
        assertTrue(yesterdayOrders.isEmpty());
    }

    private void persistAcademicMember(String badgeCode, String fullName, String memberType) {
        AcademicMember member = new AcademicMember();
        member.setBadgeCode(badgeCode);
        member.setFullName(fullName);
        member.setMemberType(memberType);
        entityManager.persist(member);
    }
}
