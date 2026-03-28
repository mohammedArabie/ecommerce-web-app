package com.store.ecommerce.controller.user;

import com.store.ecommerce.context.ApplicationContext;
import com.store.ecommerce.dto.CategoryDto;
import com.store.ecommerce.dto.ProductDTO;
import com.store.ecommerce.service.CategoryService;
import com.store.ecommerce.service.ProductService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/shop")
public class ShopServlet extends HttpServlet {

    private ProductService productService;
    private CategoryService categoryService;

    @Override
    public void init() {
        productService = ApplicationContext.getInstance().getBean(ProductService.class);
        categoryService = ApplicationContext.getInstance().getBean(CategoryService.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String searchParam = req.getParameter("search");
        String categoryParam = req.getParameter("categoryId");
        String minParam = req.getParameter("minPrice");
        String maxParam = req.getParameter("maxPrice");

        Integer categoryId = null;
        Double minPrice = null;
        Double maxPrice = null;
        String search = (searchParam != null && !searchParam.isBlank())
                ? searchParam.trim() : null;

        try {
            if (categoryParam != null && !categoryParam.isBlank())
                categoryId = Integer.parseInt(categoryParam);
        } catch (NumberFormatException ignored) {
        }

        try {
            if (minParam != null && !minParam.isBlank())
                minPrice = Double.parseDouble(minParam);
        } catch (NumberFormatException ignored) {
        }

        try {
            if (maxParam != null && !maxParam.isBlank())
                maxPrice = Double.parseDouble(maxParam);
        } catch (NumberFormatException ignored) {
        }

        List<ProductDTO> products = productService.getFilteredProducts(
                categoryId, minPrice, maxPrice, search);
        List<CategoryDto> categories = categoryService.getAllCategories();
        BigDecimal maxPossible = productService.getMaxPrice();

        req.setAttribute("products", products);
        req.setAttribute("categories", categories);
        req.setAttribute("maxPossible", maxPossible.intValue());
        req.setAttribute("selectedCat", categoryId);
        req.setAttribute("selectedMin", minPrice != null ? minPrice.intValue() : 0);
        req.setAttribute("selectedMax", maxPrice != null ? maxPrice.intValue() : maxPossible.intValue());
        req.setAttribute("searchQuery", search != null ? search : "");

        req.getRequestDispatcher("/views/user/shop.jsp").forward(req, resp);
    }
}