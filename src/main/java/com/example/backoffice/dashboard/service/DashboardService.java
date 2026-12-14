package com.example.backoffice.dashboard.service;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backoffice.admin.repository.AdminRepository;
import com.example.backoffice.customer.entity.CustomerStatus;
import com.example.backoffice.customer.repository.CustomerRepository;
import com.example.backoffice.dashboard.dto.DashboardResponseDto;
import com.example.backoffice.dashboard.dto.DashboardResponseDto.ChartsDto;
import com.example.backoffice.dashboard.dto.DashboardResponseDto.RecentOrderDto;
import com.example.backoffice.dashboard.dto.DashboardResponseDto.SummaryDto;
import com.example.backoffice.dashboard.dto.DashboardResponseDto.WidgetsDto;
import com.example.backoffice.order.repository.OrderRepository;
import com.example.backoffice.product.entity.ProductCategory;
import com.example.backoffice.product.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {
    private static final int LOW_STOCK = 5;

    private final AdminRepository adminRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    //private final ReviewRepository reviewRepository;

    public DashboardResponseDto getDashboard() {
        LocalDate today = LocalDate.now();

        // SummaryDto
        long totalAdmins = 0;
        long activeAdmins = 0;

        long totalCustomers = 0;
        long activeCustomers = 0;

        long totalProducts = 0;
        long lowStockProducts = 0;

        long totalOrders = 0;
        long todayOrders = 0;

        long totalReviews = 0;
        double averageRating = 0;

        // WidgetsDto
        long totalSales = 0;
        long todaySales = 0;

        long pendingOrders = 0;
        long shippingOrders = 0;
        long deliveredOrders = 0;
        long outOfStockProducts = 0;

        // ChartsDto
        Map<Integer, Long> reviewRatingDistribution = new LinkedHashMap<>();
        Map<CustomerStatus, Long> customerStatusDistribution = new EnumMap<>(CustomerStatus.class);
        Map<ProductCategory, Long> productCategoryDistribution = new EnumMap<>(ProductCategory.class);

        // List<RecentOrderDto>
        List<RecentOrderDto> recentOrders = null;

        SummaryDto summary = new SummaryDto(
            totalAdmins,
            activeAdmins,
            totalCustomers,
            activeCustomers,
            totalProducts,
            lowStockProducts,
            totalOrders,
            todayOrders,
            totalReviews,
            averageRating
        );
        
        WidgetsDto widgets = new WidgetsDto(
                totalSales,
                todaySales,
                pendingOrders,
                shippingOrders,
                deliveredOrders,
                lowStockProducts,
                outOfStockProducts
        );

        ChartsDto charts = new ChartsDto(
                reviewRatingDistribution,
                customerStatusDistribution,
                productCategoryDistribution
        );

        return new DashboardResponseDto(summary, widgets, charts, recentOrders);
    }
}
