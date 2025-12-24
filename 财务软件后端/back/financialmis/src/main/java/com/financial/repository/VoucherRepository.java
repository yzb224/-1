package com.financial.repository;

import com.financial.model.Voucher;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 凭证Mapper接口
 * 用于定义凭证相关的数据库操作
 */
@Mapper
public interface VoucherRepository {
    
    /**
     * 查询所有凭证
     * @return 凭证列表
     */
    List<Voucher> findAll();
    
    /**
     * 根据ID查询凭证（包含分录信息）
     * @param id 凭证ID
     * @return 凭证信息
     */
    Voucher getById(Integer id);
    
    /**
     * 根据凭证号查询凭证
     * @param number 凭证号
     * @return 凭证信息
     */
    Voucher getByNumber(String number);
    
    /**
     * 添加凭证
     * @param voucher 凭证信息
     * @return 影响的行数
     */
    int save(Voucher voucher);
    
    /**
     * 更新凭证信息
     * @param voucher 凭证信息
     * @return 影响的行数
     */
    int update(Voucher voucher);
    
    /**
     * 删除凭证
     * @param id 凭证ID
     * @return 影响的行数
     */
    int remove(Integer id);
    
    /**
     * 查询凭证列表（支持分页和条件查询）
     * @param voucher 查询条件
     * @return 凭证列表
     */
    List<Voucher> findByCondition(Voucher voucher);
}