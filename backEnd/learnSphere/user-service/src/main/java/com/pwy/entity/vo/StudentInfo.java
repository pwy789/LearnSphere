package com.pwy.entity.vo;

import lombok.Data;
//学生的基本信息
@Data
public class StudentInfo {
    private String nickname;

    private String avatar;

    private String gender;

    private String phone;

    private String qqEmail;

    private String introduction;
    //是否绑定微信
    private boolean isBindWeChat;
}
