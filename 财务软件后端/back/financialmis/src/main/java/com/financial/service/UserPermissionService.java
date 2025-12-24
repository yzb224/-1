package com.financial.service;

import com.financial.model.UserPermission;
import com.financial.repository.UserPermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户权限关联服务类
 * 定义用户权限关联相关的业务逻辑
 */
@Service
public class UserPermissionService {

    @Autowired
    private UserPermissionRepository userPermissionRepository;

    /**
     * 查询所有用户权限关联
     * @return 用户权限关联列表
     */
    public List<UserPermission> findAllUserPermissions() {
        return userPermissionRepository.findAll();
    }

    /**
     * 根据ID查询用户权限关联详情
     * @param id 用户权限关联ID
     * @return 用户权限关联信息
     */
    public UserPermission findUserPermissionById(Integer id) {
        return userPermissionRepository.getById(id);
    }

    /**
     * 创建用户权限关联
     * @param userPermission 用户权限关联信息
     * @return 影响的行数
     */
    public int createUserPermission(UserPermission userPermission) {
        return userPermissionRepository.save(userPermission);
    }

    /**
     * 更新用户权限关联
     * @param userPermission 用户权限关联信息
     * @return 影响的行数
     */
    public int updateUserPermission(UserPermission userPermission) {
        return userPermissionRepository.update(userPermission);
    }

    /**
     * 删除用户权限关联
     * @param id 用户权限关联ID
     * @return 影响的行数
     */
    public int deleteUserPermission(Integer id) {
        return userPermissionRepository.remove(id);
    }
}