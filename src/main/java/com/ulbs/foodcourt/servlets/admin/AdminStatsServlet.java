package com.ulbs.foodcourt.servlets.admin;

import com.ulbs.foodcourt.common.BadgeSalesStatDto;
import com.ulbs.foodcourt.common.ItemSalesStatDto;
import com.ulbs.foodcourt.ejb.StatsBean;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@WebServlet(name = "AdminStatsServlet", value = "/admin/Stats")
public class AdminStatsServlet extends HttpServlet {

    private static final DateTimeFormatter DISPLAY_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @Inject
    private StatsBean statsBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String dateParam = request.getParameter("date");
        LocalDate selectedDate = LocalDate.now();
        if (dateParam != null && !dateParam.isBlank()) {
            try {
                selectedDate = LocalDate.parse(dateParam.trim());
            } catch (DateTimeParseException ignored) {
            }
        }

        Double totalSales = statsBean.getTotalSalesByDate(selectedDate);
        List<ItemSalesStatDto> itemStats = statsBean.getSalesByItemAndDate(selectedDate);
        List<BadgeSalesStatDto> badgeStats = statsBean.getSalesByBadgeAndDate(selectedDate);

        request.setAttribute("activePage", "AdminStats");
        request.setAttribute("selectedDate", selectedDate.toString());
        request.setAttribute("formattedSelectedDate", selectedDate.format(DISPLAY_DATE_FORMAT));
        request.setAttribute("totalSales", totalSales != null ? totalSales : 0.0);
        request.setAttribute("itemStats", itemStats);
        request.setAttribute("badgeStats", badgeStats);

        request.getRequestDispatcher("/WEB-INF/pages/admin/stats.jsp").forward(request, response);
    }
}
