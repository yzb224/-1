package com.financial.repository;

import com.financial.model.Permission;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 权限Mapper接口
 * 用于定义权限相关的数据库操作
 */
@Mapper
public interface PermissionRepository {
    
    /**
     * 查询所有权限
     * @return 权限列表
     */
    List<Permission> findAll();
    
    /**
     * 根据ID查询权限
     * @param id 权限ID
     * @return 权限信息
     */
    Permission getById(Integer id);
    
    /**
     * 创建权限
     * @param permission 权限信息
     * @return 影响的行数
     */
    int save(Permission permission);
    
    /**
     * 更新权限信息
     * @param permission 权限信息
     * @return 影响的行数
     */
    int update(Permission permission);
    
    /**
     * 删除权限
     * @param id 权限ID
     * @return 影响的行数
     */
    int remove(Integer id);
}