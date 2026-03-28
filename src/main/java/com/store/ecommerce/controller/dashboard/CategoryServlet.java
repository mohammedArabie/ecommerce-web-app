package com.store.ecommerce.controller.dashboard;

import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.dto.CategoryDto;
import com.store.ecommerce.service.CategoryService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/categories")
public class CategoryServlet extends HttpServlet {
    private CategoryService categoryService;

    @Override
    public void init() throws ServletException {
        categoryService = ApplicationContext.getInstance().getBean(CategoryService.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("edit".equals(action)) {
            showEditForm(req, resp);
        } else if ("delete".equals(action)) {
            deleteCategory(req, resp);
        } else {
            listCategories(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("update".equals(action)) {
            updateCategory(resp, req);
        } else {
            addCategory(req, resp);
        }
    }

    private void listCategories(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<CategoryDto> categories = categoryService.getAllCategories();
        req.setAttribute("categories", categories);
        req.getRequestDispatcher("/views/admin/category.jsp").forward(req, resp);
    }

    private void addCategory(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String name = req.getParameter("name");
        String description = req.getParameter("description");

        CategoryDto categoryDto = new CategoryDto(null, name, description);
        categoryService.addCategory(categoryDto);

        resp.sendRedirect(req.getContextPath() + "/admin/categories");
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("id"));
        CategoryDto category = categoryService.getCategoryById(id);

        req.setAttribute("category", category);
        req.getRequestDispatcher("/views/admin/category.jsp").forward(req, resp);
    }

    private void updateCategory(HttpServletResponse resp, HttpServletRequest req) throws ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("id"));
        String name = req.getParameter("name");
        String description = req.getParameter("description");

        CategoryDto categoryDto = new CategoryDto(id, name, description);
        categoryService.updateCategory(categoryDto);

        resp.sendRedirect(req.getContextPath() + "/admin/categories");
    }

    private void deleteCategory(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("id"));
        categoryService.deleteCategory(id);

        resp.sendRedirect(req.getContextPath() + "/admin/categories");
    }
}
