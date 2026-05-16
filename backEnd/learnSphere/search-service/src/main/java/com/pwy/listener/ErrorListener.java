package com.pwy.listener;

import com.pwy.constants.RabbitMqConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
//接收重试次数耗尽后的消息,这边记录日志,人工处理
@Component
@Slf4j
public class ErrorListener {
    @RabbitListener(queues = RabbitMqConstant.PUBLISH_RETRY_EXHAUST_QUEUE)
    public void receivePublishError(String message){
       log.info("接收到消息: {}",message);
    }

}
