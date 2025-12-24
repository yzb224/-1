<template>
  <div class="invoice-container">
    <h3>发票管理</h3>
    
    <!-- 操作按钮区 -->
    <div class="action-bar">
      <el-button type="primary" @click="handleCreateInvoice">创建发票</el-button>
    </div>
    
    <!-- 发票列表 -->
    <el-table :data="invoiceList" style="width: 100%" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="code" label="发票编号" width="150" />
      <el-table-column prop="invoice_date" label="发票日期" width="180" />
      <el-table-column prop="customer_id" label="客户ID" width="100" />
      <el-table-column prop="supplier_id" label="供应商ID" width="100" />
      <el-table-column prop="project_id" label="项目ID" width="100" />
      <el-table-column prop="explanation" label="说明" width="200" />
      <el-table-column prop="type" label="类型" width="80" :formatter="formatInvoiceType" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button size="small" @click="handleViewDetail(scope.row)">查看详情</el-button>
          <el-button size="small" type="primary" @click="handleUpdateInvoice(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDeleteInvoice(scope.row.id)">删除</el-button>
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
    
    <!-- 创建/编辑发票对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="700px"
    >
      <el-form :model="formData" label-width="100px">
        <el-form-item label="发票编号">
          <el-input v-model="formData.code" placeholder="请输入发票编号" />
        </el-form-item>
        <el-form-item label="发票日期">
          <el-date-picker
            v-model="formData.invoice_date"
            type="datetime"
            placeholder="选择发票日期"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DDTHH:mm:ss.000+00:00"
          />
        </el-form-item>
        <el-form-item label="客户ID">
          <el-input v-model.number="formData.customer_id" type="number" placeholder="请输入客户ID" />
        </el-form-item>
        <el-form-item label="供应商ID">
          <el-input v-model.number="formData.supplier_id" type="number" placeholder="请输入供应商ID" />
        </el-form-item>
        <el-form-item label="项目ID">
          <el-input v-model.number="formData.project_id" type="number" placeholder="请输入项目ID" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="formData.explanation" type="textarea" placeholder="请输入说明" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="formData.type" placeholder="请选择发票类型" clearable>
            <el-option label="进项发票" value="0" />
            <el-option label="销项发票" value="1" />
          </el-select>
        </el-form-item>
        
        <!-- 发票行项目 -->
        <el-form-item label="行项目">
          <div v-for="(item, index) in formData.items" :key="index" class="item-row">
            <span style="width: 80px; margin-right: 10px; display: inline-block; text-align: center;">
              {{ item.line_number }}
            </span>
            <el-input
              v-model.number="item.quantity"
              type="number"
              placeholder="数量"
              style="width: 100px; margin-right: 10px;"
            />
            <el-input
              v-model.number="item.unit_price"
              type="number"
              placeholder="单价"
              style="width: 120px; margin-right: 10px;"
            />
            <el-input
              v-model="item.explanation"
              placeholder="说明"
              style="flex: 1; margin-right: 10px;"
            />
            <el-button
              type="danger"
              size="small"
              @click="handleRemoveItem(index)"
            >删除</el-button>
          </div>
          <el-button
            type="primary"
            size="small"
            @click="handleAddItem"
            style="margin-top: 10px;"
          >添加行项目</el-button>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确认</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 发票详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="发票详情"
      width="700px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="ID">{{ detailData.id }}</el-descriptions-item>
        <el-descriptions-item label="发票编号">{{ detailData.code }}</el-descriptions-item>
        <el-descriptions-item label="发票日期">{{ formatDate(detailData.invoice_date) }}</el-descriptions-item>
        <el-descriptions-item label="客户ID">{{ detailData.customer_id }}</el-descriptions-item>
        <el-descriptions-item label="供应商ID">{{ detailData.supplier_id }}</el-descriptions-item>
        <el-descriptions-item label="项目ID">{{ detailData.project_id }}</el-descriptions-item>
        <el-descriptions-item label="说明">{{ detailData.explanation }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ formatInvoiceType(detailData.type) }}</el-descriptions-item>
      </el-descriptions>
      
      <h4 style="margin-top: 20px;">行项目</h4>
      <el-table :data="detailData.items" style="width: 100%" border>
        <el-table-column prop="id" label="行项目ID" width="100" />
        <el-table-column prop="line_number" label="行号" width="80" />
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="unit_price" label="单价" width="120" />
        <el-table-column prop="explanation" label="说明" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script>
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'InvoiceManagement',
  setup() {
    const { ref, reactive } = require('vue')
    
    // 表格数据
    const invoiceList = ref([])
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
      invoice_date: '',
      customer_id: null,
      supplier_id: null,
      project_id: null,
      explanation: '',
      type: null,
      items: [
        {
          id: null,
          line_number: 1,
          quantity: '',
          unit_price: '',
          explanation: ''
        }
      ]
    })
    
    // 详情数据
    const detailData = ref({})
    
    // 加载发票列表
    const loadInvoiceList = async () => {
      try {
        const response = await axios.get('http://localhost:8080/financial/invoice/list', {
          params: {
            page: currentPage.value,
            size: pageSize.value
          }
        })
        console.log('发票列表响应数据:', response.data)
        // 直接使用响应数据，不假设data.data结构
        invoiceList.value = response.data
        total.value = response.data.length
      } catch (error) {
        console.error('加载发票列表失败:', error)
        ElMessage.error('加载发票列表失败')
      }
    }
    
    // 格式化发票类型
    const formatInvoiceType = (type) => {
      if (type === null) return ''
      return type === 0 ? '进项发票' : '销项发票'
    }
    
    // 格式化日期
    const formatDate = (dateString) => {
      if (!dateString) return ''
      const date = new Date(dateString)
      return date.toLocaleString()
    }
    
    // 分页事件处理
    const handleSizeChange = (size) => {
      pageSize.value = size
      loadInvoiceList()
    }
    
    const handleCurrentChange = (current) => {
      currentPage.value = current
      loadInvoiceList()
    }
    
    // 打开创建发票对话框
    const handleCreateInvoice = () => {
      dialogTitle.value = '创建发票'
      resetForm()
      dialogVisible.value = true
    }
    
    // 打开编辑发票对话框
    const handleUpdateInvoice = (row) => {
      console.log('编辑发票数据:', row)
      dialogTitle.value = '编辑发票'
      
      // 字段映射：后端字段名转前端字段名，并处理null值
      const mappedData = {
        id: row.id,
        code: row.code || '',
        invoice_date: row.invoiceDate,
        customer_id: row.customerId || '',
        supplier_id: row.supplierId || '',
        project_id: row.projectId || '',
        explanation: row.explanation || '',
        type: row.type !== null ? row.type : null,
        items: []
      }
      
      // 处理行项目，映射字段名并处理null值
      if (row.items && Array.isArray(row.items)) {
        mappedData.items = row.items.map((item, index) => ({
          id: item.id,
          line_number: index + 1,
          quantity: item.quantity || '',
          unit_price: item.unitPrice || '',
          explanation: item.description || ''
        }))
      }
      
      // 清空现有表单数据
      resetForm()
      // 赋值映射后的数据
      Object.assign(formData, mappedData)
      dialogVisible.value = true
    }
    
    // 查看发票详情
    const handleViewDetail = async (row) => {
      try {
        const response = await axios.get('http://localhost:8080/financial/invoice/detail', {
          params: { id: row.id }
        })
        console.log('发票详情数据:', response.data)
        
        const invoiceData = response.data
        // 字段映射：后端字段名转前端字段名，并处理null值
        const mappedData = {
          id: invoiceData.id,
          code: invoiceData.code || '',
          invoice_date: invoiceData.invoiceDate,
          customer_id: invoiceData.customerId || '',
          supplier_id: invoiceData.supplierId || '',
          project_id: invoiceData.projectId || '',
          explanation: invoiceData.explanation || '',
          type: invoiceData.type !== null ? invoiceData.type : null,
          items: []
        }
        
        // 处理行项目，映射字段名并处理null值
        if (invoiceData.items && Array.isArray(invoiceData.items)) {
          mappedData.items = invoiceData.items.map((item, index) => ({
            id: item.id,
            line_number: index + 1,
            quantity: item.quantity || 0,
            unit_price: item.unitPrice || 0,
            explanation: item.description || ''
          }))
        }
        
        detailData.value = mappedData
        detailDialogVisible.value = true
      } catch (error) {
        console.error('获取发票详情失败:', error)
        ElMessage.error('获取发票详情失败')
      }
    }
    
    // 删除发票
    const handleDeleteInvoice = async (id) => {
      ElMessageBox.confirm('确定要删除这条发票吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await axios.post(`http://localhost:8080/financial/invoice/delete?id=${id}`)
          ElMessage.success('删除成功')
          loadInvoiceList()
        } catch (error) {
          console.error('删除发票失败:', error)
          ElMessage.error('删除发票失败')
        }
      }).catch(() => {
        // 取消删除
      })
    }
    
    // 重置表单
    const resetForm = () => {
      formData.id = null
      formData.code = ''
      formData.invoice_date = ''
      formData.customer_id = null
      formData.supplier_id = null
      formData.project_id = null
      formData.explanation = ''
      formData.type = null
      formData.items = [
        {
          id: null,
          line_number: 1,
          quantity: '',
          unit_price: '',
          explanation: ''
        }
      ]
    }
    
    // 添加行项目
    const handleAddItem = () => {
      formData.items.push({
        id: null,
        line_number: formData.items.length + 1,
        quantity: '',
        unit_price: '',
        explanation: ''
      })
    }
    
    // 删除行项目
    const handleRemoveItem = (index) => {
      if (formData.items.length > 1) {
        formData.items.splice(index, 1)
        // 重新排序行号
        formData.items.forEach((item, i) => {
          item.line_number = i + 1
        })
      }
    }
    
    // 提交表单
    const handleSubmit = async () => {
      try {
        // 字段映射：前端字段名转后端字段名
        const submitData = {
          id: formData.id,
          code: formData.code,
          invoiceDate: formData.invoice_date,
          customerId: formData.customer_id,
          supplierId: formData.supplier_id,
          projectId: formData.project_id,
          explanation: formData.explanation,
          type: formData.type,
          items: formData.items.map(item => ({
            id: item.id,
            description: item.explanation,
            quantity: item.quantity,
            unitPrice: item.unit_price
          }))
        }
        
        if (formData.id) {
          // 更新发票
          await axios.post('http://localhost:8080/financial/invoice/update', submitData)
          ElMessage.success('更新发票成功')
        } else {
          // 创建发票
          await axios.post('http://localhost:8080/financial/invoice/create', submitData)
          ElMessage.success('创建发票成功')
        }
        dialogVisible.value = false
        loadInvoiceList()
      } catch (error) {
        console.error('操作发票失败:', error)
        ElMessage.error('操作发票失败')
      }
    }
    
    // 初始加载数据
    loadInvoiceList()
    
    return {
      invoiceList,
      total,
      currentPage,
      pageSize,
      dialogVisible,
      dialogTitle,
      detailDialogVisible,
      formData,
      detailData,
      formatInvoiceType,
      formatDate,
      handleSizeChange,
      handleCurrentChange,
      handleCreateInvoice,
      handleUpdateInvoice,
      handleViewDetail,
      handleDeleteInvoice,
      handleAddItem,
      handleRemoveItem,
      handleSubmit
    }
  }
}
</script>

<style scoped>
.invoice-container {
  padding: 20px;
}

.action-bar {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}

.item-row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}
</style>