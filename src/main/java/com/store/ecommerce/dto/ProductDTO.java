package com.store.ecommerce.dto;

import java.math.BigDecimal;

public class ProductDTO {
    private Integer id;
    private String name;
    private String description;
    private String imageURL;
    private BigDecimal price;

    public ProductDTO() {
    }

    public ProductDTO(Integer id, String name, String description, String imageURL, BigDecimal price) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.imageURL = imageURL;
        this.price = price;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageURL() {
        return imageURL;
    }

    public void setImageURL(String imageURL) {
        this.imageURL = imageURL;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

}
