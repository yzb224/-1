package com.financial.service;

import com.financial.model.Account;
import com.financial.model.VoucherEntry;
import com.financial.repository.VoucherEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 凭证分录服务类
 * 实现凭证分录相关的业务逻辑
 */
@Service
public class VoucherEntryService {

    @Autowired
    private VoucherEntryRepository voucherEntryRepository;
    
    @Autowired
    private AccountService accountService;

    /**
     * 查询所有凭证分录
     * @return 凭证分录列表
     */
    public List<VoucherEntry> findAll() {
        return voucherEntryRepository.findAll();
    }

    /**
     * 根据ID查询凭证分录
     * @param id 分录ID
     * @return 凭证分录信息
     */
    public VoucherEntry getById(Integer id) {
        return voucherEntryRepository.getById(id);
    }

    /**
     * 根据凭证ID查询分录列表
     * @param voucherId 凭证ID
     * @return 凭证分录列表
     */
    public List<VoucherEntry> findByVoucherId(Integer voucherId) {
        return voucherEntryRepository.findByVoucherId(voucherId);
    }
    
    /**
     * 创建凭证分录
     * @param entry 凭证分录信息
     * @return 操作结果
     */
    @Transactional
    public String createVoucherEntry(VoucherEntry entry) {
        try {
            // 如果提供了code，则通过code查询accountId
            if (entry.getCode() != null && !entry.getCode().trim().isEmpty()) {
                Account account = accountService.getByCode(entry.getCode());
                if (account == null) {
                    return "科目代码" + entry.getCode() + "不存在";
                }
                entry.setAccountId(account.getId());
            }
            
            int rowsAffected = voucherEntryRepository.save(entry);
            if (rowsAffected > 0) {
                return "凭证分录创建成功";
            } else {
                return "凭证分录创建失败";
            }
        } catch (Exception e) {
            e.printStackTrace();
            String errorMsg = e.getMessage();
            if (errorMsg.contains("foreign key constraint fails")) {
                return "凭证分录创建失败：相关数据不存在";
            } else {
                return "凭证分录创建失败：操作异常";
            }
        }
    }
    
    /**
     * 更新凭证分录
     * @param entry 凭证分录信息
     * @return 操作结果
     */
    @Transactional
    public String updateVoucherEntry(VoucherEntry entry) {
        try {
            // 检查分录是否存在
            VoucherEntry existingEntry = voucherEntryRepository.getById(entry.getId());
            if (existingEntry == null) {
                return "凭证分录不存在";
            }
            
            // 如果提供了code，则通过code查询accountId
            if (entry.getCode() != null && !entry.getCode().trim().isEmpty()) {
                Account account = accountService.getByCode(entry.getCode());
                if (account == null) {
                    return "科目代码" + entry.getCode() + "不存在";
                }
                entry.setAccountId(account.getId());
            }
            
            int rowsAffected = voucherEntryRepository.update(entry);
            if (rowsAffected > 0) {
                return "凭证分录更新成功";
            } else {
                return "凭证分录更新失败";
            }
        } catch (Exception e) {
            e.printStackTrace();
            String errorMsg = e.getMessage();
            if (errorMsg.contains("foreign key constraint fails")) {
                return "凭证分录更新失败：相关数据不存在";
            } else {
                return "凭证分录更新失败：操作异常";
            }
        }
    }
    
    /**
     * 删除凭证分录
     * @param id 分录ID
     * @return 操作结果
     */
    @Transactional
    public String deleteVoucherEntry(Integer id) {
        try {
            // 检查分录是否存在
            VoucherEntry existingEntry = voucherEntryRepository.getById(id);
            if (existingEntry == null) {
                return "凭证分录不存在";
            }
            
            int rowsAffected = voucherEntryRepository.remove(id);
            if (rowsAffected > 0) {
                return "凭证分录删除成功";
            } else {
                return "凭证分录删除失败";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "凭证分录删除失败：操作异常";
        }
    }
}
