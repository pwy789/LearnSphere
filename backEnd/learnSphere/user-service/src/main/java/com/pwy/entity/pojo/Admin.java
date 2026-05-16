package com.pwy.entity.pojo;

import lombok.Data;

@Data
public class Admin {
    private Integer id;

    private String name;

    private String account;

    private String password;

    private String qqEmail;

    private String phone;
}
