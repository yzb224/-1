package com.financial.repository;

import com.financial.model.Account;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 科目Mapper接口
 * 用于定义科目相关的数据库操作
 */
@Mapper
public interface AccountRepository {
    
    /**
     * 查询所有科目
     * @return 科目列表
     */
    List<Account> findAll();
    
    /**
     * 根据ID查询科目
     * @param id 科目ID
     * @return 科目信息
     */
    Account getById(Integer id);
    
    /**
     * 根据科目代码查询科目
     * @param code 科目代码
     * @return 科目信息
     */
    Account getByCode(String code);
    
    /**
     * 添加科目
     * @param account 科目信息
     * @return 影响的行数
     */
    int save(Account account);
    
    /**
     * 更新科目信息
     * @param account 科目信息
     * @return 影响的行数
     */
    int update(Account account);
    
    /**
     * 删除科目
     * @param id 科目ID
     * @return 影响的行数
     */
    int remove(Integer id);
    
    /**
     * 查询子科目
     * @param parentId 父级科目ID
     * @return 子科目列表
     */
    List<Account> findByParentId(Integer parentId);
    
    /**
     * 查询明细科目
     * @param isDetail 是否为明细科目
     * @return 科目列表
     */
    List<Account> findByIsDetail(Boolean isDetail);
}