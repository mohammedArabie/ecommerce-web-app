package com.store.ecommerce.controller;

import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.entity.User;
import com.store.ecommerce.service.UserServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/signup")
public class SignupServlet extends HttpServlet {

    private UserServiceImpl userServiceImpl;

    @Override
    public void init() {
        userServiceImpl = ApplicationContext.getInstance().getBean(UserServiceImpl.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/views/user/signup.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String firstName = req.getParameter("firstName");
        String lastName  = req.getParameter("lastName");
        String email     = req.getParameter("email");
        String password  = req.getParameter("password");
        String address   = req.getParameter("address");
        String phone     = req.getParameter("phone");

        User user = userServiceImpl.signup(firstName, lastName, email, password, address, phone);

        if (user != null) {
            HttpSession session = req.getSession();
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getUserId());
            session.setAttribute("role", user.getRole().name());
            //TODO: home , cart Session
            resp.sendRedirect(req.getContextPath() + "/index.jsp");
        } else {
            req.setAttribute("errorMessage", "Email is already registered.");
            req.setAttribute("firstName", firstName);
            req.setAttribute("lastName",  lastName);
            req.setAttribute("email",     email);
            req.setAttribute("address",   address);
            req.setAttribute("phone",     phone);
            req.getRequestDispatcher("/signup.jsp").forward(req, resp);
        }
    }
}
