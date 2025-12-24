package com.financial.model;

import java.math.BigDecimal;

/**
 * 科目模型类
 */
public class Account {
    private Integer id;           // 科目id
    private String code;          // 科目代码
    private String name;          // 科目名称
    private String type;          // 科目类型
    private String description;   // 科目描述
    private BigDecimal total;     // 合计
    private Integer parentId;     // 父级科目id
    private Boolean isDetail;     // 是否为明细科目
    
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
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public BigDecimal getTotal() {
        return total;
    }
    
    public void setTotal(BigDecimal total) {
        this.total = total;
    }
    
    public Integer getParentId() {
        return parentId;
    }
    
    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }
    
    public Boolean getIsDetail() {
        return isDetail;
    }
    
    public void setIsDetail(Boolean isDetail) {
        this.isDetail = isDetail;
    }
}