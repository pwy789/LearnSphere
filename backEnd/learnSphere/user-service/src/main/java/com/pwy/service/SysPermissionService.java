package com.pwy.service;

import com.pwy.entity.pojo.SysPermission;
import com.pwy.enums.SystemRoleEnum;

import java.util.List;

public interface SysPermissionService {

    List<SysPermission> getUserPermission(String userId, SystemRoleEnum roleEnum);
}
