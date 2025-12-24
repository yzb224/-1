package com.financial.service;

import com.financial.model.Account;
import com.financial.model.Voucher;
import com.financial.model.VoucherEntry;
import com.financial.repository.VoucherRepository;
import com.financial.repository.VoucherEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 凭证服务类
 * 实现凭证相关的业务逻辑
 */
@Service
public class VoucherService {

    @Autowired
    private VoucherRepository voucherRepository;
    
    @Autowired
    private VoucherEntryRepository voucherEntryRepository;
    
    @Autowired
    private AccountService accountService;

    /**
     * 查询所有凭证
     * @return 凭证列表
     */
    public List<Voucher> findAll() {
        return voucherRepository.findAll();
    }

    /**
     * 根据ID查询凭证
     * @param id 凭证ID
     * @return 凭证信息
     */
    public Voucher getById(Integer id) {
        return voucherRepository.getById(id);
    }

    /**
     * 根据条件查询凭证
     * @param voucher 查询条件
     * @return 凭证列表
     */
    public List<Voucher> findByCondition(Voucher voucher) {
        return voucherRepository.findByCondition(voucher);
    }

    /**
     * 创建凭证（包含凭证分录）
     * @param voucher 凭证信息
     * @return 操作结果
     */
    @Transactional
    public String createVoucher(Voucher voucher) {
        try {
            // 计算借贷总额
            calculateTotalAmount(voucher);
            
            // 验证借贷平衡
            if (!isDebitCreditBalanced(voucher)) {
                return "借贷不平衡，无法创建凭证";
            }
            
            // 设置创建时间
            voucher.setCreatedAt(new Date());
            
            // 保存凭证
            int rowsAffected = voucherRepository.save(voucher);
            if (rowsAffected <= 0) {
                return "凭证创建失败";
            }
            
            // 保存凭证分录
            if (voucher.getEntries() != null && !voucher.getEntries().isEmpty()) {
                for (VoucherEntry entry : voucher.getEntries()) {
                    // 如果提供了code，则通过code查询accountId
                    if (entry.getCode() != null && !entry.getCode().trim().isEmpty()) {
                        Account account = accountService.getByCode(entry.getCode());
                        if (account == null) {
                            throw new RuntimeException("科目代码" + entry.getCode() + "不存在");
                        }
                        entry.setAccountId(account.getId());
                    }
                    
                    entry.setVoucherId(voucher.getId());

                }
                voucherEntryRepository.batchSave(voucher.getEntries());
            }
            
            return "凭证创建成功";
        } catch (Exception e) {
            e.printStackTrace();
            String errorMsg = e.getMessage();
            if (errorMsg.contains("Duplicate entry") && errorMsg.contains("for key 'code'")) {
                return "凭证创建失败：凭证号重复";
            } else if (errorMsg.contains("foreign key constraint fails")) {
                return "凭证创建失败：相关数据不存在";
            } else if (errorMsg.contains("Column 'code' cannot be null")) {
                return "凭证创建失败：凭证号不能为空";
            } else {
                return "凭证创建失败：操作异常";
            }
        }
    }

