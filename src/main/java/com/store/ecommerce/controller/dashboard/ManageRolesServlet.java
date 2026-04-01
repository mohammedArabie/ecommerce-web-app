package com.store.ecommerce.controller.dashboard;

import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.entity.enums.UserRole;
import com.store.ecommerce.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/admin/manage-roles")
public class ManageRolesServlet extends HttpServlet {

    private UserService userService;

    @Override
    public void init() throws ServletException {
        userService = ApplicationContext.getInstance().getBean(UserService.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Fetch all users to display in the table
        req.setAttribute("users", userService.getAllUsers());
        req.getRequestDispatcher("/views/admin/manage-roles.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            int userId = Integer.parseInt(req.getParameter("userId"));
            String roleStr = req.getParameter("role");

            // Convert the HTML String back into your strict UserRole Enum
            UserRole newRole = UserRole.valueOf(roleStr);

            // Update the user's role in the database
            userService.updateUserRole(userId, newRole);

            // Redirect back with success message
            resp.sendRedirect(req.getContextPath() + "/admin/manage-roles?success=true");

        } catch (IllegalArgumentException e) {
            // This catches errors if someone tries to hack the HTML and submit a fake role
            resp.sendRedirect(req.getContextPath() + "/admin/manage-roles?error=true");
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/admin/manage-roles?error=true");
        }
    }
}