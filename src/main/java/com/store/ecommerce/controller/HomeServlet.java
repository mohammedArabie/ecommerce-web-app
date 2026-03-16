package com.store.ecommerce.controller;

import com.store.ecommerce.Dto.ProductDTO;
import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.persistence.provider.EntityManagerFactoryProvider;
import com.store.ecommerce.persistence.transaction.JpaTransactionManager;
import com.store.ecommerce.persistence.transaction.TransactionManager;
import com.store.ecommerce.service.impl.ProductServiceImpl;
import com.store.ecommerce.service.ProductService;
import jakarta.persistence.EntityManagerFactory;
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

        List<ProductDTO> products = productService.getAllProducts();
        request.setAttribute("products", products);
        request.getRequestDispatcher("/views/user/home.jsp").forward(request, response);
    }
}