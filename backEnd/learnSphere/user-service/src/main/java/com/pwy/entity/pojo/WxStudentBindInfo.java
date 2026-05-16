package com.pwy.entity.pojo;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

//微信用户与系统学生账户绑定实体类
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@TableName("wx_student_bindInfo")
public class WxStudentBindInfo {
    private String id;

    private String nickname;

    private Short gender;

    private String avatar;
}
