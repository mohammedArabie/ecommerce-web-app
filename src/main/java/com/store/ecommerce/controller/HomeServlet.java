package com.store.ecommerce.controller;

import com.store.ecommerce.Dto.ProductDTO;
import com.store.ecommerce.persistence.provider.EntityManagerFactoryProvider;
import com.store.ecommerce.persistence.transaction.JpaTransactionManager;
import com.store.ecommerce.persistence.transaction.TransactionManager;
import com.store.ecommerce.service.Impl.ProductServiceImpl;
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
    private TransactionManager transactionManager;

    @Override
    public void init() throws ServletException {
        EntityManagerFactory emf = EntityManagerFactoryProvider.getInstance().getEntityManagerFactory();

        this.transactionManager = new JpaTransactionManager(emf);

        this.productService = new ProductServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<ProductDTO> products = transactionManager.executeReadOnly(() -> {
            return productService.getAllProducts();
        });
        request.setAttribute("products", products);
        request.getRequestDispatcher("/views/user/home.jsp").forward(request, response);
    }
}