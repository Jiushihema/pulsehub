package com.example.demo.config;

import net.bytebuddy.asm.Advice;
import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String NOTIFY_EXCHANGE ="pulsehub.notify.exchange";
    public static final String NOTIFY_QUEUE="pulsehub.notify.queue";
    //延迟队列
    public static final String DELAY_QUEUE="pulsehub.delay.5s.queue";
    public static final String DELAY_KEY="pulsehub.delay.5s";
    //死信队列
    public static final String DEAD_QUEUE="pulsehub.dead.queue";
    public static final String DEAD_KEY="pulsehub.dead";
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
    Binding notifyBinding(@Qualifier("notifyQueue") Queue notigyQueue, DirectExchange directExchange){
        return  BindingBuilder.bind(notigyQueue).to(directExchange).with(NOTIFY_ROUTING_KEY);
    }
    //延迟队列
    @Bean
    Queue delayQueue(){
        return QueueBuilder.durable(DELAY_QUEUE)
                .ttl(5000)
                .deadLetterExchange(NOTIFY_EXCHANGE)
                .deadLetterRoutingKey(DEAD_KEY)
                .build();
    }
    @Bean
    Binding delayBinding(@Qualifier("delayQueue") Queue delayqueue,DirectExchange directExchange){
        return BindingBuilder.bind(delayqueue).to(directExchange).with(DELAY_KEY);
    }
    //死信队列
    @Bean
    Queue dlxQueue(){return new Queue(DEAD_QUEUE,true);}
    @Bean
    Binding dlxBinding(@Qualifier("dlxQueue") Queue dlxqueue, DirectExchange directExchange){
        return BindingBuilder.bind(dlxqueue).to(directExchange).with(DEAD_KEY);
    }
}
