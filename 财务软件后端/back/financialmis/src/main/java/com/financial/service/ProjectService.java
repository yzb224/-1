package com.financial.service;

import com.financial.model.Project;
import com.financial.repository.ProjectRepository;
import com.financial.repository.SupplierRepository;
import com.financial.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 项目服务类
 * 实现项目相关的业务逻辑
 */
@Service
public class ProjectService {

    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private SupplierRepository supplierRepository;
    
    @Autowired
    private CustomerRepository customerRepository;

    /**
     * 查询所有项目
     * @return 项目列表
     */
    public List<Project> findAll() {
        return projectRepository.findAll();
    }

    /**
     * 根据ID查询项目
     * @param id 项目ID
     * @return 项目信息
     */
    public Project getById(Integer id) {
        return projectRepository.getById(id);
    }

    /**
     * 创建项目
     * @param project 项目信息
     * @return 操作结果
     */
    @Transactional
    public String createProject(Project project) {
        try {
            // 验证客户是否存在
            if (project.getCustomerId() != null) {
                if (customerRepository.getById(project.getCustomerId()) == null) {
                    return "客户不存在，请检查客户ID";
                }
            }
            
            // 设置默认状态
            if (project.getStatus() == null || project.getStatus().trim().isEmpty()) {
                project.setStatus("active");
            }
            
            // 保存项目
            int rowsAffected = projectRepository.save(project);
            if (rowsAffected > 0) {
                return "项目创建成功";
            } else {
                return "项目创建失败";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "项目创建失败：" + e.getMessage();
        }
    }

    /**
     * 更新项目信息
     * @param project 项目信息
     * @return 操作结果
     */
    @Transactional
    public String updateProject(Project project) {
        try {
            // 检查项目是否存在
            Project existingProject = projectRepository.getById(project.getId());
            if (existingProject == null) {
                return "项目不存在";
            }
            
            // 设置客户ID，如果请求中提供了customer_id字段，使用该字段的值；否则，使用customerId字段的值
            if (project.getCustomer_id() != null) {
                project.setCustomerId(project.getCustomer_id());
            }
            
            // 验证客户是否存在
            if (project.getCustomerId() != null) {
                if (customerRepository.getById(project.getCustomerId()) == null) {
                    return "客户不存在，请检查客户ID";
                }
            }
            
            // 设置状态，如果请求中没有提供status字段，使用原有项目的状态
            if (project.getStatus() == null || project.getStatus().trim().isEmpty()) {
                project.setStatus(existingProject.getStatus());
            }

            // 更新项目
            int rowsAffected = projectRepository.update(project);
            if (rowsAffected > 0) {
                return "项目更新成功";
            } else {
                return "项目更新失败";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "项目更新失败：" + e.getMessage();
        }
    }

    /**
     * 删除项目
     * @param id 项目ID
     * @return 操作结果
     */
    @Transactional
    public String deleteProject(Integer id) {
        try {
            // 检查项目是否存在
            Project project = projectRepository.getById(id);
            if (project == null) {
                return "项目不存在";
            }

            // 删除项目
            int rowsAffected = projectRepository.remove(id);
            if (rowsAffected > 0) {
                return "项目删除成功";
            } else {
                return "项目删除失败";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "项目删除失败：" + e.getMessage();
        }
    }
}