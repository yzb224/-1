package com.financial.controller;

import com.financial.model.VoucherEntry;
import com.financial.service.VoucherEntryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 凭证分录控制器
 * 处理凭证分录相关的HTTP请求
 */
@RestController
@RequestMapping("/voucher_entry")
public class VoucherEntryController {
    
    @Autowired
    private VoucherEntryService voucherEntryService;
    
    /**
     * 查询所有凭证分录
     * @return 凭证分录列表
     */
    @GetMapping("/list")
    public List<VoucherEntry> findAll() {
        return voucherEntryService.findAll();
    }
    
    /**
     * 根据ID查询凭证分录详情
     * @param id 凭证分录ID
     * @return 凭证分录信息
     */
    @GetMapping("/detail")
    public VoucherEntry getById(@RequestParam("id") Integer id) {
        return voucherEntryService.getById(id);
    }
    
    /**
     * 根据凭证ID查询分录列表
     * @param voucherId 凭证ID
     * @return 凭证分录列表
     */
    @GetMapping("/list_by_voucher")
    public List<VoucherEntry> findByVoucherId(@RequestParam("voucher_id") Integer voucherId) {
        return voucherEntryService.findByVoucherId(voucherId);
    }
    
    /**
     * 创建凭证分录
     * @param entry 凭证分录信息
     * @return 操作结果
     */
    @PostMapping("/create")
    public String create(@RequestBody VoucherEntry entry) {
        return voucherEntryService.createVoucherEntry(entry);
    }
    
    /**
     * 更新凭证分录
     * @param entry 凭证分录信息
     * @return 操作结果
     */
    @PostMapping("/update")
    public String update(@RequestBody VoucherEntry entry) {
        return voucherEntryService.updateVoucherEntry(entry);
    }
    
    /**
     * 删除凭证分录
     * @param id 凭证分录ID
     * @return 操作结果
     */
    @PostMapping("/delete")
    public String delete(@RequestParam("id") Integer id) {
        return voucherEntryService.deleteVoucherEntry(id);
    }
}
