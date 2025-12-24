package com.financial.repository;

import com.financial.model.InvoiceItem;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 发票行项目Mapper接口
 * 用于定义发票行项目相关的数据库操作
 */
@Mapper
public interface InvoiceItemRepository {
    
    /**
     * 根据发票ID查询所有行项目
     * @param invoiceId 发票ID
     * @return 发票行项目列表
     */
    List<InvoiceItem> findByInvoiceId(Integer invoiceId);
    
    /**
     * 添加发票行项目
     * @param item 发票行项目信息
     * @return 影响的行数
     */
    int save(InvoiceItem item);
    
    /**
     * 批量添加发票行项目
     * @param items 发票行项目列表
     * @return 影响的行数
     */
    int batchSave(List<InvoiceItem> items);
    
    /**
     * 更新发票行项目
     * @param item 发票行项目信息
     * @return 影响的行数
     */
    int update(InvoiceItem item);
    
    /**
     * 删除发票行项目
     * @param id 行项目ID
     * @return 影响的行数
     */
    int remove(Integer id);
    
    /**
     * 根据发票ID删除所有行项目
     * @param invoiceId 发票ID
     * @return 影响的行数
     */
    int removeByInvoiceId(Integer invoiceId);
}