package com.financial.controller;

import com.financial.model.Permission;
import com.financial.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/permission")
public class PermissionController {

    @Autowired
    private PermissionService permissionService;

    /**
     * 查询所有权限
     * @return 权限列表
     */
    @GetMapping("/list")
    public List<Permission> listPermissions() {
        return permissionService.findAllPermissions();
    }

    /**
     * 根据ID查询权限详情
     * @param id 权限ID
     * @return 权限信息
     */
    @GetMapping("/detail")
    public Permission getPermissionDetail(@RequestParam("id") Integer id) {
        return permissionService.findPermissionById(id);
    }

    /**
     * 创建权限
     * @param permission 权限信息
     * @return 影响的行数
     */
    @PostMapping("/create")
    public int createPermission(@RequestBody Permission permission) {
        return permissionService.createPermission(permission);
    }

    /**
     * 更新权限
     * @param permission 权限信息
     * @return 影响的行数
     */
    @PostMapping("/update")
    public int updatePermission(@RequestBody Permission permission) {
        return permissionService.updatePermission(permission);
    }

    /**
     * 删除权限
     * @param id 权限ID
     * @return 影响的行数
     */
    @PostMapping("/delete")
    public int deletePermission(@RequestParam("id") Integer id) {
        return permissionService.deletePermission(id);
    }
}