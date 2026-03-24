package com.store.ecommerce.dto;

public class PerformanceDto {
    private Double totalRevenue;
    private Long totalOrder;
    private Long totalVisitor;

    public PerformanceDto() {
    }

    public PerformanceDto(Double totalRevenue, Long totalOrder, Long totalVisitor) {
        this.totalRevenue = totalRevenue;
        this.totalOrder = totalOrder;
        this.totalVisitor = totalVisitor;
    }

    public Double getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(Double totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public Long getTotalOrder() {
        return totalOrder;
    }

    public void setTotalOrder(Long totalOrder) {
        this.totalOrder = totalOrder;
    }

    public Long getTotalVisitor() {
        return totalVisitor;
    }

    public void setTotalVisitor(Long totalVisitor) {
        this.totalVisitor = totalVisitor;
    }
}
