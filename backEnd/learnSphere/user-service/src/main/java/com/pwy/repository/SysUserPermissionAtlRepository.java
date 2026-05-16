package com.pwy.repository;


import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
* @author 彭文宇
* @description 针对表【sys_admin_role_atl(系统管理员-额外角色表)】的数据库操作Mapper
* @createDate 2025-09-15 19:25:28
* @Entity com.pwy.entity.pojo.SysAdminRoleAtl
*/
@Repository
public interface SysUserPermissionAtlRepository {


    List<Integer> getAdditionalPermission(@Param("userId") String userId, @Param("role") String role);
}
