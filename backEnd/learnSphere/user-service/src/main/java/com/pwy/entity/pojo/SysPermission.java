package com.pwy.entity.pojo;

import java.io.Serializable;
import lombok.Data;

/**
 * 系统权限表
 * @TableName sys_permission
 */
@Data
public class SysPermission implements Serializable {
    /**
     * 权限id
     */
    private Integer id;

    /**
     * 权限名称
     */
    private String name;

    /**
     * 权限code
     */
    private String code;

    private static final long serialVersionUID = 1L;
}