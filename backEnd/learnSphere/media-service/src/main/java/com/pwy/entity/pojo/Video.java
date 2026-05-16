package com.pwy.entity.pojo;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

@Data
public class Video {
    private String id;

    private String fileName;
    @TableField(value = "fileURL")
    private String fileURL;

}
