package com.pwy.utils;

import com.pwy.entity.SystemRole;

public final class SecurityContext {

    private static final ThreadLocal<SystemRole> SysRoleThreadLocal = new ThreadLocal<>();

    public static void setUser(SystemRole sysRole){
        SysRoleThreadLocal.set(sysRole);
    }

    public static SystemRole getUser(){
        return SysRoleThreadLocal.get();
    }

    public static void clear(){
        SysRoleThreadLocal.remove();
    }

}
