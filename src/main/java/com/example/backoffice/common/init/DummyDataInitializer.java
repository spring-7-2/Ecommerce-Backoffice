package com.example.backoffice.common.init;

import java.util.List;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.annotation.Transactional;

import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.admin.entity.AdminRole;
import com.example.backoffice.admin.repository.AdminRepository;
import com.example.backoffice.common.config.PasswordEncoder;
import com.example.backoffice.customer.entity.Customer;
import com.example.backoffice.customer.entity.CustomerStatus;
import com.example.backoffice.customer.repository.CustomerRepository;
import com.example.backoffice.order.entity.Order;
import com.example.backoffice.order.entity.OrderStatus;
import com.example.backoffice.order.repository.OrderRepository;
import com.example.backoffice.product.entity.Product;
import com.example.backoffice.product.entity.ProductCategory;
import com.example.backoffice.product.entity.ProductStatus;
import com.example.backoffice.product.repository.ProductRepository;
import com.example.backoffice.review.entity.Review;
import com.example.backoffice.review.repository.ReviewRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
@Profile("local")
public class DummyDataInitializer {
    private final AdminRepository adminRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final ReviewRepository reviewRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    @Transactional
    public ApplicationRunner initDummyData() {
        return args -> {
            if (adminRepository.count() == 0) {
                Admin admin = adminRepository.findAll().stream()
                        .findFirst()
                        .orElseGet(
                                () -> adminRepository.save(Admin.builder()
                                        .name("슈퍼관리자")
                                        .email("super@test.com")
                                        .password(passwordEncoder.encode("1q2w3e4r"))
                                        .phone("010-0000-0000")
                                        .role(AdminRole.SUPER_ADMIN)
                                        .build()
                        ));
                admin.approve();
                adminRepository.save(admin);
            }

            if (customerRepository.count() == 0) {
                Customer c1 = new Customer("김철수", "c1@test.com", "010-1111-1111");
                Customer c2 = new Customer("이영희", "c2@test.com", "010-2222-2222");
                c2.updateStatus(CustomerStatus.INACTIVE);
                Customer c3 = new Customer("박민수", "c3@test.com", "010-3333-3333");
                c3.updateStatus(CustomerStatus.SUSPENDED);
                customerRepository.saveAll(List.of(c1, c2, c3));
            }

            if (productRepository.count() == 0) {
                Admin admin = adminRepository.findAll().stream().findFirst().orElseThrow();
                
                Product p1 = new Product("기계식 키보드", ProductCategory.ELECTRONIC, 120000, 15, ProductStatus.ON_SALE, admin);
                Product p2 = new Product("후드 집업", ProductCategory.FASHION, 59000, 3, ProductStatus.ON_SALE, admin);
                Product p3 = new Product("유기농 그래놀라", ProductCategory.FOOD, 14000, 0, ProductStatus.SOLD_OUT, admin);
                productRepository.saveAll(List.of(p1, p2, p3));
            }

            if (orderRepository.count() == 0) {
                List<Customer> customers = customerRepository.findAll();
                List<Product> products = productRepository.findAll();
                Admin admin = adminRepository.findAll().stream().findFirst().orElseThrow();

                Customer c1 = customers.get(0);
                Customer c2 = customers.size() > 1 ? customers.get(1) : c1;

                Product p1 = products.stream()
                        .filter(p -> "기계식 키보드".equals(p.getName()))
                        .findFirst().orElse(products.get(0));

                Product p2 = products.stream()
                        .filter(p -> "후드 집업".equals(p.getName()))
                        .findFirst().orElse(products.size() > 1 ? products.get(1) : p1);

                Product p3 = products.stream()
                        .filter(p -> "유기농 그래놀라".equals(p.getName()))
                        .findFirst().orElse(products.size() > 2 ? products.get(2) : p1);

                Order o1 = Order.create(
                        "ORD-20261214-001", c1, admin, p1, 1, (long) p1.getPrice()
                );
                o1.updateStatus(OrderStatus.SHIPPING);

                Order o2 = Order.create(
                        "ORD-20261214-002", c1, null, p2, 2, (long) p2.getPrice()
                );
                o2.updateStatus(OrderStatus.SHIPPING);
                o2.updateStatus(OrderStatus.DELIVERED);

                Order o3 = Order.create(
                        "ORD-20261214-003", c2, null, p3, 1, (long) p3.getPrice()
                );
                o3.cancel("단순 변심");

                orderRepository.saveAll(List.of(o1, o2, o3));
            }

            if (reviewRepository.count() == 0) {
                List<Order> orders = orderRepository.findAll();
                List<Product> products = productRepository.findAll();

                if (!orders.isEmpty() && !products.isEmpty()) {
                    Order o1 = orders.get(0);
                    Order o2 = orders.size() > 1 ? orders.get(1) : o1;
                    Order o3 = orders.size() > 2 ? orders.get(2) : o1;

                    Product p1 = o1.getProduct();
                    Product p2 = o2.getProduct();
                    Product p3 = o3.getProduct();

                    Review r1 = new Review(o1, p1, 5, "키감이 아주 좋고 마감도 깔끔합니다.");
                    Review r2 = new Review(o2, p2, 4, "핏이 마음에 들어요. 배송도 빨랐습니다.");
                    Review r3 = new Review(o3, p3, 2, "기대했던 것보다 조금 아쉬워요.");

                    reviewRepository.saveAll(List.of(r1, r2, r3));
                }
            }
        };
    }
}
