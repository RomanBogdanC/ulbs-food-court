package com.ulbs.foodcourt.ejb;

import com.ulbs.foodcourt.common.BadgeSalesStatDto;
import com.ulbs.foodcourt.common.ItemSalesStatDto;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Stateless
public class StatsBean {

    @PersistenceContext
    private EntityManager entityManager;

    public double getTotalSalesByDate(LocalDate date) {
        if (date == null) {
            return 0.0;
        }

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();

        Double total = entityManager.createQuery(
                        "SELECT SUM(o.finalTotal) FROM Order o WHERE o.orderDate >= :start AND o.orderDate < :end",
                        Double.class)
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();

        return total != null ? roundTwoDecimals(total) : 0.0;
    }

    public List<ItemSalesStatDto> getSalesByItemAndDate(LocalDate date) {
        if (date == null) {
            return new ArrayList<>();
        }

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();

        List<Object[]> rows = entityManager.createQuery(
                        "SELECT oi.itemName, SUM(oi.quantity), SUM(oi.unitPrice * oi.quantity) " +
                                "FROM OrderItem oi " +
                                "WHERE oi.order.orderDate >= :start AND oi.order.orderDate < :end " +
                                "GROUP BY oi.itemName " +
                                "ORDER BY oi.itemName ASC",
                        Object[].class)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();

        List<ItemSalesStatDto> result = new ArrayList<>();
        for (Object[] row : rows) {
            String itemName = (String) row[0];
            long totalQuantity = ((Number) row[1]).longValue();
            double totalRevenue = roundTwoDecimals(((Number) row[2]).doubleValue());
            result.add(new ItemSalesStatDto(itemName, totalQuantity, totalRevenue));
        }

        result.sort((a, b) -> Double.compare(b.getTotalRevenue(), a.getTotalRevenue()));
        return result;
    }

    public List<BadgeSalesStatDto> getSalesByBadgeAndDate(LocalDate date) {
        if (date == null) {
            return new ArrayList<>();
        }

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();

        List<Object[]> rows = entityManager.createQuery(
                        "SELECT o.badgeCode, COUNT(o), SUM(o.finalTotal) " +
                                "FROM Order o " +
                                "WHERE o.orderDate >= :start AND o.orderDate < :end " +
                                "AND o.badgeCode IS NOT NULL AND o.badgeCode <> '' " +
                                "GROUP BY o.badgeCode " +
                                "ORDER BY o.badgeCode ASC",
                        Object[].class)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();

        List<BadgeSalesStatDto> result = new ArrayList<>();
        for (Object[] row : rows) {
            String badgeCode = (String) row[0];
            long orderCount = ((Number) row[1]).longValue();
            double totalSpent = roundTwoDecimals(((Number) row[2]).doubleValue());
            result.add(new BadgeSalesStatDto(badgeCode, orderCount, totalSpent));
        }

        result.sort((a, b) -> Double.compare(b.getTotalSpent(), a.getTotalSpent()));
        return result;
    }

    private double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
