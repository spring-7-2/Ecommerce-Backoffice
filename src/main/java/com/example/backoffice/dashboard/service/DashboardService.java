package com.example.backoffice.dashboard.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backoffice.admin.entity.AdminStatus;
import com.example.backoffice.admin.repository.AdminRepository;
import com.example.backoffice.customer.entity.CustomerStatus;
import com.example.backoffice.customer.repository.CustomerRepository;
import com.example.backoffice.dashboard.dto.DashboardResponseDto;
import com.example.backoffice.dashboard.dto.DashboardResponseDto.ChartsDto;
import com.example.backoffice.dashboard.dto.DashboardResponseDto.RecentOrderDto;
import com.example.backoffice.dashboard.dto.DashboardResponseDto.SummaryDto;
import com.example.backoffice.dashboard.dto.DashboardResponseDto.WidgetsDto;
import com.example.backoffice.order.entity.OrderStatus;
import com.example.backoffice.order.repository.OrderRepository;
import com.example.backoffice.product.entity.ProductCategory;
import com.example.backoffice.product.repository.ProductRepository;
import com.example.backoffice.review.repository.ReviewRepository;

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
    private final ReviewRepository reviewRepository;

    public DashboardResponseDto getDashboard() {
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();

        // SummaryDto
        long totalAdmins = adminRepository.countByIsDeletedFalse();
        long activeAdmins = adminRepository.countByIsDeletedFalseAndStatus(AdminStatus.ACTIVE);

        long totalCustomers = customerRepository.countByIsDeletedFalse();
        long activeCustomers = customerRepository.countByIsDeletedFalseAndStatus(CustomerStatus.ACTIVE);

        long totalProducts = productRepository.countByIsDeletedFalse();
        long lowStockProducts = productRepository.countByIsDeletedFalseAndStockLessThanEqual(LOW_STOCK);

        long totalOrders = orderRepository.count();
        long todayOrders = orderRepository.countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(startOfToday, startOfToday.plusDays(1));

        long totalReviews = reviewRepository.countByIsDeletedFalse();
        Double avgRating = reviewRepository.findAverageRating();
        double averageRating = avgRating != null ? avgRating : 0.0;

        // WidgetsDto
        long totalSales = orderRepository.sumTotalSales(OrderStatus.CANCELED);
        long todaySales = orderRepository.sumTodaySales(startOfToday, startOfToday.plusDays(1), OrderStatus.CANCELED);

        long pendingOrders = orderRepository.countByStatus(OrderStatus.PENDING);
        long shippingOrders = orderRepository.countByStatus(OrderStatus.SHIPPING);
        long deliveredOrders = orderRepository.countByStatus(OrderStatus.DELIVERED);
        long outOfStockProducts = productRepository.countByIsDeletedFalseAndStockLessThanEqual(0);
        // 주문 논리 삭제 반영 후 아래 코드로 수정
        // long pendingOrders = orderRepository.countByIsDeletedFalseAndStatus(OrderStatus.PENDING);
        // long shippingOrders = orderRepository.countByIsDeletedFalseAndStatus(OrderStatus.SHIPPING);
        // long deliveredOrders = orderRepository.countByIsDeletedFalseAndStatus(OrderStatus.DELIVERED);

        // ChartsDto
        Map<Integer, Long> reviewRatingDistribution = new LinkedHashMap<>();
        for (int rating = 1; rating <= 5; rating++) {
            reviewRatingDistribution.put(rating, reviewRepository.countByIsDeletedFalseAndRating(rating));
        }

        Map<CustomerStatus, Long> customerStatusDistribution = new EnumMap<>(CustomerStatus.class);
        for (CustomerStatus status : CustomerStatus.values()) {
            customerStatusDistribution.put(status, customerRepository.countByIsDeletedFalseAndStatus(status));
        }

        Map<ProductCategory, Long> productCategoryDistribution = new EnumMap<>(ProductCategory.class);
        for (ProductCategory category : ProductCategory.values()) {
            productCategoryDistribution.put(category, productRepository.countByIsDeletedFalseAndCategory(category));
        }

        // List<RecentOrderDto>
        List<RecentOrderDto> recentOrders = orderRepository
                .findRecentOrders(PageRequest.of(0, 10))
                .stream()
                .map(RecentOrderDto::from)
                .toList();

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
