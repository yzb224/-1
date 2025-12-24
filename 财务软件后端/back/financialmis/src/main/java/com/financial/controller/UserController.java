package com.financial.controller;

import com.financial.model.User;
import com.financial.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController{
    @Autowired
    private UserService userService;

    @GetMapping("/signin")//用户登录
    public Integer Signin(@RequestParam("username") String username, @RequestParam("password") String password) {

        return userService.Signin(username,password);
    }

    @PostMapping("/signup")//用户注册
    public String signup(@RequestBody User user) {
        return userService.Signup(user.getUsername(), user.getPassword(), user.getRealname(), 
                                user.getPhoneNumber(), user.getJob());
    }
    
    @PostMapping("/update")//修改用户信息
    public String updateUser(@RequestBody User user) {
        return userService.updateUser(user.getId(), user.getRealname(), user.getPhoneNumber(), 
                                    user.getJob());
    }
    
    @GetMapping("/updatePassword")//修改用户密码
    public String updatePassword(@RequestParam("id") Integer id, 
                               @RequestParam("oldPassword") String oldPassword, 
                               @RequestParam("newPassword") String newPassword) {
        return userService.updatePassword(id, oldPassword, newPassword);
    }

    @GetMapping("/findUserById")//查找用户
    public User findUserById(@RequestParam("id") Integer id) {
        return userService.findUserById(id);
    }
    
    @GetMapping("/list")//获取所有用户信息
    public List<User> list() {
        return userService.findAll();
    }

}