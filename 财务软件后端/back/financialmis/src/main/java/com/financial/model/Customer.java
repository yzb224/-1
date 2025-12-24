package com.financial.model;

import java.math.BigDecimal;

/**
 * 客户模型类
 */
public class Customer {
    private Integer id;           // 客户id
    private String code;          // 客户代码
    private String company_name;  // 公司名称
    private String link_name;     // 联系人姓名
    private String link_phone;    // 联系人电话
    private String explanation;   // 备注
    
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
    
    public String getCompany_name() {
        return company_name;
    }
    
    public void setCompany_name(String company_name) {
        this.company_name = company_name;
    }
    
    public String getLink_name() {
        return link_name;
    }
    
    public void setLink_name(String link_name) {
        this.link_name = link_name;
    }
    
    public String getLink_phone() {
        return link_phone;
    }
    
    public void setLink_phone(String link_phone) {
        this.link_phone = link_phone;
    }
    
    public String getExplanation() {
        return explanation;
    }
    
    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
}