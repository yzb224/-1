package com.financial.service;

import com.financial.model.Supplier;
import com.financial.repository.SupplierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 供应商服务类
 * 实现供应商相关的业务逻辑
 */
@Service
public class SupplierService {

    @Autowired
    private SupplierRepository supplierRepository;

    /**
     * 查询所有供应商
     * @return 供应商列表
     */
    public List<Supplier> findAll() {
        return supplierRepository.findAll();
    }

    /**
     * 根据ID查询供应商
     * @param id 供应商ID
     * @return 供应商信息
     */
    public Supplier getById(Integer id) {
        return supplierRepository.getById(id);
    }

    /**
     * 创建供应商
     * @param supplier 供应商信息
     * @return 操作结果
     */
    @Transactional
    public String createSupplier(Supplier supplier) {
        try {
            // 保存供应商
            int rowsAffected = supplierRepository.save(supplier);
            if (rowsAffected > 0) {
                return "供应商创建成功";
            } else {
                return "供应商创建失败";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "供应商创建失败：" + e.getMessage();
        }
    }

    /**
     * 更新供应商信息
     * @param supplier 供应商信息
     * @return 操作结果
     */
    @Transactional
    public String updateSupplier(Supplier supplier) {
        try {
            // 检查供应商是否存在
            Supplier existingSupplier = supplierRepository.getById(supplier.getId());
            if (existingSupplier == null) {
                return "供应商不存在";
            }

            // 更新供应商
            int rowsAffected = supplierRepository.update(supplier);
            if (rowsAffected > 0) {
                return "供应商更新成功";
            } else {
                return "供应商更新失败";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "供应商更新失败：" + e.getMessage();
        }
    }

    /**
     * 删除供应商
     * @param id 供应商ID
     * @return 操作结果
     */
    @Transactional
    public String deleteSupplier(Integer id) {
        try {
            // 检查供应商是否存在
            Supplier supplier = supplierRepository.getById(id);
            if (supplier == null) {
                return "供应商不存在";
            }

            // 删除供应商
            int rowsAffected = supplierRepository.remove(id);
            if (rowsAffected > 0) {
                return "供应商删除成功";
            } else {
                return "供应商删除失败";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "供应商删除失败：" + e.getMessage();
        }
    }
}