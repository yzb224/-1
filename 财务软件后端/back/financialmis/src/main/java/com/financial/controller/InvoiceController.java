package com.financial.controller;

import com.financial.model.Invoice;
import com.financial.service.InvoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 发票控制器
 * 处理发票相关的HTTP请求
 */
@RestController
@RequestMapping("/invoice")
public class InvoiceController {
    
    @Autowired
    private InvoiceService invoiceService;
    
    /**
     * 查询所有发票
     * @return 发票列表
     */
    @GetMapping("/list")
    public List<Invoice> findAll() {
        return invoiceService.findAll();
    }
    
    /**
     * 根据ID查询发票详情
     * @param id 发票ID
     * @return 发票信息
     */
    @GetMapping("/detail")
    public Invoice getById(@RequestParam("id") Integer id) {
        return invoiceService.getById(id);
    }
    
    /**
     * 创建发票
     * @param invoice 发票信息
     * @return 操作结果
     */
    @PostMapping("/create")
    public String create(@RequestBody Invoice invoice) {
        return invoiceService.createInvoice(invoice);
    }
    
    /**
     * 更新发票
     * @param invoice 发票信息
     * @return 操作结果
     */
    @PostMapping("/update")
    public String update(@RequestBody Invoice invoice) {
        return invoiceService.updateInvoice(invoice);
    }
    
    /**
     * 删除发票
     * @param id 发票ID
     * @return 操作结果
     */
    @PostMapping("/delete")
    public String delete(@RequestParam("id") Integer id) {
        return invoiceService.deleteInvoice(id);
    }
}