    /**
     * 更新凭证
     * @param voucher 凭证信息
     * @return 操作结果
     */
    @Transactional
    public String updateVoucher(Voucher voucher) {
        try {
            // 检查凭证是否存在
            Voucher existingVoucher = voucherRepository.getById(voucher.getId());
            if (existingVoucher == null) {
                return "凭证不存在";
            }
            
            // 只有当提供了新的凭证分录列表时，才更新分录
            // 如果没有提供分录或提供的是空列表，保留原有分录
            if (voucher.getEntries() != null && !voucher.getEntries().isEmpty()) {
                // 1. 计算借贷总额
                calculateTotalAmount(voucher);
                
                // 2. 验证借贷平衡
                if (!isDebitCreditBalanced(voucher)) {
                    return "借贷不平衡，无法更新凭证";
                }
                
                // 3. 删除旧的凭证分录
                voucherEntryRepository.removeByVoucherId(voucher.getId());
                
                // 4. 保存新的凭证分录
                for (VoucherEntry entry : voucher.getEntries()) {
                    // 如果提供了code，则通过code查询accountId
                    if (entry.getCode() != null && !entry.getCode().trim().isEmpty()) {
                        Account account = accountService.getByCode(entry.getCode());
                        if (account == null) {
                            throw new RuntimeException("科目代码" + entry.getCode() + "不存在");
                        }
                        entry.setAccountId(account.getId());
                    }
                    
                    entry.setVoucherId(voucher.getId());
                }
                voucherEntryRepository.batchSave(voucher.getEntries());
            } else {
                // 如果没有提供分录或提供的是空列表，使用原有凭证的借贷总额
                // 不删除或修改现有分录
                voucher.setTotalDebit(existingVoucher.getTotalDebit());
                voucher.setTotalCredit(existingVoucher.getTotalCredit());
            }
            
            // 更新凭证基本信息
            int rowsAffected = voucherRepository.update(voucher);
            if (rowsAffected <= 0) {
                return "凭证更新失败";
            }
            
            return "凭证更新成功";
        } catch (Exception e) {
            e.printStackTrace();
            String errorMsg = e.getMessage();
            if (errorMsg.contains("Duplicate entry") && errorMsg.contains("for key 'code'")) {
                return "凭证更新失败：凭证号重复";
            } else if (errorMsg.contains("foreign key constraint fails")) {
                return "凭证更新失败：相关数据不存在";
            } else if (errorMsg.contains("Column 'code' cannot be null")) {
                return "凭证更新失败：凭证号不能为空";
            } else {
                return "凭证更新失败：操作异常";
            }
        }
    }

    /**
     * 删除凭证
     * @param id 凭证ID
     * @return 操作结果
     */
    @Transactional
    public String deleteVoucher(Integer id) {
        try {
            // 检查凭证是否存在
            Voucher voucher = voucherRepository.getById(id);
            if (voucher == null) {
                return "凭证不存在";
            }
            
            // 删除凭证分录
            voucherEntryRepository.removeByVoucherId(id);
            
            // 删除凭证
            int rowsAffected = voucherRepository.remove(id);
            if (rowsAffected > 0) {
                return "凭证删除成功";
            } else {
                return "凭证删除失败";
            }
        } catch (Exception e) {
            e.printStackTrace();
            String errorMsg = e.getMessage();
            if (errorMsg.contains("foreign key constraint fails")) {
                return "凭证删除失败：无法删除，该凭证已被关联使用";
            } else {
                return "凭证删除失败：操作异常";
            }
        }
    }

    /**
     * 计算凭证的借贷总额
     */
    private void calculateTotalAmount(Voucher voucher) {
        if (voucher.getEntries() == null || voucher.getEntries().isEmpty()) {
            voucher.setTotalDebit(BigDecimal.ZERO);
            voucher.setTotalCredit(BigDecimal.ZERO);
            return;
        }
        
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        
        for (VoucherEntry entry : voucher.getEntries()) {
            if (entry.getDebit() != null) {
                totalDebit = totalDebit.add(entry.getDebit());
            }
            if (entry.getCredit() != null) {
                totalCredit = totalCredit.add(entry.getCredit());
            }
        }
        
        voucher.setTotalDebit(totalDebit);
        voucher.setTotalCredit(totalCredit);
    }

    /**
     * 验证借贷是否平衡
     */
    private boolean isDebitCreditBalanced(Voucher voucher) {
        BigDecimal totalDebit = voucher.getTotalDebit() != null ? voucher.getTotalDebit() : BigDecimal.ZERO;
        BigDecimal totalCredit = voucher.getTotalCredit() != null ? voucher.getTotalCredit() : BigDecimal.ZERO;
        return totalDebit.compareTo(totalCredit) == 0;
    }
}