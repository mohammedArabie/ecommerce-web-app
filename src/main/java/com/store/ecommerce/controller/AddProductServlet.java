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
@WebServlet("/add-product")
public class AddProductServlet extends HttpServlet {

    private static final String UPLOAD_DIR = "C:/ecommerce-uploads/";

    private ProductService productService;

    @Override
    public void init() throws ServletException {
        productService = ApplicationContext.getInstance().getBean(ProductService.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/views/admin/add-product.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String name = req.getParameter("name");
        String description = req.getParameter("description");
        BigDecimal price = new BigDecimal(req.getParameter("price"));
        Part filePart = req.getPart("imageFile");
        String fileName = filePart.getSubmittedFileName();

        if (fileName == null || fileName.isBlank() || filePart.getSize() == 0) {
            resp.sendRedirect(req.getContextPath() + "/add-product?error=no-image");
            return;
        }
        if (!filePart.getContentType().startsWith("image/")) {
            resp.sendRedirect(req.getContextPath() + "/add-product?error=not-image");
            return;
        }

        String uploadPath = getServletContext().getRealPath("/uploads");
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) uploadDir.mkdirs();

        String newFileName = System.currentTimeMillis() + "_" + fileName;
        filePart.write(uploadPath + File.separator + newFileName);

        File savedFile = new File(uploadPath + File.separator + newFileName);
        if (!savedFile.exists()) {
            req.setAttribute("error", "File failed to save. Try again.");
            req.getRequestDispatcher("/views/admin/add-product.jsp").forward(req, resp);
            return;
        }

        ProductDto productDto = new ProductDto(null, name, description, newFileName, price);
        productService.addProduct(productDto);

        resp.sendRedirect(req.getContextPath() + "/product");
    }
}