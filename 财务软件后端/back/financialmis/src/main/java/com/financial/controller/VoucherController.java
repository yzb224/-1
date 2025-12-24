package com.financial.controller;

import com.financial.model.Voucher;
import com.financial.service.VoucherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 凭证控制器
 * 处理凭证相关的HTTP请求
 */
@RestController
@RequestMapping("/voucher")
public class VoucherController {
    
    @Autowired
    private VoucherService voucherService;
    
    /**
     * 查询所有凭证
     * @return 凭证列表
     */
    @GetMapping("/list")
    public List<Voucher> findAll() {
        return voucherService.findAll();
    }
    
    /**
     * 根据ID查询凭证详情
     * @param id 凭证ID
     * @return 凭证信息
     */
    @GetMapping("/detail")
    public Voucher getById(@RequestParam("id") Integer id) {
        return voucherService.getById(id);
    }
    
    /**
     * 根据条件查询凭证（支持表单传参）
     * @param voucher 查询条件
     * @return 凭证列表
     */
    @PostMapping("/search")
    public List<Voucher> search(@RequestBody Voucher voucher) {
        return voucherService.findByCondition(voucher);
    }
    
    /**
     * 创建凭证（支持表单传参）
     * @param voucher 凭证信息
     * @return 操作结果
     */
    @PostMapping("/create")
    public String create(@RequestBody Voucher voucher) {
        return voucherService.createVoucher(voucher);
    }
    
    /**
     * 更新凭证（支持表单传参）
     * @param voucher 凭证信息
     * @return 操作结果
     */
    @PostMapping("/update")
    public String update(@RequestBody Voucher voucher) {
        return voucherService.updateVoucher(voucher);
    }
    
    /**
     * 删除凭证
     * @param id 凭证ID
     * @return 操作结果
     */
    @PostMapping("/delete")
    public String delete(@RequestParam("id") Integer id) {
        return voucherService.deleteVoucher(id);
    }
}