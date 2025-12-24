package com.financial.repository;

import com.financial.model.Project;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 项目Mapper接口
 * 用于定义项目相关的数据库操作
 */
@Mapper
public interface ProjectRepository {
    
    /**
     * 查询所有项目
     * @return 项目列表
     */
    List<Project> findAll();
    
    /**
     * 根据ID查询项目
     * @param id 项目ID
     * @return 项目信息
     */
    Project getById(Integer id);
    
    /**
     * 添加项目
     * @param project 项目信息
     * @return 影响的行数
     */
    int save(Project project);
    
    /**
     * 更新项目信息
     * @param project 项目信息
     * @return 影响的行数
     */
    int update(Project project);
    
    /**
     * 删除项目
     * @param id 项目ID
     * @return 影响的行数
     */
    int remove(Integer id);
}