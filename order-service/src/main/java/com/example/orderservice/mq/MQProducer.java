package com.example.orderservice.mq;

import com.example.orderservice.entity.Order;
import jakarta.jms.TextMessage;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MQProducer {

    private static final Logger logger = LoggerFactory.getLogger(MQProducer.class);
    private final JmsTemplate jmsTemplate;

    public void sendOrderCreatedEvent(Order order) {
        String message = String.format(
                "{\"orderId\":%d,\"customerName\":\"%s\",\"product\":\"%s\",\"amount\":%s,\"status\":\"%s\"}",
                order.getId(),
                order.getCustomerName(),
                order.getProduct(),
                order.getAmount(),
                order.getStatus());
        
        jmsTemplate.convertAndSend("ORDER.CREATED", message, msg -> {
            msg.setStringProperty("eventType", "ORDER.CREATED");
            msg.setStringProperty("orderId", String.valueOf(order.getId()));
            return msg;
        });
        
        logger.info("Evento ORDER.CREATED enviado para a fila: {}", message);
    }
}
