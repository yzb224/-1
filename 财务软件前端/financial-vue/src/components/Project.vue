<template>
  <div class="project-container">
    <h3>项目管理</h3>
    
    <!-- 操作按钮区 -->
    <div class="action-bar">
      <el-button type="primary" @click="handleCreateProject">创建项目</el-button>
    </div>
    
    <!-- 项目列表 -->
    <el-table :data="projectList" style="width: 100%" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="code" label="项目编号" width="150" />
      <el-table-column prop="name" label="项目名称" width="200" />
      <el-table-column prop="type" label="类型" width="100" :formatter="formatProjectType" />
      <el-table-column prop="supplier_id" label="供应商ID" width="120" />
      <el-table-column prop="customer_id" label="客户ID" width="120" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="scope">
          <el-button size="small" @click="handleViewDetail(scope.row)">查看详情</el-button>
          <el-button size="small" type="primary" @click="handleUpdateProject(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDeleteProject(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 创建/编辑项目对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
    >
      <el-form :model="formData" label-width="100px">
        <el-form-item label="项目编号">
          <el-input v-model="formData.code" placeholder="请输入项目编号" />
        </el-form-item>
        <el-form-item label="项目名称">
          <el-input v-model="formData.name" placeholder="请输入项目名称" />
        </el-form-item>
        <el-form-item label="项目类型">
          <el-select v-model="formData.type" placeholder="请选择项目类型">
            <el-option label="供应商" value="0" />
            <el-option label="客户" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="供应商ID">
          <el-input v-model.number="formData.supplier_id" type="number" placeholder="请输入供应商ID" />
        </el-form-item>
        <el-form-item label="客户ID">
          <el-input v-model.number="formData.customer_id" type="number" placeholder="请输入客户ID" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确认</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 项目详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="项目详情"
      width="500px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="ID">{{ detailData.id }}</el-descriptions-item>
        <el-descriptions-item label="项目编号">{{ detailData.code }}</el-descriptions-item>
        <el-descriptions-item label="项目名称">{{ detailData.name }}</el-descriptions-item>
        <el-descriptions-item label="项目类型">{{ formatProjectType(detailData.type) }}</el-descriptions-item>
        <el-descriptions-item label="供应商ID">{{ detailData.supplier_id }}</el-descriptions-item>
        <el-descriptions-item label="客户ID">{{ detailData.customer_id }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script>
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'ProjectManagement',
  setup() {
    const { ref, reactive } = require('vue')
    
    // 表格数据
    const projectList = ref([])
    const total = ref(0)
    const currentPage = ref(1)
    const pageSize = ref(10)
    
    // 对话框状态
    const dialogVisible = ref(false)
    const dialogTitle = ref('')
    const detailDialogVisible = ref(false)
    
    // 表单数据
    const formData = reactive({
      id: null,
      code: '',
      name: '',
      type: 0,
      supplier_id: null,
      customer_id: null
    })
    
    // 详情数据
    const detailData = ref({})
    
    // 格式化项目类型
    const formatProjectType = (type) => {
      return type === 0 ? '供应商' : '客户'
    }
    
    // 加载项目列表
    const loadProjectList = async () => {
      try {
        const response = await axios.get('http://localhost:8080/financial/project/list', {
          params: {
            page: currentPage.value,
            size: pageSize.value
          }
        })
        console.log('项目列表响应数据:', response.data)
        // 直接使用响应数据，不假设data.data结构
        projectList.value = response.data
        total.value = response.data.length
      } catch (error) {
        console.error('加载项目列表失败:', error)
        ElMessage.error('加载项目列表失败')
      }
    }
    
    // 分页事件处理
    const handleSizeChange = (size) => {
      pageSize.value = size
      loadProjectList()
    }
    
    const handleCurrentChange = (current) => {
      currentPage.value = current
      loadProjectList()
    }
    
    // 打开创建项目对话框
    const handleCreateProject = () => {
      dialogTitle.value = '创建项目'
      resetForm()
      dialogVisible.value = true
    }
    
    // 打开编辑项目对话框
    const handleUpdateProject = (row) => {
      dialogTitle.value = '编辑项目'
      Object.assign(formData, row)
      dialogVisible.value = true
    }
    
    // 查看项目详情
    const handleViewDetail = async (row) => {
      try {
        const response = await axios.get('http://localhost:8080/financial/project/detail', {
          params: { id: row.id }
        })
        detailData.value = response.data
        detailDialogVisible.value = true
      } catch (error) {
        console.error('获取项目详情失败:', error)
        ElMessage.error('获取项目详情失败')
      }
    }
    
    // 删除项目
    const handleDeleteProject = async (id) => {
      ElMessageBox.confirm('确定要删除这条项目记录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await axios.post(`http://localhost:8080/financial/project/delete?id=${id}`)
          ElMessage.success('删除成功')
          loadProjectList()
        } catch (error) {
          console.error('删除项目失败:', error)
          ElMessage.error('删除项目失败')
        }
      }).catch(() => {
        // 取消删除
      })
    }
    
    // 重置表单
    const resetForm = () => {
      formData.id = null
      formData.code = ''
      formData.name = ''
      formData.type = 0
      formData.supplier_id = null
      formData.customer_id = null
    }
    
    // 提交表单
    const handleSubmit = async () => {
      try {
        if (formData.id) {
          // 更新项目
          await axios.post('http://localhost:8080/financial/project/update', formData)
          ElMessage.success('更新项目成功')
        } else {
          // 创建项目
          await axios.post('http://localhost:8080/financial/project/create', formData)
          ElMessage.success('创建项目成功')
        }
        dialogVisible.value = false
        loadProjectList()
      } catch (error) {
        console.error('操作项目失败:', error)
        ElMessage.error('操作项目失败')
      }
    }
    
    // 初始加载数据
    loadProjectList()
    
    return {
      projectList,
      total,
      currentPage,
      pageSize,
      dialogVisible,
      dialogTitle,
      detailDialogVisible,
      formData,
      detailData,
      formatProjectType,
      handleSizeChange,
      handleCurrentChange,
      handleCreateProject,
      handleUpdateProject,
      handleViewDetail,
      handleDeleteProject,
      handleSubmit
    }
  }
}
</script>

<style scoped>
.project-container {
  padding: 20px;
}

.action-bar {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}
</style>