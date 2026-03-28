package com.store.ecommerce.controller.dashboard;

import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.dto.MonthlyRevenueDto;
import com.store.ecommerce.dto.PerformanceDto;
import com.store.ecommerce.service.DashboardService;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/admin/home-dashboard")
public class HomeDashboardServlet extends HttpServlet {
    private DashboardService dashboardService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        dashboardService = ApplicationContext.getInstance().getBean(DashboardService.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        PerformanceDto performance = dashboardService.getPerformance();
        List<MonthlyRevenueDto> monthlyRevenue = dashboardService.getMonthlyRevenue();

        double currentMonthRevenue = 0.0;
        String currentMonth = LocalDate.now().getMonth().name();

        for (MonthlyRevenueDto m : monthlyRevenue) {
            if (m.getMonth().toUpperCase().contains(currentMonth)) {
                currentMonthRevenue = m.getRevenue();
                break;
            }
        }
        req.setAttribute("performance", performance);
        req.setAttribute("monthlyRevenue", monthlyRevenue);
        req.setAttribute("currentMonthRevenue", currentMonthRevenue);
        req.getRequestDispatcher("/views/admin/home.jsp").forward(req, resp);
    }
}
