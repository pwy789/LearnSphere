package com.pwy.repository;

import com.pwy.entity.pojo.SysPermission;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SysPermissionRepository {

    //根据用户的id查询其权限
    List<SysPermission> getPermissionByRoleId(String role);

    //根据权限id查询权限
    List<SysPermission> getPermissionByIds(List<Integer> permissionIds);
}
