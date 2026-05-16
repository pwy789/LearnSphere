package com.pwy.service.impl;

import com.pwy.entity.pojo.SysPermission;
import com.pwy.enums.SystemRoleEnum;
import com.pwy.repository.SysPermissionRepository;
import com.pwy.repository.SysUserPermissionAtlRepository;
import com.pwy.service.SysPermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SysPermissionServiceImpl implements SysPermissionService {

    @Autowired
    private SysUserPermissionAtlRepository sysUserPermissionAtlRepository;

    @Autowired
    private SysPermissionRepository sysPermissionRepository;
    @Override
    public List<SysPermission> getUserPermission(String userId, SystemRoleEnum roleEnum) {
        List<SysPermission> sysPermissions = sysPermissionRepository.getPermissionByRoleId(roleEnum.getValue());
        List<Integer> permissionIds = sysUserPermissionAtlRepository.getAdditionalPermission(userId, roleEnum.getValue());
        //查询出用户是否有额外权限
        if(permissionIds!=null&&!permissionIds.isEmpty()){
            List<SysPermission> permissionByIds = sysPermissionRepository.getPermissionByIds(permissionIds);
            sysPermissions.addAll(permissionByIds);
        }
        return sysPermissions;
    }
}
