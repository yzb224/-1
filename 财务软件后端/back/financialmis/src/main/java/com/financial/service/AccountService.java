package com.financial.service;

import com.financial.model.Account;
import com.financial.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 科目服务类
 * 实现科目相关的业务逻辑
 */
@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    /**
     * 查询所有科目
     * @return 科目列表
     */
    public List<Account> findAll() {
        return accountRepository.findAll();
    }

    /**
     * 根据ID查询科目
     * @param id 科目ID
     * @return 科目信息
     */
    public Account getById(Integer id) {
        return accountRepository.getById(id);
    }

    /**
     * 根据科目代码查询科目
     * @param code 科目代码
     * @return 科目信息
     */
    public Account getByCode(String code) {
        return accountRepository.getByCode(code);
    }

    /**
     * 创建科目
     * @param account 科目信息
     * @return 操作结果
     */
    @Transactional
    public String createAccount(Account account) {
        try {
            // 验证科目代码是否已存在
            Account existingAccount = accountRepository.getByCode(account.getCode());
            if (existingAccount != null) {
                return "科目代码已存在，请使用其他代码";
            }

            // 如果没有设置合计，默认为0
            if (account.getTotal() == null) {
                account.setTotal(BigDecimal.ZERO);
            }

            // 保存科目
            int rowsAffected = accountRepository.save(account);
            if (rowsAffected > 0) {
                return "科目创建成功";
            } else {
                return "科目创建失败";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "科目创建失败：" + e.getMessage();
        }
    }

    /**
     * 更新科目信息
     * @param account 科目信息
     * @return 操作结果
     */
    @Transactional
    public String updateAccount(Account account) {
        try {
            // 检查科目是否存在
            Account existingAccount = accountRepository.getById(account.getId());
            if (existingAccount == null) {
                return "科目不存在";
            }

            // 验证科目代码是否被其他科目使用
            Account codeAccount = accountRepository.getByCode(account.getCode());
            if (codeAccount != null && !codeAccount.getId().equals(account.getId())) {
                return "科目代码已被其他科目使用，请使用其他代码";
            }

            // 更新科目
            int rowsAffected = accountRepository.update(account);
            if (rowsAffected > 0) {
                return "科目更新成功";
            } else {
                return "科目更新失败";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "科目更新失败：" + e.getMessage();
        }
    }

    /**
     * 删除科目
     * @param id 科目ID
     * @return 操作结果
     */
    @Transactional
    public String deleteAccount(Integer id) {
        try {
            // 检查科目是否存在
            Account account = accountRepository.getById(id);
            if (account == null) {
                return "科目不存在";
            }

            // 检查是否有子科目
            List<Account> children = accountRepository.findByParentId(id);
            if (children != null && !children.isEmpty()) {
                return "该科目存在子科目，无法删除";
            }

            // 删除科目
            int rowsAffected = accountRepository.remove(id);
            if (rowsAffected > 0) {
                return "科目删除成功";
            } else {
                return "科目删除失败";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "科目删除失败：" + e.getMessage();
        }
    }

    /**
     * 查询子科目
     * @param parentId 父级科目ID
     * @return 子科目列表
     */
    public List<Account> findByParentId(Integer parentId) {
        return accountRepository.findByParentId(parentId);
    }

    /**
     * 查询明细科目
     * @return 明细科目列表
     */
    public List<Account> findDetailAccounts() {
        return accountRepository.findByIsDetail(true);
    }
}