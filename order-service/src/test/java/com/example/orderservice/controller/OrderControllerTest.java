package com.example.orderservice.controller;

import com.example.orderservice.entity.Order;
import com.example.orderservice.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    private MockMvc mockMvc;

    @Mock
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new OrderController(orderService))
                .setValidator(validator)
                .build();
    }

    @Test
    void createOrder_withValidRequest_returns201() throws Exception {
        Order order = Order.builder()
                .id(1L)
                .customerName("Bob")
                .product("Mouse")
                .amount(new BigDecimal("49.90"))
                .status("CREATED")
                .createdAt(LocalDateTime.now())
                .build();

        when(orderService.createOrder(any())).thenReturn(order);

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName":"Bob","product":"Mouse","amount":49.90}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerName").value("Bob"))
                .andExpect(jsonPath("$.product").value("Mouse"))
                .andExpect(jsonPath("$.status").value("CREATED"));
    }

    @Test
    void createOrder_withBlankCustomerName_returns400() throws Exception {
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName":"","product":"Mouse","amount":49.90}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createOrder_withMissingProduct_returns400() throws Exception {
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName":"Bob","amount":49.90}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createOrder_withZeroAmount_returns400() throws Exception {
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName":"Bob","product":"Mouse","amount":0}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createOrder_withNullAmount_returns400() throws Exception {
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName":"Bob","product":"Mouse"}
                                """))
                .andExpect(status().isBadRequest());
    }
}
