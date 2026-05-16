package com.pwy.entity.pojo;

import java.io.Serializable;
import lombok.Data;

/**
 * 系统管理员-额外角色表
 * @TableName sys_admin_role_atl
 */
@Data
public class SysUserPermissionAtl implements Serializable {
    /**
     * 主键id
     */
    private Integer id;

    /**
     * 管理员id
     */
    private String userId;

    /**
     * 角色id
     */
    private Integer roleId;
    /**
     * 权限id
     */
    private Integer permissionId;

    private static final long serialVersionUID = 1L;
}