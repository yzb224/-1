package com.financial.service;

import com.financial.model.Customer;
import com.financial.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 客户服务类
 * 实现客户相关的业务逻辑
 */
@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    /**
     * 查询所有客户
     * @return 客户列表
     */
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    /**
     * 根据ID查询客户
     * @param id 客户ID
     * @return 客户信息
     */
    public Customer getById(Integer id) {
        return customerRepository.getById(id);
    }

    /**
     * 创建客户
     * @param customer 客户信息
     * @return 操作结果
     */
    @Transactional
    public String createCustomer(Customer customer) {
        try {
            // 保存客户
            int rowsAffected = customerRepository.save(customer);
            if (rowsAffected > 0) {
                return "客户创建成功";
            } else {
                return "客户创建失败";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "客户创建失败：" + e.getMessage();
        }
    }

    /**
     * 更新客户信息
     * @param customer 客户信息
     * @return 操作结果
     */
    @Transactional
    public String updateCustomer(Customer customer) {
        try {
            // 检查客户是否存在
            Customer existingCustomer = customerRepository.getById(customer.getId());
            if (existingCustomer == null) {
                return "客户不存在";
            }

            // 更新客户
            int rowsAffected = customerRepository.update(customer);
            if (rowsAffected > 0) {
                return "客户更新成功";
            } else {
                return "客户更新失败";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "客户更新失败：" + e.getMessage();
        }
    }

    /**
     * 删除客户
     * @param id 客户ID
     * @return 操作结果
     */
    @Transactional
    public String deleteCustomer(Integer id) {
        try {
            // 检查客户是否存在
            Customer customer = customerRepository.getById(id);
            if (customer == null) {
                return "客户不存在";
            }

            // 删除客户
            int rowsAffected = customerRepository.remove(id);
            if (rowsAffected > 0) {
                return "客户删除成功";
            } else {
                return "客户删除失败";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "客户删除失败：" + e.getMessage();
        }
    }
}