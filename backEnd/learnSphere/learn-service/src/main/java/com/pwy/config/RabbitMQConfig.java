package com.pwy.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.pwy.constants.RabbitMqConstant;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    //消息转换器
    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter(){
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    //自动批阅交换机
    @Bean
    public FanoutExchange autoReadOverExamFanout(){
        return new FanoutExchange(RabbitMqConstant.AUTO_READ_OVER_EXAM_EXCHANGE);
    }
    //自动批阅队列
    @Bean
    public Queue autoReadOverExamQueue(){
        return new Queue(RabbitMqConstant.AUTO_READ_OVER_EXAM_QUEUE);
    }
    //绑定自动批阅交换机和队列
    @Bean
    public Binding bindCourseToCache(FanoutExchange autoReadOverExamFanout, Queue autoReadOverExamQueue){
        return BindingBuilder.bind(autoReadOverExamQueue).to(autoReadOverExamFanout);
    }
}
