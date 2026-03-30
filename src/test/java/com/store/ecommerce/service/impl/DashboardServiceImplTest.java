package com.store.ecommerce.service.impl;

import com.store.ecommerce.dto.MonthlyRevenueDto;
import com.store.ecommerce.dto.PerformanceDto;
import com.store.ecommerce.repository.OrderRepository;
import com.store.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@DisplayName("DashboardServiceImpl")
public class DashboardServiceImplTest extends BaseServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private UserRepository userRepository;

    private DashboardServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new DashboardServiceImpl(orderRepository, userRepository, transactionManager);
    }

    // ════════════════════════════════════════════════════════════════════════
    // getPerformance()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("getPerformance()")
    class GetPerformance {

        @Test
        @DisplayName("maps totalRevenue, totalOrders, and totalVisitors from repositories")
        void mapsAllFields() {
            when(orderRepository.getTotalSales()).thenReturn(1500.0);
            when(orderRepository.countTotalOrders()).thenReturn(12L);
            when(userRepository.countAllUsers()).thenReturn(45L);

            PerformanceDto dto = service.getPerformance();

            assertNotNull(dto);
            assertEquals(1500.0, dto.getTotalRevenue(), 0.001);
            assertEquals(12L, dto.getTotalOrder());
            assertEquals(45L, dto.getTotalVisitor());
        }

        @Test
        @DisplayName("handles zero values from all repositories without error")
        void allZeroValues_returnsZeroes() {
            when(orderRepository.getTotalSales()).thenReturn(0.0);
            when(orderRepository.countTotalOrders()).thenReturn(0L);
            when(userRepository.countAllUsers()).thenReturn(0L);

            PerformanceDto dto = service.getPerformance();

            assertEquals(0.0, dto.getTotalRevenue(), 0.001);
            assertEquals(0L, dto.getTotalOrder());
            assertEquals(0L, dto.getTotalVisitor());
        }

        @Test
        @DisplayName("handles very large revenue values without precision loss")
        void largeRevenue_noOverflow() {
            double largeRevenue = 9_999_999.99;
            when(orderRepository.getTotalSales()).thenReturn(largeRevenue);
            when(orderRepository.countTotalOrders()).thenReturn(100_000L);
            when(userRepository.countAllUsers()).thenReturn(50_000L);

            PerformanceDto dto = service.getPerformance();

            assertEquals(largeRevenue, dto.getTotalRevenue(), 0.01);
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // getMonthlyRevenue()
    // ════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("getMonthlyRevenue()")
    class GetMonthlyRevenue {

        @Test
        @DisplayName("returns empty list when no orders have been placed")
        void noOrders_returnsEmpty() {
            when(orderRepository.getSalesPerformance())
                    .thenReturn(List.<Object[]>of());

            assertTrue(service.getMonthlyRevenue().isEmpty());
        }

        @Test
        @DisplayName("maps each Object[] row to a MonthlyRevenueDto with correct month and revenue")
        void mapsRowsCorrectly() {
            Object[] jan = {"January", new BigDecimal("1500.00")};
            Object[] feb = {"February", new BigDecimal("2300.50")};

            when(orderRepository.getSalesPerformance())
                    .thenReturn(Arrays.<Object[]>asList(jan, feb));

            List<MonthlyRevenueDto> result = service.getMonthlyRevenue();

            assertEquals(2, result.size());

            MonthlyRevenueDto janDto = result.get(0);
            assertEquals("January", janDto.getMonth());
            assertEquals(1500.0, janDto.getRevenue(), 0.001);

            MonthlyRevenueDto febDto = result.get(1);
            assertEquals("February", febDto.getMonth());
            assertEquals(2300.5, febDto.getRevenue(), 0.001);
        }


        @Test
        @DisplayName("handles a single month correctly")
        void singleMonth_singleDto() {
            Object[] row = {"March", new BigDecimal("750.00")};
            when(orderRepository.getSalesPerformance())
                    .thenReturn(Arrays.<Object[]>asList(row));

            List<MonthlyRevenueDto> result = service.getMonthlyRevenue();

            assertEquals(1, result.size());
            assertEquals("March", result.get(0).getMonth());
            assertEquals(750.0, result.get(0).getRevenue(), 0.001);
        }

        @Test
        @DisplayName("handles all twelve months without error")
        void allTwelveMonths_returnsAll() {
            String[] months = {
                    "January", "February", "March", "April", "May", "June",
                    "July", "August", "September", "October", "November", "December"
            };
            List<Object[]> rows = java.util.Arrays.stream(months)
                    .map(m -> new Object[]{m, new BigDecimal("1000.00")})
                    .toList();
            when(orderRepository.getSalesPerformance()).thenReturn(rows);

            assertEquals(12, service.getMonthlyRevenue().size());
        }

        @Test
        @DisplayName("converts BigDecimal revenue to Double correctly (including decimals)")
        void bigDecimalToDouble_precisionMaintained() {
            Object[] row = {"April", new BigDecimal("1234.56")};
            when(orderRepository.getSalesPerformance()).thenReturn(List.<Object[]>of(row));

            double revenue = service.getMonthlyRevenue().get(0).getRevenue();
            assertEquals(1234.56, revenue, 0.001);
        }
    }
}