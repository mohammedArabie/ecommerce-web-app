package com.store.ecommerce.controller.dashboard;

import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.dto.UserDto;
import com.store.ecommerce.service.UserService;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/user")
public class UserServlet extends HttpServlet {
    private UserService userService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        userService = ApplicationContext.getInstance().getBean(UserService.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String userIdParam = req.getParameter("userId");

        if (userIdParam != null) {
            int userId = Integer.parseInt(userIdParam);
            UserDto userDto = userService.getUserById(userId);
            req.setAttribute("user", userDto);
            System.out.println("Forwarding to: " + getServletContext().getRealPath("/views/admin/user-details.jsp"));
            req.getRequestDispatcher("/views/admin/user-details.jsp").forward(req, resp);
        } else {

            List<UserDto> users = userService.getAllUsers();
            req.setAttribute("users", users);
            req.setAttribute("totalUsers", users.size());
            req.getRequestDispatcher("/views/admin/customer.jsp").forward(req, resp);
        }
    }
}
