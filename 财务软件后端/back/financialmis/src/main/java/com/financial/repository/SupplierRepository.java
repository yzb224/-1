package com.financial.repository;

import com.financial.model.Supplier;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 供应商Mapper接口
 * 用于定义供应商相关的数据库操作
 */
@Mapper
public interface SupplierRepository {
    
    /**
     * 查询所有供应商
     * @return 供应商列表
     */
    List<Supplier> findAll();
    
    /**
     * 根据ID查询供应商
     * @param id 供应商ID
     * @return 供应商信息
     */
    Supplier getById(Integer id);
    
    /**
     * 添加供应商
     * @param supplier 供应商信息
     * @return 影响的行数
     */
    int save(Supplier supplier);
    
    /**
     * 更新供应商信息
     * @param supplier 供应商信息
     * @return 影响的行数
     */
    int update(Supplier supplier);
    
    /**
     * 删除供应商
     * @param id 供应商ID
     * @return 影响的行数
     */
    int remove(Integer id);
}