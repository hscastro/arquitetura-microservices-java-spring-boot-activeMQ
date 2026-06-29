package com.example.paymentservice.mq;

import com.example.paymentservice.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class MQConsumer {

    private static final Logger logger = LoggerFactory.getLogger(MQConsumer.class);
    private final PaymentService paymentService;

    @JmsListener(destination = "ORDER.CREATED")
    public void receiveOrderCreated(String message) {
        try {
            logger.info("Evento ORDER.CREATED recebido: {}", message);

            // Parse JSON simples
            Long orderId = extractLongFromJson(message, "orderId");
            String customerName = extractStringFromJson(message, "customerName");
            String product = extractStringFromJson(message, "product");
            BigDecimal amount = extractBigDecimalFromJson(message, "amount");

            if (orderId != null && customerName != null && product != null && amount != null) {
                paymentService.processOrderEvent(orderId, customerName, product, amount);
                logger.info("Pagamento processado com sucesso para pedido {}", orderId);
            } else {
                logger.error("Dados incompletos no evento ORDER.CREATED: {}", message);
            }
        } catch (Exception e) {
            logger.error("Erro ao processar evento ORDER.CREATED", e);
        }
    }

    private Long extractLongFromJson(String json, String key) {
        String value = extractStringFromJson(json, key);
        try {
            return value != null ? Long.parseLong(value) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal extractBigDecimalFromJson(String json, String key) {
        String value = extractStringFromJson(json, key);
        try {
            return value != null ? new BigDecimal(value) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String extractStringFromJson(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\":\"?([^,}\"]+)\"?");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            String value = matcher.group(1);
            return value.replace("\"", "");
        }
        return null;
    }
}
