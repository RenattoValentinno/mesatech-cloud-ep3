package com.mesatech.catalogo.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_CATALOGO = "mesatech.catalogo.exchange";
    public static final String QUEUE_CATEGORIAS = "mesatech.categorias.queue";
    public static final String ROUTING_KEY_CATEGORIA_CREADA = "categoria.creada";

    @Bean
    public TopicExchange catalogoExchange() {
        return new TopicExchange(EXCHANGE_CATALOGO, true, false);
    }

    @Bean
    public Queue categoriasQueue() {
        return QueueBuilder.durable(QUEUE_CATEGORIAS).build();
    }

    @Bean
    public Binding bindingCategorias(Queue categoriasQueue, TopicExchange catalogoExchange) {
        return BindingBuilder.bind(categoriasQueue)
                .to(catalogoExchange)
                .with(ROUTING_KEY_CATEGORIA_CREADA);
    }

    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         Jackson2JsonMessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }
}