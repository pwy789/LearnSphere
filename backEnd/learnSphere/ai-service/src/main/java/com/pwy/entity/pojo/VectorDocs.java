package com.pwy.entity.pojo;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VectorDocs {
    @TableId(value = "doc_id")
    private String docId;

    private String name; //文档名

    private Long size; //文档大小

    private LocalDateTime uploadTime; //上传时间

    private String url; //文档资源路径

    private String type; //文档类型
}
