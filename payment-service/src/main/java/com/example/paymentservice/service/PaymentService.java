package com.example.paymentservice.service;

import com.example.paymentservice.entity.PaymentEvent;
import com.example.paymentservice.repository.PaymentEventRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);
    private final PaymentEventRepository repository;

    public PaymentEvent processOrderEvent(Long orderId, String customerName, String product, BigDecimal amount) {
        logger.info("Processando pagamento para pedido {}", orderId);
        PaymentEvent event = PaymentEvent.builder()
                .orderId(orderId)
                .customerName(customerName)
                .product(product)
                .amount(amount)
                .status("PAID")
                .processedAt(LocalDateTime.now())
                .build();

        return repository.save(event);
    }
}
