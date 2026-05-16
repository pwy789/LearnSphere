package com.pwy.config;

import com.pwy.constants.RabbitMqConstant;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MqConfig {
    //消息转换器
    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter(){
        return new Jackson2JsonMessageConverter();
    }
    //待支付订单队列
    @Bean
    public Queue pendingPaymentQueue(){
        return QueueBuilder.durable(RabbitMqConstant.PENDING_PAYMENT_QUEUE)
                .deadLetterExchange(RabbitMqConstant.PAYMENT_TIMEOUT_EXCHANGE)
                .deadLetterRoutingKey(RabbitMqConstant.PENDING_PAYMENT_ROUTING_KEY)
                .build();
    }
    //待支付订单交换机
    @Bean
    public DirectExchange pendingPaymentExchange(){return new DirectExchange(RabbitMqConstant.PENDING_PAYMENT_EXCHANGE);}

    //绑定待支付订单队列和交换机
    @Bean
    public Binding bindingPendingPayment(Queue pendingPaymentQueue,DirectExchange pendingPaymentExchange){
        return BindingBuilder.bind(pendingPaymentQueue).to(pendingPaymentExchange).with(RabbitMqConstant.PENDING_PAYMENT_ROUTING_KEY);
    }
    //待支付订单死信队列
    @Bean
    public Queue paymentTimeoutQueue(){return new Queue(RabbitMqConstant.PAYMENT_TIMEOUT_QUEUE);}
    //待支付订单死信交换机
    @Bean
    public DirectExchange paymentTimeoutDlx(){return new DirectExchange(RabbitMqConstant.PAYMENT_TIMEOUT_EXCHANGE);}
    //绑定待支付订单死信交换机和队列
    @Bean
    public Binding bindingPendingPaymentDlx(Queue paymentTimeoutQueue,DirectExchange paymentTimeoutDlx){
        return BindingBuilder.bind(paymentTimeoutQueue).to(paymentTimeoutDlx).with(RabbitMqConstant.PENDING_PAYMENT_ROUTING_KEY);
    }

    //实时订单交换机
    @Bean
    public FanoutExchange realTimeOrdersExchange(){
        return new FanoutExchange(RabbitMqConstant.REAL_TIME_ORDERS_EXCHANGE);
    }
    //实时订单队列
    @Bean
    public Queue realTimeOrdersQueue(){
        return new Queue(RabbitMqConstant.REAL_TIME_ORDERS_QUEUE);
    }
    //绑定实时订单交换机和队列
    @Bean
    public Binding bindingRealTimeOrders(Queue realTimeOrdersQueue,FanoutExchange realTimeOrdersExchange){
        return BindingBuilder.bind(realTimeOrdersQueue).to(realTimeOrdersExchange);
    }

}
