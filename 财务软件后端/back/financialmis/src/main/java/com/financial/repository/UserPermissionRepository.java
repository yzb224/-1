package com.financial.repository;

import com.financial.model.UserPermission;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 用户权限关联Mapper接口
 * 用于定义用户权限关联相关的数据库操作
 */
@Mapper
public interface UserPermissionRepository {
    
    /**
     * 查询所有用户权限关联
     * @return 用户权限关联列表
     */
    List<UserPermission> findAll();
    
    /**
     * 根据ID查询用户权限关联
     * @param id 用户权限关联ID
     * @return 用户权限关联信息
     */
    UserPermission getById(Integer id);
    
    /**
     * 创建用户权限关联
     * @param userPermission 用户权限关联信息
     * @return 影响的行数
     */
    int save(UserPermission userPermission);
    
    /**
     * 更新用户权限关联信息
     * @param userPermission 用户权限关联信息
     * @return 影响的行数
     */
    int update(UserPermission userPermission);
    
    /**
     * 删除用户权限关联
     * @param id 用户权限关联ID
     * @return 影响的行数
     */
    int remove(Integer id);
}