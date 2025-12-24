package com.financial.model;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 凭证模型类
 */
public class Voucher {
    private Integer id;           // 凭证id
    private String number;        // 凭证号
    private Date voucherDate;     // 凭证日期
    private Integer preparerId;   // 制单人id
    private Integer reviewerId;   // 审核人id
    private BigDecimal totalDebit;    // 借方总额
    private BigDecimal totalCredit;   // 贷方总额
    private Integer status;       // 凭证状态
    private String description;   // 备注
    private Date createdAt;       // 制单时间
    
    // 关联的凭证分录列表
    private List<VoucherEntry> entries;
    
    // getter and setter
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public String getNumber() {
        return number;
    }
    
    public void setNumber(String number) {
        this.number = number;
    }
    
    public Date getVoucherDate() {
        return voucherDate;
    }
    
    public void setVoucherDate(Date voucherDate) {
        this.voucherDate = voucherDate;
    }
    
    public Integer getPreparerId() {
        return preparerId;
    }
    
    public void setPreparerId(Integer preparerId) {
        this.preparerId = preparerId;
    }
    
    public Integer getReviewerId() {
        return reviewerId;
    }
    
    public void setReviewerId(Integer reviewerId) {
        this.reviewerId = reviewerId;
    }
    
    public BigDecimal getTotalDebit() {
        return totalDebit;
    }
    
    public void setTotalDebit(BigDecimal totalDebit) {
        this.totalDebit = totalDebit;
    }
    
    public BigDecimal getTotalCredit() {
        return totalCredit;
    }
    
    public void setTotalCredit(BigDecimal totalCredit) {
        this.totalCredit = totalCredit;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Date getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    
    public List<VoucherEntry> getEntries() {
        return entries;
    }
    
    public void setEntries(List<VoucherEntry> entries) {
        this.entries = entries;
    }
}