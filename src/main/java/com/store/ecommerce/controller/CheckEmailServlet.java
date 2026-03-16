package com.store.ecommerce.controller;

import com.google.gson.Gson;
import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.service.UserServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet("/check-email")
public class CheckEmailServlet extends HttpServlet {

    private UserServiceImpl userServiceImpl;

    @Override
    public void init() {
        ApplicationContext.getInstance().initialize();
        userServiceImpl = ApplicationContext.getInstance().getBean(UserServiceImpl.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String email = req.getParameter("email");
        boolean isTaken = false;
        if (email != null && !email.trim().isEmpty()) {
            isTaken = userServiceImpl.isEmailTaken(email.trim());
        }
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(ApplicationContext.getInstance()
                .getBean(Gson.class).toJson(Map.of("taken", isTaken)));
    }
}