package com.pwy.entity.pojo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.pwy.entity.dto.FileParams;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "ai_chat_memory",autoResultMap = true)
public class AIChatMemory {
    private String sessionId;

    private String type;

    private String messageId;

    private String thinkContent;

    private String content;

    private LocalDateTime timestamp;
    @TableField(value = "upload_files",typeHandler = JacksonTypeHandler.class) //JSON类型转换器
    private List<FileParams> uploadFiles;
}
