package com.pwy.config;

import com.pwy.constants.RabbitMqConstant;
import org.springframework.amqp.core.*;

import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQConfig {
    //消息转换器
    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter(){
        return new Jackson2JsonMessageConverter();
    }

    //发布课程交换机
    @Bean
    public FanoutExchange publishFanout(){
        return new FanoutExchange(RabbitMqConstant.PUBLISH_COURSE_EXCHANGE);
    }
    //发布课程队列
    @Bean
    public Queue publishQueue(){
        return QueueBuilder.durable(RabbitMqConstant.PUBLISH_COURSE_QUEUE)
                .deadLetterExchange(RabbitMqConstant.PUBLISH_RETRY_EXHAUST_EXCHANGE).deadLetterRoutingKey(RabbitMqConstant.PUBLISH_RETRY_EXHAUST_KEY).build();
    }
    //绑定发布课程交换机和队列
    @Bean
    public Binding bindingPublish(FanoutExchange publishFanout,Queue publishQueue){
        return BindingBuilder.bind(publishQueue).to(publishFanout);
    }
    //发布课程业务消费者重试次数耗尽后接收这条消息的死信交换机
    @Bean
    public DirectExchange publishErrorDlx(){
        return new DirectExchange(RabbitMqConstant.PUBLISH_RETRY_EXHAUST_EXCHANGE);
    }
    //发布课程业务消费者重试次数耗尽后绑定的交换机下的队列
    @Bean
    public Queue publishErrorQueue(){
        return new Queue(RabbitMqConstant.PUBLISH_RETRY_EXHAUST_QUEUE);
    }
    //绑定发布课程业务消费者重试机制拒绝策略的交换机和队列
    @Bean
    public Binding bingingPublishErr(DirectExchange publishErrorDlx,Queue publishErrorQueue){
        return BindingBuilder.bind(publishErrorQueue).to(publishErrorDlx).with(RabbitMqConstant.PUBLISH_RETRY_EXHAUST_KEY);
    }

    //将课程加入缓存交换机
    @Bean
    public FanoutExchange courseToCacheFanout(){return new FanoutExchange(RabbitMqConstant.COURSE_TO_CACHE_EXCHANGE);}
    //将课程加入缓存队列
    @Bean
    public Queue courseToCacheQueue(){return new Queue(RabbitMqConstant.COURSE_TO_CACHE_QUEUE);}
    //绑定将课程加入缓存交换机和队列
    @Bean
    public Binding bindCourseToCache(FanoutExchange courseToCacheFanout,Queue courseToCacheQueue){
        return BindingBuilder.bind(courseToCacheQueue).to(courseToCacheFanout);
    }


}
