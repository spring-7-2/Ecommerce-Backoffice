package com.example.backoffice.dashboard.dto;

import java.util.List;
import java.util.Map;

import com.example.backoffice.customer.entity.CustomerStatus;
import com.example.backoffice.order.entity.Order;
import com.example.backoffice.order.entity.OrderStatus;
import com.example.backoffice.product.entity.ProductCategory;

public record DashboardResponseDto(
    SummaryDto summary,
    WidgetsDto widgets,
    ChartsDto charts,
    List<RecentOrderDto> recentOrders
) {
    public record SummaryDto(        
        long totalAdmins,
        long activeAdmins,
        long totalCustomers,
        long activeCustomers,
        long totalProducts,
        long lowStockProducts,
        long totalOrders,
        long todayOrders,
        long totalReviews,
        double averageRating
    ) {
    }

    public record WidgetsDto(
        long totalSales,
        long todaySales,
        long pendingOrders,
        long shippingOrders,
        long deliveredOrders,
        long lowStockProducts,
        long outOfStockProducts
    ) {
    }

    public record ChartsDto(
        Map<Integer, Long> reviewRatingDistribution,
        Map<CustomerStatus, Long> customerStatusDistribution,
        Map<ProductCategory, Long> productCategoryDistribution
    ) {
    }

    public record RecentOrderDto(
        Long orderId,
        String orderNumber,
        String customerName,
        String productName,
        Long totalPrice,
        OrderStatus status
    ) {
        public static RecentOrderDto from(Order order) {
            return new RecentOrderDto(
                order.getId(),
                order.getOrderNumber(),
                order.getCustomer().getName(),
                null, // order.getProduct().getName(),
                order.getTotalPrice(),
                order.getStatus()
            );
        }
    }
}
