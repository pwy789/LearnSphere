package com.pwy.entity.pojo;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Course {
    private String id;

    private String name;

    private Integer subCategoryId;

    private String overview;

    private String preKnowledge;

    private String coverUrl;

    private String reason;

    private BigDecimal price;
    private LocalDateTime startTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    private Integer teacherId;
    private short status;

    private Integer joinNumber;

    private Integer remarkCount;
}
