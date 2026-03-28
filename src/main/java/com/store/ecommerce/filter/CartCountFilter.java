package com.store.ecommerce.filter;

import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.service.CartService;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;

@WebFilter("/*")
public class CartCountFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;

        String uri = request.getRequestURI();
        if (uri.contains("/assets/") || uri.contains("/images/")) {
            chain.doFilter(req, res);
            return;
        }

        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("cartCount") == null) {
            Integer userId = (Integer) session.getAttribute("userId");

            if (userId != null) {
                CartService cartService = ApplicationContext.getInstance().getBean(CartService.class);
                session.setAttribute("cartCount", cartService.getCartCount(userId));
            } else {
                @SuppressWarnings("unchecked")
                Map<Integer, Integer> cart =
                        (Map<Integer, Integer>) session.getAttribute("sessionCart");
                int count = (cart == null) ? 0
                        : cart.values().stream().mapToInt(Integer::intValue).sum();
                session.setAttribute("cartCount", count);
            }
        }

        chain.doFilter(req, res);
    }
}