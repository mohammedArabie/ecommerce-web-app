package com.store.ecommerce.service.impl;

import com.store.ecommerce.dto.MonthlyRevenueDto;
import com.store.ecommerce.dto.PerformanceDto;
import com.store.ecommerce.persistence.transaction.TransactionManager;
import com.store.ecommerce.repository.OrderRepository;
import com.store.ecommerce.repository.UserRepository;
import com.store.ecommerce.service.DashboardService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class DashboardServiceImpl implements DashboardService {
    private OrderRepository orderRepository;
    private UserRepository userRepository;
    private final TransactionManager transactionManager;

    public DashboardServiceImpl(OrderRepository orderRepository, UserRepository userRepository, TransactionManager transactionManager) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.transactionManager = transactionManager;
    }

    @Override
    public PerformanceDto getPerformance() {
        return transactionManager.executeReadOnly(() -> {
            Double totalRevenue = orderRepository.getTotalSales();
            Long totalOrder = orderRepository.countTotalOrders();
            Long totalVisitor = userRepository.countAllUsers();

            double safeRevenue = (totalRevenue != null) ? totalRevenue : 0.0;
            long safeOrders = (totalOrder != null) ? totalOrder : 0L;
            long safeVisitors = (totalVisitor != null) ? totalVisitor : 0L;

            return new PerformanceDto(safeRevenue, safeOrders, safeVisitors);
        });
    }

    @Override
    public List<MonthlyRevenueDto> getMonthlyRevenue() {
        return transactionManager.executeReadOnly(() -> {
            List<Object[]> results = orderRepository.getSalesPerformance();

            List<MonthlyRevenueDto> list = new ArrayList<>();

            for (Object[] row : results) {
                String month = row[0].toString();
                BigDecimal bdRevenue = (BigDecimal) row[1];
                Double revenue = bdRevenue.doubleValue();

                list.add(new MonthlyRevenueDto(month, revenue));
            }

            return list;
        });
    }
}
