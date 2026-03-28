package com.store.ecommerce.controller.user;

import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.dto.OrderDto;
import com.store.ecommerce.dto.UserDto;
import com.store.ecommerce.service.OrderService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/order-history")
public class OrderHistoryServlet extends HttpServlet {

    private OrderService orderService;

    @Override
    public void init() {
        orderService = ApplicationContext.getInstance().getBean(OrderService.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        Integer userId = ((UserDto) (session.getAttribute("user"))).getId();
        List<OrderDto> userOrders = orderService.getOrderHistory(userId);
        req.setAttribute("orders", userOrders);
        req.getRequestDispatcher("/views/user/order-history.jsp").forward(req, resp);
    }
}