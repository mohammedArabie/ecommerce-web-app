package com.store.ecommerce.service;

import com.store.ecommerce.dto.MonthlyRevenueDto;
import com.store.ecommerce.dto.PerformanceDto;

import java.util.List;

public interface DashboardService {
    PerformanceDto getPerformance();

    List<MonthlyRevenueDto> getMonthlyRevenue();
}
