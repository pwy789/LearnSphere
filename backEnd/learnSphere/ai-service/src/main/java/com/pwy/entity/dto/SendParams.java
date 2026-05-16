package com.pwy.entity.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.deser.std.StringDeserializer;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

//接收用户的消息参数
@Data
public class SendParams {
    private String sessionId;

    private String prompt;

    private List<MultipartFile> files;
    @JsonDeserialize(
            using = StringDeserializer.class,  // 先将表单字段值转为 String（JSON 字符串）
            contentAs = FileParams.class       // 再将 JSON 字符串解析为 List<FileParams>
    )
    private List<String> fileUrls   ;  // 类型必须是 List，匹配前端的 JSON 数组

    private boolean deepThink;
    //图片比例
    private String imgRatio;
    //图片风格
    private String imgStyle;
    //图片生成数量
    private Integer imgCreateCount;
}
