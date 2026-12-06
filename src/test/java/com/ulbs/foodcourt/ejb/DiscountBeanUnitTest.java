package com.ulbs.foodcourt.ejb;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DiscountBeanUnitTest {

    private DiscountBean discountBean;

    @BeforeEach
    void setUp() {
        discountBean = new DiscountBean();
    }

    @Test
    void computeDiscountAmount_studentGetsTenPercent() {
        // Arrange
        double subtotal = 100.0;

        // Act
        Double discount = discountBean.computeDiscountAmount(subtotal, "STUDENT");

        // Assert
        assertEquals(10.0, discount);
    }

    @Test
    void computeDiscountAmount_professorGetsFifteenPercent() {
        // Arrange
        double subtotal = 100.0;

        // Act
        Double discount = discountBean.computeDiscountAmount(subtotal, "PROFESSOR");

        // Assert
        assertEquals(15.0, discount);
    }

    @Test
    void computeDiscountAmount_unknownOrNullReturnsZero() {
        // Arrange
        double subtotal = 80.0;

        // Act
        Double unknownDiscount = discountBean.computeDiscountAmount(subtotal, "VISITOR");
        Double nullDiscount = discountBean.computeDiscountAmount(subtotal, null);

        // Assert
        assertEquals(0.0, unknownDiscount);
        assertEquals(0.0, nullDiscount);
    }

    @Test
    void computeDiscountAmount_roundsToTwoDecimals() {
        // Arrange
        double subtotalA = 33.33;
        double subtotalB = 19.99;

        // Act
        Double studentDiscount = discountBean.computeDiscountAmount(subtotalA, "STUDENT");
        Double professorDiscount = discountBean.computeDiscountAmount(subtotalB, "PROFESSOR");

        // Assert
        assertEquals(3.33, studentDiscount);
        assertEquals(3.0, professorDiscount);
    }
}
