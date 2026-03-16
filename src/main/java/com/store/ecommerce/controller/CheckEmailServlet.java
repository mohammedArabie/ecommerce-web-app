package com.store.ecommerce.controller;

import com.google.gson.Gson;
import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet("/check-email")
public class CheckEmailServlet extends HttpServlet {

    private UserService userService;
    private Gson gson;

    @Override
    public void init() {
        userService = ApplicationContext.getInstance().getBean(UserService.class);
        gson = ApplicationContext.getInstance().getBean(Gson.class);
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
        resp.getWriter().write(gson.toJson(Map.of("taken", isTaken)));
    }
}