package com.example.paymentservice.mq;

import com.example.paymentservice.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MQConsumerTest {

    @Mock
    private PaymentService paymentService;

    @InjectMocks
    private MQConsumer mqConsumer;

    private static final String VALID_MESSAGE =
            "{\"orderId\":5,\"customerName\":\"Eve\",\"product\":\"Headset\",\"amount\":75.00,\"status\":\"CREATED\"}";

    @Test
    void receiveOrderCreated_withValidMessage_shouldProcessPayment() {
        mqConsumer.receiveOrderCreated(VALID_MESSAGE);

        verify(paymentService).processOrderEvent(
                eq(5L), eq("Eve"), eq("Headset"), eq(new BigDecimal("75.00")));
    }

    @Test
    void receiveOrderCreated_withMissingOrderId_shouldNotProcess() {
        mqConsumer.receiveOrderCreated(
                "{\"customerName\":\"Eve\",\"product\":\"Headset\",\"amount\":75.00}");

        verify(paymentService, never()).processOrderEvent(any(), any(), any(), any());
    }

    @Test
    void receiveOrderCreated_withMissingCustomerName_shouldNotProcess() {
        mqConsumer.receiveOrderCreated(
                "{\"orderId\":5,\"product\":\"Headset\",\"amount\":75.00}");

        verify(paymentService, never()).processOrderEvent(any(), any(), any(), any());
    }

    @Test
    void receiveOrderCreated_withMissingProduct_shouldNotProcess() {
        mqConsumer.receiveOrderCreated(
                "{\"orderId\":5,\"customerName\":\"Eve\",\"amount\":75.00}");

        verify(paymentService, never()).processOrderEvent(any(), any(), any(), any());
    }

    @Test
    void receiveOrderCreated_withMissingAmount_shouldNotProcess() {
        mqConsumer.receiveOrderCreated(
                "{\"orderId\":5,\"customerName\":\"Eve\",\"product\":\"Headset\"}");

        verify(paymentService, never()).processOrderEvent(any(), any(), any(), any());
    }

    @Test
    void receiveOrderCreated_withInvalidOrderId_shouldNotProcess() {
        mqConsumer.receiveOrderCreated(
                "{\"orderId\":\"invalid\",\"customerName\":\"Eve\",\"product\":\"Headset\",\"amount\":75.00}");

        verify(paymentService, never()).processOrderEvent(any(), any(), any(), any());
    }

    @Test
    void receiveOrderCreated_withInvalidAmount_shouldNotProcess() {
        mqConsumer.receiveOrderCreated(
                "{\"orderId\":5,\"customerName\":\"Eve\",\"product\":\"Headset\",\"amount\":\"abc\"}");

        verify(paymentService, never()).processOrderEvent(any(), any(), any(), any());
    }

    @Test
    void receiveOrderCreated_whenPaymentServiceThrows_shouldHandleException() {
        doThrow(new RuntimeException("DB error"))
                .when(paymentService)
                .processOrderEvent(any(), any(), any(), any());

        assertThatCode(() -> mqConsumer.receiveOrderCreated(VALID_MESSAGE))
                .doesNotThrowAnyException();
    }

    @Test
    void receiveOrderCreated_withNumericFieldsWithoutQuotes_shouldProcess() {
        mqConsumer.receiveOrderCreated(
                "{\"orderId\":7,\"customerName\":\"Frank\",\"product\":\"Webcam\",\"amount\":200.00,\"status\":\"CREATED\"}");

        verify(paymentService).processOrderEvent(
                eq(7L), eq("Frank"), eq("Webcam"), eq(new BigDecimal("200.00")));
    }
}
