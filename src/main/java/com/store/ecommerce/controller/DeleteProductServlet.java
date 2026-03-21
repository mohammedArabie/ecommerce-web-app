package com.store.ecommerce.controller;

import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.service.ProductService;
import com.store.ecommerce.service.impl.ProductServiceImpl;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/delete")
public class DeleteProductServlet extends HttpServlet{
    private ProductService productService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        productService = ApplicationContext.getInstance().getBean(ProductService.class);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = Integer.parseInt(req.getParameter("id"));
        productService.deleteProduct(id);
        resp.sendRedirect(req.getContextPath() + "/product");
    }
}
