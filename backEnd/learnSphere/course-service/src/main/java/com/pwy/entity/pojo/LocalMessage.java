package com.pwy.entity.pojo;

import com.pwy.enums.LocalMessageStatusEnum;
import lombok.Data;

import java.time.LocalDateTime;

//本地消息表实体
@Data
public class LocalMessage {
    private Long id;
    //消息唯一ID
    private String messageId;
    //业务参数唯一标识
    private String businessId;
    //业务类型
    private String businessType;
    //消息内容（Json格式）
    private String messageContent;
    //消息状态 0-待消费 1-已消费 2-执行失败
    private LocalMessageStatusEnum messageStatus;
    //重试次数
    private Integer retryCount;
    //下次重试时间
    private LocalDateTime nextRetryTime;
    //目标交换机
    private String exchange;
    //消息路由key
    private String messageKey;
    //创建时间
    private LocalDateTime createTime;
    //更新时间
    private LocalDateTime updateTime;
    //最后发送时间
    private LocalDateTime lastSendTime;
    //错误信息
    private String errorMessage;
}
