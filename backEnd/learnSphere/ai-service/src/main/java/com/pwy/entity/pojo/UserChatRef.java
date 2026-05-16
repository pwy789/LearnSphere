package com.pwy.entity.pojo;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

//用户会话id对应表
@Data
@NoArgsConstructor
public class UserChatRef {
    @TableId(value = "session_id")
    private String sessionId; //会话id

    private String userId; //用户id

    private String title; //会话标题

    private LocalDateTime createTime; //会话创建时间

    public UserChatRef(String sessionId, String userId, LocalDateTime createTime) {
        this.sessionId = sessionId;
        this.userId = userId;
        this.createTime = createTime;
    }
}
