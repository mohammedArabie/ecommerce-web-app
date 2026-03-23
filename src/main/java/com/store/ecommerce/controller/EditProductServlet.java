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

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Paths;
import java.util.UUID;

@MultipartConfig
@WebServlet("/edit")
public class EditProductServlet extends HttpServlet {

    private ProductService productService;

    @Override
    public void init() throws ServletException {
        productService = ApplicationContext.getInstance().getBean(ProductService.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            ProductDTO product = productService.getProductById(id);
            req.setAttribute("product", product);
            req.getRequestDispatcher("/views/admin/edit-product.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/product?error=invalid-id");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int id = Integer.parseInt(req.getParameter("id"));
        String name = req.getParameter("name");
        String description = req.getParameter("description");
        BigDecimal price;

        try {
            price = new BigDecimal(req.getParameter("price"));
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/edit-product?id=" + id + "&error=invalid-price");
            return;
        }

        ProductDTO existingProduct = productService.getProductById(id);
        String imagePathToStore = existingProduct.getImageURL();

        Part filePart = req.getPart("imageFile");

        if (filePart != null && filePart.getSize() > 0) {
            if (!filePart.getContentType().startsWith("image/")) {
                req.setAttribute("product", existingProduct);
                req.setAttribute("error", "Only image files are allowed.");
                req.getRequestDispatcher("/views/admin/edit-product.jsp").forward(req, resp);
                return;
            }

            String uploadDir = getUploadDir();
            File uploadFolder = new File(uploadDir);
            if (!uploadFolder.exists()) uploadFolder.mkdirs();

            String originalName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
            String extension = originalName.contains(".") ? originalName.substring(originalName.lastIndexOf(".")) : ".jpg";
            String fileName = UUID.randomUUID().toString() + extension;

            filePart.write(uploadDir + File.separator + fileName);

            imagePathToStore = "/images/products/" + fileName;

        }

        ProductDTO updatedProduct = new ProductDTO(id, name, description, imagePathToStore, price);
        productService.updateProduct(updatedProduct);

        resp.sendRedirect(req.getContextPath() + "/product");
    }

    private String getUploadDir() {
        return System.getProperty("catalina.home")
                + File.separator + "uploads"
                + File.separator + "products";
    }
}