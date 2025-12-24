package com.financial.controller;

import com.financial.model.Supplier;
import com.financial.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 供应商控制器
 * 处理供应商相关的HTTP请求
 */
@RestController
@RequestMapping("/supplier")
public class SupplierController {
    
    @Autowired
    private SupplierService supplierService;
    
    /**
     * 查询所有供应商
     * @return 供应商列表
     */
    @GetMapping("/list")
    public List<Supplier> findAll() {
        return supplierService.findAll();
    }
    
    /**
     * 根据ID查询供应商详情
     * @param id 供应商ID
     * @return 供应商信息
     */
    @GetMapping("/detail")
    public Supplier getById(@RequestParam("id") Integer id) {
        return supplierService.getById(id);
    }
    
    /**
     * 创建供应商
     * @param supplier 供应商信息
     * @return 操作结果
     */
    @PostMapping("/create")
    public String create(@RequestBody Supplier supplier) {
        return supplierService.createSupplier(supplier);
    }
    
    /**
     * 更新供应商
     * @param supplier 供应商信息
     * @return 操作结果
     */
    @PostMapping("/update")
    public String update(@RequestBody Supplier supplier) {
        return supplierService.updateSupplier(supplier);
    }
    
    /**
     * 删除供应商
     * @param id 供应商ID
     * @return 操作结果
     */
    @PostMapping("/delete")
    public String delete(@RequestParam("id") Integer id) {
        return supplierService.deleteSupplier(id);
    }
}