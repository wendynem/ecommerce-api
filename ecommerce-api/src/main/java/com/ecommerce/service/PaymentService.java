package com.ecommerce.service;

import com.ecommerce.model.Order;
import com.ecommerce.model.Payment;
import com.ecommerce.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    public Payment processPayment(Order order, Payment.PaymentMethod method, BigDecimal amount) {
        log.info("Processing payment for order {} via {}", order.getId(), method);
        String transactionId = "TXN-" + UUID.randomUUID().toString().toUpperCase().replace("-", "").substring(0, 16);
        Payment.PaymentStatus status = Payment.PaymentStatus.COMPLETED;

        Payment payment = Payment.builder()
                .order(order)
                .amount(amount)
                .method(method)
                .status(status)
                .transactionId(transactionId)
                .build();

        Payment saved = paymentRepository.save(payment);
        log.info("Payment {} completed with transaction ID: {}", saved.getId(), transactionId);
        return saved;
    }
}
