package com.financial.repository;

import com.financial.model.Invoice;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 发票Mapper接口
 * 用于定义发票相关的数据库操作
 */
@Mapper
public interface InvoiceRepository {
    
    /**
     * 查询所有发票
     * @return 发票列表
     */
    List<Invoice> findAll();
    
    /**
     * 根据ID查询发票详情（包含行项目信息）
     * @param id 发票ID
     * @return 发票信息
     */
    Invoice getById(Integer id);
    
    /**
     * 添加发票
     * @param invoice 发票信息
     * @return 影响的行数
     */
    int save(Invoice invoice);
    
    /**
     * 更新发票信息
     * @param invoice 发票信息
     * @return 影响的行数
     */
    int update(Invoice invoice);
    
    /**
     * 删除发票
     * @param id 发票ID
     * @return 影响的行数
     */
    int remove(Integer id);
}