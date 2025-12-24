package com.financial.controller;

import com.financial.model.Account;
import com.financial.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 科目控制器
 * 处理科目相关的HTTP请求
 */
@RestController
@RequestMapping("/account")
public class AccountController {
    
    @Autowired
    private AccountService accountService;
    
    /**
     * 查询所有科目
     * @return 科目列表
     */
    @GetMapping("/list")
    public List<Account> findAll() {
        return accountService.findAll();
    }
    
    /**
     * 根据ID查询科目详情
     * @param id 科目ID
     * @return 科目信息
     */
    @GetMapping("/detail")
    public Account getById(@RequestParam("id") Integer id) {
        return accountService.getById(id);
    }
    
    /**
     * 根据科目代码查询科目
     * @param code 科目代码
     * @return 科目信息
     */
    @GetMapping("/getByCode")
    public Account getByCode(@RequestParam("code") String code) {
        return accountService.getByCode(code);
    }
    
    /**
     * 查询子科目
     * @param parentId 父级科目ID
     * @return 子科目列表
     */
    @GetMapping("/children")
    public List<Account> findChildren(@RequestParam("parentId") Integer parentId) {
        return accountService.findByParentId(parentId);
    }
    
    /**
     * 查询所有明细科目
     * @return 明细科目列表
     */
    @GetMapping("/detailList")
    public List<Account> findDetailAccounts() {
        return accountService.findDetailAccounts();
    }
    
    /**
     * 创建科目
     * @param account 科目信息
     * @return 操作结果
     */
    @PostMapping("/create")
    public String create(@RequestBody Account account) {
        return accountService.createAccount(account);
    }
    
    /**
     * 更新科目
     * @param account 科目信息
     * @return 操作结果
     */
    @PostMapping("/update")
    public String update(@RequestBody Account account) {
        return accountService.updateAccount(account);
    }
    
    /**
     * 删除科目
     * @param id 科目ID
     * @return 操作结果
     */
    @PostMapping("/delete")
    public String delete(@RequestParam("id") Integer id) {
        return accountService.deleteAccount(id);
    }
}