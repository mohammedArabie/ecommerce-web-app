package com.store.ecommerce.controller.user;

import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.dto.CartSummary;
import com.store.ecommerce.service.CartService;
import com.store.ecommerce.service.OrderService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    private CartService cartService;
    private OrderService orderService;

    @Override
    public void init() {
        cartService = ApplicationContext.getInstance().getBean(CartService.class);
        orderService = ApplicationContext.getInstance().getBean(OrderService.class);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer userId = (Integer) request.getSession().getAttribute("userId");

        CartSummary summary = cartService.getCartSummary(userId);

        if (summary.getItems().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        request.setAttribute("cartItems", summary.getItems());
        request.setAttribute("itemCount", summary.getItemCount());
        request.setAttribute("subtotal", summary.getSubtotal());
        request.setAttribute("shipping", summary.getShipping());
        request.setAttribute("tax", summary.getTax());
        request.setAttribute("total", summary.getTotal());

        request.getRequestDispatcher("/views/user/checkout.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer userId = (Integer) request.getSession().getAttribute("userId");

        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            orderService.placeOrder(userId);
            response.sendRedirect(request.getContextPath() + "/home?orderSuccess=true");
        } catch (IllegalStateException e) {
            request.getSession().setAttribute("flashError", e.getMessage());
            response.sendRedirect(request.getContextPath() + "/cart");
        } catch (Exception e) {
            request.setAttribute("errorMessage", "Something went wrong placing your order. Please try again.");
            doGet(request, response);
        }
    }
}