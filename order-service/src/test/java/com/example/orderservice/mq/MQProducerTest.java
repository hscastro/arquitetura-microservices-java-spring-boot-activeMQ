package com.example.orderservice.mq;

import com.example.orderservice.entity.Order;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.core.MessagePostProcessor;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MQProducerTest {

    @Mock
    private JmsTemplate jmsTemplate;

    @InjectMocks
    private MQProducer mqProducer;

    @Test
    void sendOrderCreatedEvent_shouldSendMessageToQueueWithProperties() throws JMSException {
        Order order = Order.builder()
                .id(10L)
                .customerName("Carol")
                .product("Keyboard")
                .amount(new BigDecimal("120.50"))
                .status("CREATED")
                .build();

        mqProducer.sendOrderCreatedEvent(order);

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<MessagePostProcessor> processorCaptor = ArgumentCaptor.forClass(MessagePostProcessor.class);

        verify(jmsTemplate).convertAndSend(
                eq("ORDER.CREATED"),
                messageCaptor.capture(),
                processorCaptor.capture());

        String message = messageCaptor.getValue();
        assertThat(message).contains("\"orderId\":10");
        assertThat(message).contains("\"customerName\":\"Carol\"");
        assertThat(message).contains("\"product\":\"Keyboard\"");
        assertThat(message).contains("\"amount\":120.50");
        assertThat(message).contains("\"status\":\"CREATED\"");

        TextMessage textMessage = mock(TextMessage.class);
        Message result = processorCaptor.getValue().postProcessMessage(textMessage);

        verify(textMessage).setStringProperty("eventType", "ORDER.CREATED");
        verify(textMessage).setStringProperty("orderId", "10");
        assertThat(result).isEqualTo(textMessage);
    }
}
