package com.example.orderservice.service;

import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.entity.Order;
import com.example.orderservice.mq.MQProducer;
import com.example.orderservice.repository.OrderRepository;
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
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private MQProducer mqProducer;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrder_shouldSaveOrderWithCreatedStatusAndPublishEvent() {
        OrderRequest request = OrderRequest.builder()
                .customerName("Alice")
                .product("Notebook")
                .amount(new BigDecimal("1500.00"))
                .build();

        Order savedOrder = Order.builder()
                .id(42L)
                .customerName("Alice")
                .product("Notebook")
                .amount(new BigDecimal("1500.00"))
                .status("CREATED")
                .createdAt(LocalDateTime.now())
                .build();

        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        Order result = orderService.createOrder(request);

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(orderCaptor.capture());

        Order captured = orderCaptor.getValue();
        assertThat(captured.getCustomerName()).isEqualTo("Alice");
        assertThat(captured.getProduct()).isEqualTo("Notebook");
        assertThat(captured.getAmount()).isEqualByComparingTo("1500.00");
        assertThat(captured.getStatus()).isEqualTo("CREATED");
        assertThat(captured.getCreatedAt()).isNotNull();

        assertThat(result).isEqualTo(savedOrder);
        verify(mqProducer).sendOrderCreatedEvent(savedOrder);
    }
}
