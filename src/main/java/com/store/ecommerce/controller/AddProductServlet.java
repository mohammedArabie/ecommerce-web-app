package com.store.ecommerce.controller;

import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.dto.ProductDTO;
import com.store.ecommerce.service.ProductService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Paths;

@MultipartConfig
@WebServlet("/admin/add-product")
public class AddProductServlet extends HttpServlet {

    private ProductService productService;

    @Override
    public void init() throws ServletException {
        productService = ApplicationContext.getInstance().getBean(ProductService.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("products", productService.getAllProducts());
        req.getRequestDispatcher("/views/admin/add-product.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String name = req.getParameter("name");
        String description = req.getParameter("description");

        BigDecimal price;
        try {
            price = new BigDecimal(req.getParameter("price"));
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/add-product?error=invalid-price");
            return;
        }

        InputStream imageStream = null;
        String extension = ".jpg";
        Part filePart = req.getPart("imageFile");
        if (filePart != null && filePart.getSize() > 0) {
            imageStream = filePart.getInputStream();
            String original = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
            extension = original.contains(".") ? original.substring(original.lastIndexOf(".")) : ".jpg";
        }

        String savePath = getServletContext().getRealPath("/images/products"); // imgURL

        ProductDTO dto = new ProductDTO(null, name, description, null, price);
        productService.addProduct(dto, imageStream, extension, savePath);

        resp.sendRedirect(req.getContextPath() + "/admin/product");
    }
}