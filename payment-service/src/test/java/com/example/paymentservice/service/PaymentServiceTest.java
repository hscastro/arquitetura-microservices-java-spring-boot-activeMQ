package com.example.paymentservice.service;

import com.example.paymentservice.entity.PaymentEvent;
import com.example.paymentservice.repository.PaymentEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentEventRepository repository;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void processOrderEvent_shouldSavePaymentEventWithPaidStatus() {
        PaymentEvent savedEvent = PaymentEvent.builder()
                .id(1L)
                .orderId(99L)
                .customerName("Dave")
                .product("Monitor")
                .amount(new BigDecimal("350.00"))
                .status("PAID")
                .processedAt(LocalDateTime.now())
                .build();

        when(repository.save(any(PaymentEvent.class))).thenReturn(savedEvent);

        PaymentEvent result = paymentService.processOrderEvent(
                99L, "Dave", "Monitor", new BigDecimal("350.00"));

        ArgumentCaptor<PaymentEvent> eventCaptor = ArgumentCaptor.forClass(PaymentEvent.class);
        verify(repository).save(eventCaptor.capture());

        PaymentEvent captured = eventCaptor.getValue();
        assertThat(captured.getOrderId()).isEqualTo(99L);
        assertThat(captured.getCustomerName()).isEqualTo("Dave");
        assertThat(captured.getProduct()).isEqualTo("Monitor");
        assertThat(captured.getAmount()).isEqualByComparingTo("350.00");
        assertThat(captured.getStatus()).isEqualTo("PAID");
        assertThat(captured.getProcessedAt()).isNotNull();

        assertThat(result).isEqualTo(savedEvent);
    }
}
