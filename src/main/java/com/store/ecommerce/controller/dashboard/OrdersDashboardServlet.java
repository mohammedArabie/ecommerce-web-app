package com.store.ecommerce.controller.dashboard;

import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.entity.enums.OrderStatus;
import com.store.ecommerce.service.OrderService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/admin/orders")
public class OrdersDashboardServlet extends HttpServlet {

    private OrderService orderService;

    @Override
    public void init() throws ServletException {
        orderService = ApplicationContext.getInstance().getBean(OrderService.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String email = req.getParameter("email");

        if (email != null && !email.isBlank()) {
            req.setAttribute("orders", orderService.searchOrdersByEmail(email.trim()));
            req.setAttribute("searchEmail", email.trim());
        } else {
            req.setAttribute("orders", orderService.getAllOrders());
        }

        req.setAttribute("statuses", OrderStatus.values());
        req.getRequestDispatcher("/views/admin/orders.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String idParam = req.getParameter("orderId");
        String statusParam = req.getParameter("status");
        String email = req.getParameter("searchEmail");

        try {
            Integer orderId = Integer.parseInt(idParam);
            OrderStatus status = OrderStatus.valueOf(statusParam);
            orderService.updateOrderStatus(orderId, status);
        } catch (Exception e) {
            req.getSession().setAttribute("flashError", "Failed to update order status.");
        }

        String redirect = req.getContextPath() + "/admin/orders";
        if (email != null && !email.isBlank()) {
            redirect += "?email=" + email;
        }
        resp.sendRedirect(redirect);
    }
}