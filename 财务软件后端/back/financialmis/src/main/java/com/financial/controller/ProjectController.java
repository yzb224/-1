package com.financial.controller;

import com.financial.model.Project;
import com.financial.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 项目控制器
 * 处理项目相关的HTTP请求
 */
@RestController
@RequestMapping("/project")
public class ProjectController {
    
    @Autowired
    private ProjectService projectService;
    
    /**
     * 查询所有项目
     * @return 项目列表
     */
    @GetMapping("/list")
    public List<Project> findAll() {
        return projectService.findAll();
    }
    
    /**
     * 根据ID查询项目详情
     * @param id 项目ID
     * @return 项目信息
     */
    @GetMapping("/detail")
    public Project getById(@RequestParam("id") Integer id) {
        return projectService.getById(id);
    }
    
    /**
     * 创建项目
     * @param project 项目信息
     * @return 操作结果
     */
    @PostMapping("/create")
    public String create(@RequestBody Project project) {
        return projectService.createProject(project);
    }
    
    /**
     * 更新项目
     * @param project 项目信息
     * @return 操作结果
     */
    @PostMapping("/update")
    public String update(@RequestBody Project project) {
        return projectService.updateProject(project);
    }
    
    /**
     * 删除项目
     * @param id 项目ID
     * @return 操作结果
     */
    @GetMapping("/delete")
    public String delete(@RequestParam("id") Integer id) {
        return projectService.deleteProject(id);
    }
}