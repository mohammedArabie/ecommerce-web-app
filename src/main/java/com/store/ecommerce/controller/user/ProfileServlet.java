package com.store.ecommerce.controller.user;

import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.dto.UserDto;
import com.store.ecommerce.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    private UserService userService;

    @Override
    public void init() {
        userService = ApplicationContext.getInstance().getBean(UserService.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        req.getRequestDispatcher("/views/user/profile.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String action = req.getParameter("action");

        if ("updateProfile".equals(action)) {
            handleUpdateProfile(req, resp, session);
        } else if ("changePassword".equals(action)) {
            handleChangePassword(req, resp, session);
        } else {
            resp.sendRedirect(req.getContextPath() + "/profile");
        }
    }

    private void handleUpdateProfile(HttpServletRequest req,
                                     HttpServletResponse resp,
                                     HttpSession session)
            throws IOException, ServletException {

        UserDto current = (UserDto) session.getAttribute("user");

        String firstName = req.getParameter("firstName");
        String lastName = req.getParameter("lastName");
        String phone = req.getParameter("phone");
        String address = req.getParameter("address");

        if (isBlank(firstName) || isBlank(lastName)) {
            req.setAttribute("profileError", "First and last name are required.");
            req.setAttribute("openProfileEdit", true);
            req.getRequestDispatcher("/views/user/profile.jsp").forward(req, resp);
            return;
        }

        UserDto updated = userService.updateProfile(
                current.getId(), firstName.trim(), lastName.trim(),
                phone == null ? "" : phone.trim(),
                address == null ? "" : address.trim());

        if (updated == null) {
            req.setAttribute("profileError", "Could not update profile. Please try again.");
            req.setAttribute("openProfileEdit", true);
            req.getRequestDispatcher("/views/user/profile.jsp").forward(req, resp);
            return;
        }

        session.setAttribute("user", updated);
        resp.sendRedirect(req.getContextPath() + "/profile?profileSuccess=true");
    }

    private void handleChangePassword(HttpServletRequest req,
                                      HttpServletResponse resp,
                                      HttpSession session)
            throws IOException, ServletException {

        UserDto current = (UserDto) session.getAttribute("user");

        String oldPassword = req.getParameter("oldPassword");
        String newPassword = req.getParameter("newPassword");
        String confirmPassword = req.getParameter("confirmPassword");

        if (isBlank(oldPassword) || isBlank(newPassword) || isBlank(confirmPassword)) {
            req.setAttribute("passwordError", "All password fields are required.");
            req.setAttribute("openPasswordEdit", true);
            req.getRequestDispatcher("/views/user/profile.jsp").forward(req, resp);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            req.setAttribute("passwordError", "New passwords do not match.");
            req.setAttribute("openPasswordEdit", true);
            req.getRequestDispatcher("/views/user/profile.jsp").forward(req, resp);
            return;
        }

        if (newPassword.length() < 8) {
            req.setAttribute("passwordError", "New password must be at least 8 characters.");
            req.setAttribute("openPasswordEdit", true);
            req.getRequestDispatcher("/views/user/profile.jsp").forward(req, resp);
            return;
        }

        boolean changed = userService.changePassword(current.getId(), oldPassword, newPassword);

        if (!changed) {
            req.setAttribute("passwordError", "Current password is incorrect.");
            req.setAttribute("openPasswordEdit", true);
            req.getRequestDispatcher("/views/user/profile.jsp").forward(req, resp);
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/profile?passwordSuccess=true");
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}