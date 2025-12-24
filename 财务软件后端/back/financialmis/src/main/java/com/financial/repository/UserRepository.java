package com.financial.repository;

import com.financial.model.User;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 用户Mapper接口
 * 用于定义用户相关的数据库操作
 */
@Mapper
public interface UserRepository {
    
    /**
     * 查询所有用户
     * @return 用户列表
     */
    List<User> findAll();
    
    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户信息
     */
    User getById(Integer id);
    
    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户信息
     */
    User getByUsername(String username);
    
    /**
     * 添加用户
     * @param user 用户信息
     * @return 影响的行数
     */
    int save(User user);
    
    /**
     * 更新用户信息
     * @param user 用户信息
     * @return 影响的行数
     */
    int update(User user);
    
    /**
     * 删除用户
     * @param id 用户ID
     * @return 影响的行数
     */
    int remove(Integer id);
}