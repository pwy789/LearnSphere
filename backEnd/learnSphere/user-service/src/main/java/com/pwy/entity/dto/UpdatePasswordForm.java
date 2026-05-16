package com.pwy.entity.dto;

import lombok.Data;
//修改，密码form
@Data
public class UpdatePasswordForm {
    private String oldPassword;

    private String newPassword;
}
