package com.financial.model;

/**
 * 用户权限关联实体类
 */
public class UserPermission {
    private Integer id;
    private Integer user_id;
    private Integer permission_id;
    
    // getter和setter方法
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getUser_id() {
        return user_id;
    }
    
    public void setUser_id(Integer user_id) {
        this.user_id = user_id;
    }
    
    public Integer getPermission_id() {
        return permission_id;
    }
    
    public void setPermission_id(Integer permission_id) {
        this.permission_id = permission_id;
    }
}