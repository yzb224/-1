package com.financial.model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 项目模型类
 */
public class Project {
    private Integer id;           // 项目id
    private String code;          // 项目代码
    private String name;          // 项目名称
    private Integer customerId;   // 客户id
    private Date startDate;       // 开始日期
    private Date endDate;         // 结束日期
    private BigDecimal budget;    // 预算
    private BigDecimal actualCost;// 实际成本
    private String status;        // 状态
    
    // 支持下划线命名的字段，用于兼容Postman测试接口
    private Integer project_type;  // 项目类型
    private Integer supplier_id;   // 供应商id
    private Integer customer_id;   // 客户id
    
    // getter and setter
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public Integer getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }
    
    public Date getStartDate() {
        return startDate;
    }
    
    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }
    
    public Date getEndDate() {
        return endDate;
    }
    
    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }
    
    public BigDecimal getBudget() {
        return budget;
    }
    
    public void setBudget(BigDecimal budget) {
        this.budget = budget;
    }
    
    public BigDecimal getActualCost() {
        return actualCost;
    }
    
    public void setActualCost(BigDecimal actualCost) {
        this.actualCost = actualCost;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    // 支持下划线命名的字段，用于兼容Postman测试接口
    public Integer getProject_type() {
        return project_type;
    }
    
    public void setProject_type(Integer project_type) {
        this.project_type = project_type;
    }
    
    public Integer getSupplier_id() {
        return supplier_id;
    }
    
    public void setSupplier_id(Integer supplier_id) {
        this.supplier_id = supplier_id;
    }
    
    public Integer getCustomer_id() {
        return customer_id;
    }
    
    public void setCustomer_id(Integer customer_id) {
        this.customer_id = customer_id;
        // 同时设置驼峰命名的字段，用于数据库操作
        this.customerId = customer_id;
    }
}