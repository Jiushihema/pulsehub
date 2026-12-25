package com.example.demo.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String NOTIFY_EXCHANGE ="pulsehub.notify.exchange";
    public static final String NOTIFY_QUEUE="pulsehub.notify.queue";


    public static final String NOTIFY_ROUTING_KEY="comment.notify";
    @Bean
    DirectExchange notifyExchange(){
        return new DirectExchange(NOTIFY_EXCHANGE,true,false);
    }
    @Bean
    Queue notifyQueue(){
        return new Queue(NOTIFY_QUEUE,true);
    }
    @Bean
    Binding notifyBinding(Queue notigyQueue,DirectExchange directExchange){
        return  BindingBuilder.bind(notigyQueue).to(directExchange).with(NOTIFY_ROUTING_KEY);
    }
}
