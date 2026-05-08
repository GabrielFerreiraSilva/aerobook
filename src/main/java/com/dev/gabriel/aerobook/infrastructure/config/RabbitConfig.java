package com.dev.gabriel.aerobook.infrastructure.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String EXCHANGE_NAME = "reservation.exchange";
    public static final String ROUTING_KEY = "reservation.routing.key";
    public static final String QUEUE_TICKET_ISSUER = "ticket.issuer.queue";

    @Bean
    public Queue ticketIssuerQueue() {
        return new Queue(QUEUE_TICKET_ISSUER, true);
    }

    @Bean
    public DirectExchange reservationExchange() {
        return new DirectExchange(EXCHANGE_NAME);
    }

    @Bean
    public Binding binding(Queue ticketIssuerQueue, DirectExchange reservationExchange) {
        return BindingBuilder.bind(ticketIssuerQueue).to(reservationExchange).with(ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}