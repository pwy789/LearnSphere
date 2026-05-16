package com.pwy.entity.pojo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.pwy.config.RemarkFileListTypeHandler;
import com.pwy.entity.other.RemarkFile;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

//课程评论表
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "course_remark",autoResultMap = true)
public class CourseRemark {
    private String id; //评论id

    private String courseId; //评论课程id

    private String userId; //用户id

    private String rootCommentId; //根评论id,如果是一级评论的话，此值为0

    private String replyToCommentId; //被回复的评论id,如果是一级评论的话，此值为0

    private String replyToUserId; //被回复人id

    private String content; //评论的文本内容
    @TableField(value = "files",typeHandler = RemarkFileListTypeHandler.class) //JSON类型转换器
    private List<RemarkFile> files; //上传的文件对象

    private LocalDateTime commentTime; //评论时间

    private Integer count; //根评论的总二级回复数量

    private BigDecimal star; //评论星级
}
