package com.pwy;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class CourseServiceTest {
    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Test
    void  testConnectMQ(){
        System.out.println(rabbitTemplate);
    }
}
