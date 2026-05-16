package com.pwy.jobs;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pwy.constants.XxlJobConstant;
import com.pwy.entity.pojo.LocalMessage;
import com.pwy.enums.LocalMessageStatusEnum;
import com.pwy.repository.LocalMessageRepository;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePropertiesBuilder;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class LocalMessageQueryJob {
    @Autowired
    private LocalMessageRepository localMessageRepository;
    @Autowired
    private RabbitTemplate rabbitTemplate;

    @XxlJob(value = XxlJobConstant.LocalMessageQueryHandler)
    public void queryLocalMessage() {
        LambdaQueryWrapper<LocalMessage> lqw = new LambdaQueryWrapper<>();
        lqw.eq(LocalMessage::getMessageStatus, LocalMessageStatusEnum.TO_BE_CONSUMED); //状态为待消费的消息
        List<LocalMessage> consumeMessage = localMessageRepository.selectList(lqw);
        //封装成Message类
        for (LocalMessage localMessage : consumeMessage) {
            String messageId = localMessage.getMessageId();
            String content = localMessage.getMessageContent();
            String exchange = localMessage.getExchange();
            Message message=new Message(content.getBytes(), MessagePropertiesBuilder.newInstance().setMessageId(messageId).build());
            rabbitTemplate.convertAndSend(exchange,"",message);
        }
    }
}
