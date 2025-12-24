package com.financial.model;

/**
 * 权限实体类
 */
public class Permission {
    private Integer id;
    private String permission_name;
    
    // getter和setter方法
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public String getPermission_name() {
        return permission_name;
    }
    
    public void setPermission_name(String permission_name) {
        this.permission_name = permission_name;
    }
}