package com.financial.repository;

import com.financial.model.Customer;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 客户Mapper接口
 * 用于定义客户相关的数据库操作
 */
@Mapper
public interface CustomerRepository {
    
    /**
     * 查询所有客户
     * @return 客户列表
     */
    List<Customer> findAll();
    
    /**
     * 根据ID查询客户
     * @param id 客户ID
     * @return 客户信息
     */
    Customer getById(Integer id);
    
    /**
     * 添加客户
     * @param customer 客户信息
     * @return 影响的行数
     */
    int save(Customer customer);
    
    /**
     * 更新客户信息
     * @param customer 客户信息
     * @return 影响的行数
     */
    int update(Customer customer);
    
    /**
     * 删除客户
     * @param id 客户ID
     * @return 影响的行数
     */
    int remove(Integer id);
}