package com.store.ecommerce.controller;

import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/check-email")
public class CheckEmailServlet extends HttpServlet {

    private UserService userService;

    @Override
    public void init() {
        ApplicationContext.getInstance().initialize();
        userService = ApplicationContext.getInstance().getBean(UserService.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String email = req.getParameter("email");
        boolean isTaken = false;
        if (email != null && !email.trim().isEmpty()) {
            isTaken = userService.isEmailTaken(email.trim());
        }
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write("{\"taken\": " + isTaken + "}");
    }
}