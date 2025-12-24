package com.financial.service;

import com.financial.model.User;
import com.financial.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 用户服务接口
 * 定义用户相关的业务逻辑
 */
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    public Integer Signin(String username, String password) {//用户登录
        User user = userRepository.getByUsername(username);
        if (user == null) {
            return 0;
        }
        // 使用passwordEncoder验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            return -1;
        }
        return user.getId();
    }

    public String Signup(String username, String password, String realname, String phoneNumber, String job) {//用户注册
        // 检查用户名是否已存在
        User existingUser = userRepository.getByUsername(username);
        if (existingUser != null) {
            return "Username already exists";
        }
        
        User user = new User();
        user.setUsername(username);
        // 使用passwordEncoder加密密码
        user.setPassword(passwordEncoder.encode(password));
        user.setRealname(realname);
        user.setPhoneNumber(phoneNumber);
        user.setJob(job);
        userRepository.save(user);
        return "Signup successful";
    }
    
    public String updateUser(Integer id, String realname, String phoneNumber, String job) {//修改用户信息
        // 根据ID查询用户是否存在
        User user = userRepository.getById(id);
        if (user == null) {
            return "User not found";
        }
        
        // 更新用户信息
        user.setRealname(realname);
        user.setPhoneNumber(phoneNumber);
        user.setJob(job);
        
        // 执行更新操作
        int rowsAffected = userRepository.update(user);
        if (rowsAffected > 0) {
            return "User information updated successfully";
        } else {
            return "Failed to update user information";
        }
    }
    
    public String updatePassword(Integer id, String oldPassword, String newPassword) {//修改用户密码
        // 根据ID查询用户是否存在
        User user = userRepository.getById(id);
        if (user == null) {
            return "User not found";
        }
        
        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return "Incorrect old password";
        }
        
        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        
        // 执行更新操作
        int rowsAffected = userRepository.update(user);
        if (rowsAffected > 0) {
            return "Password updated successfully";
        } else {
            return "Failed to update password";
        }
    }
    
    public User findUserById(Integer id) {//查找用户
        return userRepository.getById(id);
    }
    
    public List<User> findAll() {//获取所有用户信息
        return userRepository.findAll();
    }
}