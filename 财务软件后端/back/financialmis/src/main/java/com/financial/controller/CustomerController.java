package com.financial.controller;

import com.financial.model.Customer;
import com.financial.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客户控制器
 * 处理客户相关的HTTP请求
 */
@RestController
@RequestMapping("/customer")
public class CustomerController {
    
    @Autowired
    private CustomerService customerService;
    
    /**
     * 查询所有客户
     * @return 客户列表
     */
    @GetMapping("/list")
    public List<Customer> findAll() {
        return customerService.findAll();
    }
    
    /**
     * 根据ID查询客户详情
     * @param id 客户ID
     * @return 客户信息
     */
    @GetMapping("/detail")
    public Customer getById(@RequestParam("id") Integer id) {
        return customerService.getById(id);
    }
    
    /**
     * 创建客户
     * @param customer 客户信息
     * @return 操作结果
     */
    @PostMapping("/create")
    public String create(@RequestBody Customer customer) {
        return customerService.createCustomer(customer);
    }
    
    /**
     * 更新客户
     * @param customer 客户信息
     * @return 操作结果
     */
    @PostMapping("/update")
    public String update(@RequestBody Customer customer) {
        return customerService.updateCustomer(customer);
    }
    
    /**
     * 删除客户
     * @param id 客户ID
     * @return 操作结果
     */
    @PostMapping("/delete")
    public String delete(@RequestParam("id") Integer id) {
        return customerService.deleteCustomer(id);
    }
}