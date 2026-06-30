package com.ecommerce.service;

import com.ecommerce.dto.request.CheckoutRequest;
import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.*;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CartService cartService;
    private final PaymentService paymentService;

    @Transactional
    public ApiResponse.OrderResponse checkout(String email, CheckoutRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Cart cart = cartService.getCartByEmail(email);

        if (cart.getItems().isEmpty()) {
            throw new BusinessException("Your cart is empty");
        }

        List<OrderItem> orderItems = cart.getItems().stream().map(cartItem -> {
            Product product = cartItem.getProduct();
            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new BusinessException("Insufficient stock for product: " + product.getName());
            }
            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
            productRepository.save(product);

            return OrderItem.builder()
                    .product(product)
                    .quantity(cartItem.getQuantity())
                    .unitPrice(product.getPrice())
                    .build();
        }).toList();

        BigDecimal total = orderItems.stream()
                .map(i -> i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = Order.builder()
                .user(user)
                .totalAmount(total)
                .shippingAddress(request.getShippingAddress())
                .status(Order.OrderStatus.PENDING)
                .build();
        orderRepository.save(order);

        orderItems.forEach(item -> item.setOrder(order));
        order.setItems(orderItems);

        Payment payment = paymentService.processPayment(order, request.getPaymentMethod().toDomain(), total);

        if (payment.getStatus() == Payment.PaymentStatus.COMPLETED) {
            order.setStatus(Order.OrderStatus.CONFIRMED);
        }
        orderRepository.save(order);
        cartService.clearCart(cart);

        return buildOrderResponse(order, payment);
    }

    public ApiResponse.PageResponse<ApiResponse.OrderResponse> getUserOrders(String email, Pageable pageable) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Page<Order> page = orderRepository.findByUserId(user.getId(), pageable);

        List<ApiResponse.OrderResponse> content = page.getContent().stream()
                .map(o -> buildOrderResponse(o, o.getPayment()))
                .toList();

        return ApiResponse.PageResponse.<ApiResponse.OrderResponse>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    public ApiResponse.OrderResponse getOrderById(String email, Long orderId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        return buildOrderResponse(order, order.getPayment());
    }

    @Transactional
    public ApiResponse.OrderResponse cancelOrder(String email, Long orderId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));

        if (order.getStatus() != Order.OrderStatus.PENDING &&
                order.getStatus() != Order.OrderStatus.CONFIRMED) {
            throw new BusinessException("Order cannot be cancelled at this stage");
        }

        order.getItems().forEach(item -> {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            productRepository.save(product);
        });

        order.setStatus(Order.OrderStatus.CANCELLED);
        orderRepository.save(order);

        return buildOrderResponse(order, order.getPayment());
    }

    private ApiResponse.OrderResponse buildOrderResponse(Order order, Payment payment) {
        // FIX: consistent use of .toList()
        List<ApiResponse.OrderItemResponse> items = order.getItems().stream()
                .map(i -> ApiResponse.OrderItemResponse.builder()
                        .productId(i.getProduct().getId())
                        .productName(i.getProduct().getName())
                        .quantity(i.getQuantity())
                        .unitPrice(i.getUnitPrice())
                        .subtotal(i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                        .build())
                .toList();

        ApiResponse.PaymentResponse paymentResponse = null;
        if (payment != null) {
            paymentResponse = ApiResponse.PaymentResponse.builder()
                    .id(payment.getId())
                    .amount(payment.getAmount())
                    .method(payment.getMethod().name())
                    .status(payment.getStatus().name())
                    .transactionId(payment.getTransactionId())
                    .createdAt(payment.getCreatedAt())
                    .build();
        }

        return ApiResponse.OrderResponse.builder()
                .id(order.getId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .shippingAddress(order.getShippingAddress())
                .items(items)
                .payment(paymentResponse)
                .createdAt(order.getCreatedAt())
                .build();
    }
}