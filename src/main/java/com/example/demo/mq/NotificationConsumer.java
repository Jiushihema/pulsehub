package com.example.demo.mq;

import com.example.demo.config.RabbitMqConfig;

import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.DateTimeLiteralExpression;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

import java.time.Duration;
import java.util.Map;

@Component
@Slf4j
public class NotificationConsumer {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private ObjectMapper objectMapper;

    @RabbitListener(queues = RabbitMqConfig.NOTIFY_QUEUE)
    public void handleNotify(String message, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) Long tag ) throws IOException {
        log.info("【MQ 消费线程 {}】收到评论通知: {}", Thread.currentThread().getName(), message);
        Map map = objectMapper.readValue(message, Map.class);
        Object messagedId = map.get("messageId");
        Object authorId = map.get("authorId");
        if(Boolean.FALSE.equals(stringRedisTemplate.opsForValue().setIfAbsent(
                "pulsehub:mq:consumed:"+messagedId,
                "1",
                Duration.ofSeconds(100))) ){
            log.info("重复消息");

        }else{
            stringRedisTemplate.opsForList().leftPush("pulsehub:notify:user:"+authorId,message);
            log.info("已写入站内信");

        }
        channel.basicAck(tag,false);
    }
    @RabbitListener(queues = RabbitMqConfig.DEAD_QUEUE)
    public void deadHandle(String msg,Channel channel,@Header(AmqpHeaders.DELIVERY_TAG) Long tag) throws IOException {
        log.info("死信队列收到消息："+ msg);
        channel.basicAck(tag, false);
    }
//    @RabbitListener(queues = RabbitMqConfig.DELAY_QUEUE)
//    public void delayHandle(String msg,Channel channel,@Header(AmqpHeaders.DELIVERY_TAG) Long tag){
//        log.info("延迟队列收到消息："+DateTimeLiteralExpression.DateTime.TIME+msg);
//    }



}
