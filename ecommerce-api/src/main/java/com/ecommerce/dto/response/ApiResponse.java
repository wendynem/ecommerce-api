package com.ecommerce.dto.response;

import com.ecommerce.model.*;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ApiResponse {

    @Data @Builder
    public static class AuthResponse {
        private String token;
        private String email;
        private String fullName;
        private String role;
    }

    @Data @Builder
    public static class ProductResponse {
        private Long id;
        private String name;
        private String description;
        private BigDecimal price;
        private Integer stockQuantity;
        private String imageUrl;
        private Boolean active;
        private String categoryName;
        private Long categoryId;
        private LocalDateTime createdAt;

        public static ProductResponse from(Product p) {
            return ProductResponse.builder()
                    .id(p.getId())
                    .name(p.getName())
                    .description(p.getDescription())
                    .price(p.getPrice())
                    .stockQuantity(p.getStockQuantity())
                    .imageUrl(p.getImageUrl())
                    .active(p.getActive())
                    .categoryName(p.getCategory() != null ? p.getCategory().getName() : null)
                    .categoryId(p.getCategory() != null ? p.getCategory().getId() : null)
                    .createdAt(p.getCreatedAt())
                    .build();
        }
    }

    @Data @Builder
    public static class CartResponse {
        private Long cartId;
        private List<CartItemResponse> items;
        private BigDecimal totalPrice;
    }

    @Data @Builder
    public static class CartItemResponse {
        private Long cartItemId;
        private Long productId;
        private String productName;
        private BigDecimal unitPrice;
        private Integer quantity;
        private BigDecimal subtotal;
    }

    @Data @Builder
    public static class OrderResponse {
        private Long id;
        private BigDecimal totalAmount;
        private String status;
        private String shippingAddress;
        private List<OrderItemResponse> items;
        private PaymentResponse payment;
        private LocalDateTime createdAt;
    }

    @Data @Builder
    public static class OrderItemResponse {
        private Long productId;
        private String productName;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal subtotal;
    }

    @Data @Builder
    public static class PaymentResponse {
        private Long id;
        private BigDecimal amount;
        private String method;
        private String status;
        private String transactionId;
        private LocalDateTime createdAt;
    }

    @Data @Builder
    public static class PageResponse<T> {
        private List<T> content;
        private int page;
        private int size;
        private long totalElements;
        private int totalPages;
        private boolean last;
    }
}
