package com.financial.service;

import com.financial.model.Invoice;
import com.financial.model.InvoiceItem;
import com.financial.repository.InvoiceRepository;
import com.financial.repository.InvoiceItemRepository;
import com.financial.repository.CustomerRepository;
import com.financial.repository.SupplierRepository;
import com.financial.repository.ProjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 发票服务类
 * 实现发票相关的业务逻辑
 */
@Service
public class InvoiceService {

    @Autowired
    private InvoiceRepository invoiceRepository;
    
    @Autowired
    private InvoiceItemRepository invoiceItemRepository;
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private SupplierRepository supplierRepository;
    
    @Autowired
    private ProjectRepository projectRepository;
    
    /**
     * 查询所有发票
     * @return 发票列表
     */
    public List<Invoice> findAll() {
        return invoiceRepository.findAll();
    }

    /**
     * 根据ID查询发票详情
     * @param id 发票ID
     * @return 发票信息
     */
    public Invoice getById(Integer id) {
        return invoiceRepository.getById(id);
    }

    /**
     * 创建发票（包含行项目）
     * @param invoice 发票信息
     * @return 操作结果
     */
    @Transactional
    public String createInvoice(Invoice invoice) {
        try {
            // 验证客户ID是否存在
            if (invoice.getCustomerId() != null) {
                Object customer = customerRepository.getById(invoice.getCustomerId());
                if (customer == null) {
                    return "客户ID不存在";
                }
            }
            
            // 验证供应商ID是否存在
            if (invoice.getSupplierId() != null) {
                Object supplier = supplierRepository.getById(invoice.getSupplierId());
                if (supplier == null) {
                    return "供应商ID不存在";
                }
            }
            
            // 验证项目ID是否存在
            if (invoice.getProjectId() != null) {
                Object project = projectRepository.getById(invoice.getProjectId());
                if (project == null) {
                    return "项目ID不存在";
                }
            }
            
            // 设置创建时间
            invoice.setCreatedAt(new Date());
            invoice.setUpdatedAt(new Date());
            
            // 如果发票日期为null，设置为当前日期
            if (invoice.getInvoiceDate() == null) {
                invoice.setInvoiceDate(new Date());
            }
            
            // 保存发票
            int rowsAffected = invoiceRepository.save(invoice);
            if (rowsAffected <= 0) {
                return "发票创建失败";
            }
            
            // 保存发票行项目
            if (invoice.getItems() != null && !invoice.getItems().isEmpty()) {
                for (InvoiceItem item : invoice.getItems()) {
                    item.setInvoiceId(invoice.getId());
                    // 如果description为null，设置默认值
                    if (item.getDescription() == null) {
                        item.setDescription("无描述");
                    }
                    // 如果amount为null，设置默认值0
                    if (item.getAmount() == null) {
                        item.setAmount(new BigDecimal("0.00"));
                    }
                }
                invoiceItemRepository.batchSave(invoice.getItems());
            }
            
            return "发票创建成功";
        } catch (Exception e) {
            e.printStackTrace();
            return "发票创建失败：" + e.getMessage();
        }
    }

    /**
     * 更新发票（包含行项目）
     * @param invoice 发票信息
     * @return 操作结果
     */
    @Transactional
    public String updateInvoice(Invoice invoice) {
        try {
            // 检查发票是否存在
            Invoice existingInvoice = invoiceRepository.getById(invoice.getId());
            if (existingInvoice == null) {
                return "发票不存在";
            }
            
            // 验证客户ID是否存在
            if (invoice.getCustomerId() != null) {
                Object customer = customerRepository.getById(invoice.getCustomerId());
                if (customer == null) {
                    return "客户ID不存在";
                }
            }
            
            // 验证供应商ID是否存在
            if (invoice.getSupplierId() != null) {
                Object supplier = supplierRepository.getById(invoice.getSupplierId());
                if (supplier == null) {
                    return "供应商ID不存在";
                }
            }
            
            // 验证项目ID是否存在
            if (invoice.getProjectId() != null) {
                Object project = projectRepository.getById(invoice.getProjectId());
                if (project == null) {
                    return "项目ID不存在";
                }
            }
            
            // 设置更新时间
            invoice.setUpdatedAt(new Date());
            
            // 如果发票日期为null，使用原有值或当前日期
            if (invoice.getInvoiceDate() == null) {
                if (existingInvoice.getInvoiceDate() != null) {
                    invoice.setInvoiceDate(existingInvoice.getInvoiceDate());
                } else {
                    invoice.setInvoiceDate(new Date());
                }
            }
            
            // 更新发票信息
            int rowsAffected = invoiceRepository.update(invoice);
            if (rowsAffected <= 0) {
                return "发票更新失败";
            }
            
            // 删除旧的行项目
            invoiceItemRepository.removeByInvoiceId(invoice.getId());
            
            // 保存新的行项目
            if (invoice.getItems() != null && !invoice.getItems().isEmpty()) {
                for (InvoiceItem item : invoice.getItems()) {
                    item.setInvoiceId(invoice.getId());
                    // 如果description为null，设置默认值
                    if (item.getDescription() == null) {
                        item.setDescription("无描述");
                    }
                    // 如果amount为null，设置默认值0
                    if (item.getAmount() == null) {
                        item.setAmount(new BigDecimal("0.00"));
                    }
                }
                invoiceItemRepository.batchSave(invoice.getItems());
            }
            
            return "发票更新成功";
        } catch (Exception e) {
            e.printStackTrace();
            return "发票更新失败：" + e.getMessage();
        }
    }

    /**
     * 删除发票（包含行项目）
     * @param id 发票ID
     * @return 操作结果
     */
    @Transactional
    public String deleteInvoice(Integer id) {
        try {
            // 检查发票是否存在
            Invoice invoice = invoiceRepository.getById(id);
            if (invoice == null) {
                return "发票不存在";
            }
            
            // 删除发票行项目
            invoiceItemRepository.removeByInvoiceId(id);
            
            // 删除发票
            int rowsAffected = invoiceRepository.remove(id);
            if (rowsAffected > 0) {
                return "发票删除成功";
            } else {
                return "发票删除失败";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "发票删除失败：" + e.getMessage();
        }
    }
}