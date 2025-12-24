package com.financial.controller;

import com.financial.model.UserPermission;
import com.financial.service.UserPermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user_permission")
public class UserPermissionController {

    @Autowired
    private UserPermissionService userPermissionService;

    /**
     * 查询所有用户权限关联
     * @return 用户权限关联列表
     */
    @GetMapping("/list")
    public List<UserPermission> listUserPermissions() {
        return userPermissionService.findAllUserPermissions();
    }

    /**
     * 根据ID查询用户权限关联详情
     * @param id 用户权限关联ID
     * @return 用户权限关联信息
     */
    @GetMapping("/detail")
    public UserPermission getUserPermissionDetail(@RequestParam("id") Integer id) {
        return userPermissionService.findUserPermissionById(id);
    }

    /**
     * 创建用户权限关联
     * @param userPermission 用户权限关联信息
     * @return 影响的行数
     */
    @PostMapping("/create")
    public int createUserPermission(@RequestBody UserPermission userPermission) {
        return userPermissionService.createUserPermission(userPermission);
    }

    /**
     * 更新用户权限关联
     * @param userPermission 用户权限关联信息
     * @return 影响的行数
     */
    @PostMapping("/update")
    public int updateUserPermission(@RequestBody UserPermission userPermission) {
        return userPermissionService.updateUserPermission(userPermission);
    }

    /**
     * 删除用户权限关联
     * @param id 用户权限关联ID
     * @return 影响的行数
     */
    @PostMapping("/delete")
    public int deleteUserPermission(@RequestParam("id") Integer id) {
        return userPermissionService.deleteUserPermission(id);
    }
}