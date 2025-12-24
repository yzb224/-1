package com.financial.service;

import com.financial.model.Permission;
import com.financial.repository.PermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 权限服务类
 * 定义权限相关的业务逻辑
 */
@Service
public class PermissionService {

    @Autowired
    private PermissionRepository permissionRepository;

    /**
     * 查询所有权限
     * @return 权限列表
     */
    public List<Permission> findAllPermissions() {
        return permissionRepository.findAll();
    }

    /**
     * 根据ID查询权限详情
     * @param id 权限ID
     * @return 权限信息
     */
    public Permission findPermissionById(Integer id) {
        return permissionRepository.getById(id);
    }

    /**
     * 创建权限
     * @param permission 权限信息
     * @return 影响的行数
     */
    public int createPermission(Permission permission) {
        return permissionRepository.save(permission);
    }

    /**
     * 更新权限
     * @param permission 权限信息
     * @return 影响的行数
     */
    public int updatePermission(Permission permission) {
        return permissionRepository.update(permission);
    }

    /**
     * 删除权限
     * @param id 权限ID
     * @return 影响的行数
     */
    public int deletePermission(Integer id) {
        return permissionRepository.remove(id);
    }
}