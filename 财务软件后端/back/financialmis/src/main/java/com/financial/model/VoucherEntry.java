package com.financial.model;

import java.math.BigDecimal;


/**
 * 凭证分录模型类
 */
public class VoucherEntry {
    private Integer id;           // 分录id
    private Integer voucherId;    // 凭证id
    private Integer accountId;    // 科目id
    private String code;          // 科目代码（用于前端传入）
    private BigDecimal debit;     // 借方金额
    private BigDecimal credit;    // 贷方金额
    private String abstractInfo;  // 摘要

    
    // getter and setter
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getVoucherId() {
        return voucherId;
    }
    
    public void setVoucherId(Integer voucherId) {
        this.voucherId = voucherId;
    }
    
    public Integer getAccountId() {
        return accountId;
    }
    
    public void setAccountId(Integer accountId) {
        this.accountId = accountId;
    }
    
    public BigDecimal getDebit() {
        return debit;
    }
    
    public void setDebit(BigDecimal debit) {
        this.debit = debit;
    }
    
    public BigDecimal getCredit() {
        return credit;
    }
    
    public void setCredit(BigDecimal credit) {
        this.credit = credit;
    }
    
    public String getAbstractInfo() {
        return abstractInfo;
    }
    
    public void setAbstractInfo(String abstractInfo) {
        this.abstractInfo = abstractInfo;
    }
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
}