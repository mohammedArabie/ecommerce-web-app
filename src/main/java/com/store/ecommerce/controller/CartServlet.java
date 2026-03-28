package com.store.ecommerce.controller;

import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.dto.CartSummary;
import com.store.ecommerce.service.CartService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet(urlPatterns = {"/cart", "/cart/update", "/cart/remove", "/cart/clear", "/cart/add"})
public class CartServlet extends HttpServlet {

    private CartService cartService;

    @Override
    public void init() {
        cartService = ApplicationContext.getInstance().getBean(CartService.class);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer userId = (Integer) request.getSession().getAttribute("userId");
        CartSummary summary;

        if (userId != null) {
            summary = cartService.getCartSummary(userId);
        } else {
            summary = cartService.syncAndGetSessionCartSummary(getSessionCart(request));
        }

        request.setAttribute("cartItems", summary.getItems());
        request.setAttribute("itemCount", summary.getItemCount());
        request.setAttribute("subtotal", summary.getSubtotal());
        request.setAttribute("shipping", summary.getShipping());
        request.setAttribute("tax", summary.getTax());
        request.setAttribute("total", summary.getTotal());
        String flashError = (String) request.getSession().getAttribute("flashError");
        if (flashError != null) {
            request.setAttribute("errorMessage", flashError);
            request.getSession().removeAttribute("flashError");
        }

        request.getRequestDispatcher("/views/user/cart.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer userId = (Integer) request.getSession().getAttribute("userId");
        String path = request.getServletPath();
        int productId = 0;

        if (!"/cart/clear".equals(path)) {
            productId = Integer.parseInt(request.getParameter("productId"));
        }

        try {
            if (userId != null) {
                handleAuthenticatedCart(request, response, userId, path, productId);
            } else {
                handleGuestCart(request, response, path, productId);
            }
        } catch (IllegalStateException e) {
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            response.getWriter().write(e.getMessage());
            return;
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Invalid product ID");
            return;
        }

        String requestedWith = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equals(requestedWith)) {
            response.getWriter().write("success");
        } else {
            response.sendRedirect(request.getContextPath() + "/cart");
        }
    }

    private void handleAuthenticatedCart(HttpServletRequest request,
                                         HttpServletResponse response,
                                         Integer userId, String path,
                                         int productId) throws IOException {
        switch (path) {
            case "/cart/add" -> cartService.addItem(userId, productId);
            case "/cart/update" -> {
                if ("increase".equals(request.getParameter("action")))
                    cartService.increaseQuantity(userId, productId);
                else
                    cartService.decreaseQuantity(userId, productId);
            }
            case "/cart/remove" -> cartService.removeItem(userId, productId);
            case "/cart/clear" -> cartService.clearCart(userId);
        }
    }

    private void handleGuestCart(HttpServletRequest request,
                                 HttpServletResponse response,
                                 String path, int productId) throws IOException {
        Map<Integer, Integer> cart = getSessionCart(request);
        switch (path) {
            case "/cart/add" -> cartService.addSessionItem(cart, productId);
            case "/cart/update" -> {
                if ("increase".equals(request.getParameter("action")))
                    cartService.increaseSessionQuantity(cart, productId);
                else
                    cartService.decreaseSessionQuantity(cart, productId);
            }
            case "/cart/remove" -> cart.remove(productId);
            case "/cart/clear" -> cart.clear();
        }
    }

    @SuppressWarnings("unchecked")
    private Map<Integer, Integer> getSessionCart(HttpServletRequest request) {
        HttpSession session = request.getSession();
        Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute("sessionCart");
        if (cart == null) {
            cart = new HashMap<>();
            session.setAttribute("sessionCart", cart);
        }
        return cart;
    }
}