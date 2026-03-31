package com.store.ecommerce.controller.dashboard;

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
@WebServlet("/admin/edit-product")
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
            resp.sendRedirect(req.getContextPath() + "/admin/product?error=invalid-id");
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
            resp.sendRedirect(req.getContextPath() + "/admin/edit-product?id=" + id + "&error=invalid-price");
            return;
        }

        ProductDTO existingProduct = productService.getProductById(id);

        String stockParam = req.getParameter("stock");
        int stockQuantity;
        if (stockParam != null && !stockParam.trim().isEmpty()) {
            stockQuantity = Integer.parseInt(stockParam);
        } else {
            stockQuantity = existingProduct.getStockQuantity();
        }
        String categoryName = existingProduct.getCategoryName();
        InputStream imageStream = null;
        String extension = ".jpg";
        Part filePart = req.getPart("imageFile");
        if (filePart != null && filePart.getSize() > 0) {
            if (!filePart.getContentType().startsWith("image/")) {
                req.setAttribute("product", existingProduct);
                req.setAttribute("error", "Only image files are allowed.");
                req.getRequestDispatcher("/views/admin/edit-product.jsp").forward(req, resp);
                return;
            }
            imageStream = filePart.getInputStream();
            String original = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
            extension = original.contains(".") ? original.substring(original.lastIndexOf(".")) : ".jpg";
        }

        ProductDTO updatedProduct = new ProductDTO(id, name, description, existingProduct.getImageURL(), price, stockQuantity, categoryName, null);
        productService.updateProduct(updatedProduct, imageStream, extension);

        resp.sendRedirect(req.getContextPath() + "/admin/product");
    }
}