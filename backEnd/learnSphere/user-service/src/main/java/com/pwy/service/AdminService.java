package com.pwy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.common.Result;
import com.pwy.entity.pojo.Admin;

public interface AdminService extends IService<Admin> {


    Result searchTeacherByName(String name);
}
