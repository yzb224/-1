<template>
  <div class="customer-container">
    <h3>客户管理</h3>
    
    <!-- 操作按钮区 -->
    <div class="action-bar">
      <el-button type="primary" @click="handleCreateCustomer">创建客户</el-button>
    </div>
    
    <!-- 客户列表 -->
    <el-table :data="customerList" style="width: 100%" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="company_name" label="公司名称" width="200" />
      <el-table-column prop="link_name" label="联系人" width="120" />
      <el-table-column prop="link_phone" label="联系电话" width="150" />
      <el-table-column prop="explanation" label="说明" width="300" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="scope">
          <el-button size="small" @click="handleViewDetail(scope.row)">查看详情</el-button>
          <el-button size="small" type="primary" @click="handleUpdateCustomer(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDeleteCustomer(scope.row.id)">删除</el-button>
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
    
    <!-- 创建/编辑客户对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
    >
      <el-form :model="formData" label-width="100px">
        <el-form-item label="公司名称">
          <el-input v-model="formData.company_name" placeholder="请输入公司名称" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="formData.link_name" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="formData.link_phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="formData.explanation" type="textarea" placeholder="请输入说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确认</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 客户详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="客户详情"
      width="500px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="ID">{{ detailData.id }}</el-descriptions-item>
        <el-descriptions-item label="公司名称">{{ detailData.company_name }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ detailData.link_name }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detailData.link_phone }}</el-descriptions-item>
        <el-descriptions-item label="说明">{{ detailData.explanation }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script>
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'CustomerManagement',
  setup() {
    const { ref, reactive } = require('vue')
    
    // 表格数据
    const customerList = ref([])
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
      company_name: '',
      link_name: '',
      link_phone: '',
      explanation: ''
    })
    
    // 详情数据
    const detailData = ref({})
    
    // 加载客户列表
    const loadCustomerList = async () => {
      try {
        const response = await axios.get('http://localhost:8080/financial/customer/list', {
          params: {
            page: currentPage.value,
            size: pageSize.value
          }
        })
        console.log('客户列表响应数据:', response.data)
        // 直接使用响应数据，不假设data.data结构
        customerList.value = response.data
        total.value = response.data.length
      } catch (error) {
        console.error('加载客户列表失败:', error)
        ElMessage.error('加载客户列表失败')
      }
    }
    
    // 分页事件处理
    const handleSizeChange = (size) => {
      pageSize.value = size
      loadCustomerList()
    }
    
    const handleCurrentChange = (current) => {
      currentPage.value = current
      loadCustomerList()
    }
    
    // 打开创建客户对话框
    const handleCreateCustomer = () => {
      dialogTitle.value = '创建客户'
      resetForm()
      dialogVisible.value = true
    }
    
    // 打开编辑客户对话框
    const handleUpdateCustomer = (row) => {
      dialogTitle.value = '编辑客户'
      Object.assign(formData, row)
      dialogVisible.value = true
    }
    
    // 查看客户详情
    const handleViewDetail = async (row) => {
      try {
        const response = await axios.get('http://localhost:8080/financial/customer/detail', {
          params: { id: row.id }
        })
        detailData.value = response.data
        detailDialogVisible.value = true
      } catch (error) {
        console.error('获取客户详情失败:', error)
        ElMessage.error('获取客户详情失败')
      }
    }
    
    // 删除客户
    const handleDeleteCustomer = async (id) => {
      ElMessageBox.confirm('确定要删除这条客户记录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await axios.post(`http://localhost:8080/financial/customer/delete?id=${id}`)
          ElMessage.success('删除成功')
          loadCustomerList()
        } catch (error) {
          console.error('删除客户失败:', error)
          ElMessage.error('删除客户失败')
        }
      }).catch(() => {
        // 取消删除
      })
    }
    
    // 重置表单
    const resetForm = () => {
      formData.id = null
      formData.company_name = ''
      formData.link_name = ''
      formData.link_phone = ''
      formData.explanation = ''
    }
    
    // 提交表单
    const handleSubmit = async () => {
      try {
        if (formData.id) {
          // 更新客户
          await axios.post('http://localhost:8080/financial/customer/update', formData)
          ElMessage.success('更新客户成功')
        } else {
          // 创建客户
          await axios.post('http://localhost:8080/financial/customer/create', formData)
          ElMessage.success('创建客户成功')
        }
        dialogVisible.value = false
        loadCustomerList()
      } catch (error) {
        console.error('操作客户失败:', error)
        ElMessage.error('操作客户失败')
      }
    }
    
    // 初始加载数据
    loadCustomerList()
    
    return {
      customerList,
      total,
      currentPage,
      pageSize,
      dialogVisible,
      dialogTitle,
      detailDialogVisible,
      formData,
      detailData,
      handleSizeChange,
      handleCurrentChange,
      handleCreateCustomer,
      handleUpdateCustomer,
      handleViewDetail,
      handleDeleteCustomer,
      handleSubmit
    }
  }
}
</script>

<style scoped>
.customer-container {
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