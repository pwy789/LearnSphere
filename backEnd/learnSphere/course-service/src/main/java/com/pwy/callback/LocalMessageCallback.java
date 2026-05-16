package com.pwy.callback;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.entity.pojo.LocalMessage;
import com.pwy.enums.LocalMessageStatusEnum;
import com.pwy.repository.LocalMessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

//本地消息表消费完成回调
@RestController
@RequestMapping("/feign/localMessage/callback")
public class LocalMessageCallback {

    @Autowired
    private LocalMessageRepository localMessageRepository;

    @PostMapping("/coursePublish")
    public void coursePublishCallback(@RequestBody Map<String,Object> result){
        String code =(String) result.get("code");
        if(StringUtils.isNotBlank(code)&& code.equals("200")){

            String messageId=(String) result.get("messageId");
            LambdaUpdateWrapper<LocalMessage> luw=new LambdaUpdateWrapper<>();
            luw.eq(LocalMessage::getMessageId,messageId);
            luw.set(LocalMessage::getMessageStatus, LocalMessageStatusEnum.CONSUMED);
            localMessageRepository.update(luw);
        }

    }
}