package com.pwy.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ChatHistoryDetailVo{
        private String sessionId;
        private String title;
        private LocalDateTime createTime;
        private String content;
}



