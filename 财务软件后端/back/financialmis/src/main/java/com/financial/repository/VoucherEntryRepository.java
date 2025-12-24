package com.financial.repository;

import com.financial.model.VoucherEntry;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 凭证分录Mapper接口
 * 用于定义凭证分录相关的数据库操作
 */
@Mapper
public interface VoucherEntryRepository {
    
    /**
     * 查询所有凭证分录
     * @return 凭证分录列表
     */
    List<VoucherEntry> findAll();
    
    /**
     * 根据ID查询凭证分录
     * @param id 分录ID
     * @return 凭证分录信息
     */
    VoucherEntry getById(Integer id);
    
    /**
     * 根据凭证ID查询所有分录
     * @param voucherId 凭证ID
     * @return 凭证分录列表
     */
    List<VoucherEntry> findByVoucherId(Integer voucherId);
    
    /**
     * 添加凭证分录
     * @param entry 凭证分录信息
     * @return 影响的行数
     */
    int save(VoucherEntry entry);
    
    /**
     * 批量添加凭证分录
     * @param entries 凭证分录列表
     * @return 影响的行数
     */
    int batchSave(List<VoucherEntry> entries);
    
    /**
     * 更新凭证分录
     * @param entry 凭证分录信息
     * @return 影响的行数
     */
    int update(VoucherEntry entry);
    
    /**
     * 删除凭证分录
     * @param id 分录ID
     * @return 影响的行数
     */
    int remove(Integer id);
    
    /**
     * 根据凭证ID删除所有分录
     * @param voucherId 凭证ID
     * @return 影响的行数
     */
    int removeByVoucherId(Integer voucherId);
}