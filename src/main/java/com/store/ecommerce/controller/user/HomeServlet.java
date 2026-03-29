package com.store.ecommerce.controller.user;

import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.dto.ProductDTO;
import com.store.ecommerce.service.ProductService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {

    private ProductService productService;


    @Override
    public void init() throws ServletException {
        productService = ApplicationContext.getInstance().getBean(ProductService.class);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<ProductDTO> products = productService.getBenchmarkProducts();
        request.setAttribute("products", products);
        request.getRequestDispatcher("/views/user/home.jsp").forward(request, response);
    }
}