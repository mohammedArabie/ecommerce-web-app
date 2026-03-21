package com.store.ecommerce.controller;

import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.dto.ProductDto;
import com.store.ecommerce.service.ProductService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;

@MultipartConfig
@WebServlet("/edit")
public class EditProductServlet extends HttpServlet {

    private static final String UPLOAD_DIR = "C:/ecommerce-uploads/";

    private ProductService productService;

    @Override
    public void init() {
        productService = ApplicationContext.getInstance().getBean(ProductService.class);

        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) dir.mkdirs();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int id = Integer.parseInt(req.getParameter("id"));
        ProductDto product = productService.getProductById(id);
        req.setAttribute("product", product);
        req.getRequestDispatcher("/views/admin/edit-product.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Integer id          = Integer.parseInt(req.getParameter("id"));
        String name         = req.getParameter("name");
        String description  = req.getParameter("description");
        BigDecimal price    = new BigDecimal(req.getParameter("price"));

        ProductDto existing = productService.getProductById(id);
        String imagePath    = existing.getImageURL();

        Part filePart = req.getPart("imageFile");

        if (filePart != null && filePart.getSize() > 0) {

            if (!filePart.getContentType().startsWith("image/")) {
                req.setAttribute("product", existing);
                req.setAttribute("error", "Only image files are allowed.");
                req.getRequestDispatcher("/views/admin/edit-product.jsp").forward(req, resp);
                return;
            }

            String newFileName = System.currentTimeMillis() + "_" + filePart.getSubmittedFileName();
            filePart.write(UPLOAD_DIR + newFileName);

            imagePath = newFileName;
        }

        ProductDto updated = new ProductDto(id, name, description, imagePath, price);
        productService.updateProduct(updated);

        resp.sendRedirect(req.getContextPath() + "/product");
    }
}

