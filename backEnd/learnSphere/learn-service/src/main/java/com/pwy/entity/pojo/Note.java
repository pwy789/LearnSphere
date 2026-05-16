package com.pwy.entity.pojo;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.pwy.enums.NoteFormatEnum;
import lombok.Data;

import java.time.LocalDateTime;

//笔记实体类
@Data
public class Note {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private NoteFormatEnum format;

    private String content;

    private String studentId;

    private Long folderId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
