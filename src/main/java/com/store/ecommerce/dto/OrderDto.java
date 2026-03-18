package com.store.ecommerce.dto;


import com.store.ecommerce.entity.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Objects;

public class OrderDto implements Serializable {
    private final Integer id;
    private final UserDto user;
    @NotNull
    private final BigDecimal totalAmount;
    private final OrderStatus status;
    private final Instant createdAt;
    private final List<OrderItemDto> orderItems;

    public OrderDto(Integer id, UserDto user, BigDecimal totalAmount, OrderStatus status, Instant createdAt, List<OrderItemDto> orderItems) {
        this.id = id;
        this.user = user;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
        this.orderItems = orderItems;
    }

    public Integer getId() {
        return id;
    }

    public UserDto getUser() {
        return user;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Date getCreatedAtAsDate() {
        if (this.createdAt != null) {
            return java.util.Date.from(this.createdAt);
        }
        return null;
    }

    public List<OrderItemDto> getOrderItems() {
        return orderItems;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderDto entity = (OrderDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.user, entity.user) &&
                Objects.equals(this.totalAmount, entity.totalAmount) &&
                Objects.equals(this.status, entity.status) &&
                Objects.equals(this.createdAt, entity.createdAt) &&
                Objects.equals(this.orderItems, entity.orderItems);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, user, totalAmount, status, createdAt, orderItems);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "user = " + user + ", " +
                "totalAmount = " + totalAmount + ", " +
                "status = " + status + ", " +
                "createdAt = " + createdAt + ", " +
                "orderItems = " + orderItems + ")";
    }
}