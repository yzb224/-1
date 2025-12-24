<template>
  <div class="voucher-query-container">
    <!-- 顶部工具栏 -->
    <div class="toolbar">
      <div class="period-selector">
        <span>凭证期间:</span>
        <select v-model="selectedPeriod">
          <option value="2021年11期">2021年11期</option>
          <option value="2021年10期">2021年10期</option>
          <option value="2021年9期">2021年9期</option>
        </select>
      </div>
      
      <div class="filter-options">
        <input type="text" v-model="searchKeyword" placeholder="过滤" class="search-input">
        <label class="checkbox-label">
          <input type="checkbox" v-model="showAmountSummary">显示凭证金额小计
        </label>
        <button class="refresh-btn" @click="refreshData">刷新</button>
      </div>
    </div>

    <!-- 功能按钮栏 -->
    <div class="action-buttons">
      <button class="primary-btn">新增</button>
      
      <div class="dropdown">
        <button class="dropdown-btn">审核</button>
      </div>
      
      <div class="dropdown">
        <button class="dropdown-btn">打印</button>
      </div>
      
      <button class="normal-btn">导入</button>
      
      <div class="dropdown">
        <button class="dropdown-btn">导出</button>
      </div>
      
      <div class="dropdown">
        <button class="dropdown-btn">删除</button>
      </div>
      
      <div class="dropdown">
        <button class="dropdown-btn">更多</button>
      </div>
    </div>

    <!-- 凭证表格 -->
    <div class="table-container">
      <table class="voucher-table">
        <thead>
          <tr>
            <th><input type="checkbox" v-model="selectAll"></th>
            <th>操作</th>
            <th>日期</th>
            <th>凭证字号</th>
            <th>借方金额</th>
            <th>贷方金额</th>
            <th>制单</th>
            <th>审核人</th>
            <th>状态</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(voucher, index) in vouchers" :key="voucher.id">
            <td><input type="checkbox" v-model="selectedVouchers[index]"></td>
            <td class="operation-buttons">
              <button class="edit-btn" @click="editVoucher(voucher)">编辑</button>
              <button class="delete-btn" @click="deleteVoucher(voucher)">删除</button>
              <button class="view-btn" @click="viewVoucherDetail(voucher)">查看</button>
              <!-- 查凭证模式下不显示通过和拒绝按钮 -->
              <!-- 审凭证模式下，在详情对话框中显示通过和拒绝按钮 -->
            </td>
            <td>{{ voucher.date }}</td>
            <td class="voucher-number">{{ voucher.number }}</td>
            <td class="amount">{{ voucher.debitAmount }}</td>
            <td class="amount">{{ voucher.creditAmount }}</td>
            <td>{{ voucher.creator }}</td>
            <td>{{ voucher.auditor || '' }}</td>
            <td>{{ getStatusText(voucher.status) }}</td>
          </tr>
        </tbody>
        <tfoot>
          <tr class="total-row">
            <td colspan="6" class="total-label">合计</td>
            <td class="total-amount">{{ totalDebitAmount }}</td>
            <td class="total-amount">{{ totalCreditAmount }}</td>
            <td></td>
            <td></td>
          </tr>
        </tfoot>
      </table>
    </div>
    

  </div>
  
  <!-- 凭证详情对话框 -->
  <el-dialog
    v-model="showDetailDialog"
    title="凭证详情"
    width="800px"
  >
    <div v-if="voucherDetail" class="voucher-detail-container">
      <!-- 凭证基本信息 -->
      <div class="voucher-info">
        <div class="info-row">
          <span class="info-label">凭证日期:</span>
          <span class="info-value">{{ voucherDetail.voucherDate ? new Date(voucherDetail.voucherDate).toISOString().split('T')[0] : '' }}</span>
          <span class="info-label">凭证字号:</span>
          <span class="info-value">{{ voucherDetail.number || '' }}</span>
          <span class="info-label">状态:</span>
          <span class="info-value status-{{ voucherDetail.status }}">{{ getStatusText(voucherDetail.status) }}</span>
          <span class="info-label">制单人:</span>
          <span class="info-value">{{ currentUser.realname }}</span>
          <span class="info-label">审核人:</span>
          <span class="info-value">{{ voucherDetail.auditor || '' }}</span>
        </div>
      </div>
      
      <!-- 凭证分录表格 -->
      <h4>凭证分录</h4>
      <table class="voucher-entries-table">
        <thead>
          <tr>
            <th>摘要</th>
            <th>科目</th>
            <th>借方金额</th>
            <th>贷方金额</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(entry, index) in voucherDetail.entries" :key="index">
            <td>{{ entry.abstractInfo || '' }}</td>
            <td>{{ entry.code }} {{ entry.name || '' }}</td>
            <td class="amount">{{ entry.debit > 0 ? entry.debit.toFixed(2) : '0.00' }}</td>
            <td class="amount">{{ entry.credit > 0 ? entry.credit.toFixed(2) : '0.00' }}</td>
          </tr>
          <tr class="total-row">
            <td colspan="2" class="total-label">合计</td>
            <td class="total-amount">{{ voucherDetail.totalDebit > 0 ? voucherDetail.totalDebit.toFixed(2) : '0.00' }}</td>
            <td class="total-amount">{{ voucherDetail.totalCredit > 0 ? voucherDetail.totalCredit.toFixed(2) : '0.00' }}</td>
          </tr>
        </tbody>
      </table>
      
      <!-- 审核操作按钮（仅在审凭证模式下显示） -->
      <div v-if="mode === 'approve' && currentVoucher && currentVoucher.status === 1" class="approve-actions">
        <el-button type="success" @click="approveVoucher(currentVoucher)">通过</el-button>
        <el-button type="danger" @click="rejectVoucher(currentVoucher)">拒绝</el-button>
      </div>
    </div>
    
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="showDetailDialog = false">关闭</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script>
import axios from 'axios'
import { ElDialog, ElButton } from 'element-plus'

export default {
  name: 'VoucherQuery',
  components: {
    ElDialog,
    ElButton
  },
  props: {
    mode: {
      type: String,
      default: 'query', // 'query' 表示查凭证，'approve' 表示审凭证
      validator: (value) => {
        return ['query', 'approve'].includes(value)
      }
    }
  },
  data() {
    return {
      selectedPeriod: '2021年11期',
      searchKeyword: '',
      showAmountSummary: false,
      selectAll: false,
      vouchers: [],
      selectedVouchers: [],
      // 当前登录用户信息
      currentUser: {
        realname: ''
      },
      // 详情对话框相关
      showDetailDialog: false,
      currentVoucher: null,
      // 凭证详情数据
      voucherDetail: null
    }
  },
  
  mounted() {
    // 获取当前登录用户信息
    this.getCurrentUser()
    // 组件挂载时获取凭证数据
    this.refreshData()
  },
  computed: {
    totalDebitAmount() {
      let total = 0
      this.vouchers.forEach(voucher => {
        if (voucher.debitAmount) {
          total += parseFloat(voucher.debitAmount.replace(/,/g, ''))
        }
      })
      return total.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
    },
    totalCreditAmount() {
      let total = 0
      this.vouchers.forEach(voucher => {
        if (voucher.creditAmount) {
          total += parseFloat(voucher.creditAmount.replace(/,/g, ''))
        }
      })
      return total.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
    }
  },
  methods: {
    async refreshData() {
      try {
        // 调用查询所有凭证接口
        const response = await axios.get(
          'http://localhost:8080/financial/voucher/list'
        )
        
        // 处理返回的数据，转换为前端需要的格式
        let formattedVouchers = []
        
        if (response.data && Array.isArray(response.data)) {
          response.data.forEach(voucher => {
            // 每个凭证只创建一行，显示基本信息和总金额
            formattedVouchers.push({
              id: `${voucher.id}`,
              date: voucher.voucherDate ? new Date(voucher.voucherDate).toISOString().split('T')[0] : '',
              number: voucher.number || '',
              debitAmount: voucher.totalDebit > 0 ? voucher.totalDebit.toFixed(2) : '0.00',
              creditAmount: voucher.totalCredit > 0 ? voucher.totalCredit.toFixed(2) : '0.00',
              status: voucher.status,
              creator: localStorage.getItem('token') ? JSON.parse(localStorage.getItem('token')).realname : '用户',
              auditor: voucher.auditor || '',
              voucherId: voucher.id // 保存原始凭证ID用于编辑和删除
            })
          })
        }
        
        // 根据模式过滤凭证
        if (this.mode === 'approve') {
          // 审凭证模式：只显示状态为已提交（status=1）的凭证
          formattedVouchers = formattedVouchers.filter(voucher => voucher.status === 1)
        }
        // 查凭证模式：显示所有状态的凭证
        
        this.vouchers = formattedVouchers.length > 0 ? formattedVouchers : []
        
        // 如果没有数据，显示提示信息
        if (this.vouchers.length === 0) {
          this.$message({
            type: 'info',
            message: '当前没有凭证数据'
          })
        }
        this.$message({
          type: 'success',
          message: '数据刷新成功'
        })
      } catch (error) {
        console.error('获取凭证数据失败:', error)
        this.$message({
          type: 'error',
          message: '获取数据失败，显示模拟数据'
        })
        // 出错时使用模拟数据
        this.vouchers = this.getMockVouchers()
      }
    },
    
    // 获取模拟数据
    getMockVouchers() {
      return [
        {
          id: 1,
          date: '2021-11-30',
          number: '记-1',
          summary: '购买笔记本',
          account: '1001002 库存现金',
          debitAmount: '',
          creditAmount: '500.00',
          hasAttachment: true,
          originalDocNumber: '',
          creator: '体验用户',
          voucherId: 1,
          status: 0,
          auditor: ''
        },
        {
          id: 2,
          date: '2021-11-30',
          number: '记-1',
          summary: '购买笔记本',
          account: '1122005 应收账款',
          debitAmount: '500.00',
          creditAmount: '',
          hasAttachment: false,
          originalDocNumber: '',
          creator: '体验用户',
          voucherId: 1,
          status: 0,
          auditor: ''
        },
        {
          id: 3,
          date: '2021-11-30',
          number: '记-2',
          summary: '冲销202111记-1...',
          account: '1001002 库存现金',
          debitAmount: '',
          creditAmount: '-500.00',
          hasAttachment: true,
          originalDocNumber: '',
          creator: '体验用户',
          voucherId: 2,
          status: 0,
          auditor: ''
        }
      ]
    },
    
    // 将状态数字转换为文本描述
    getStatusText(status) {
      switch (status) {
        case 0:
          return '草稿'
        case 1:
          return '已提交'
        case 2:
          return '已批准'
        case 3:
          return '已拒绝'
        case 4:
          return '已过账'
        default:
          return ''
      }
    },
    
    async editVoucher(voucher) {
      try {
        // 获取凭证详情
        const response = await axios.get(
          `http://localhost:8080/financial/voucher/detail?id=${voucher.voucherId}`
        )
        
        const voucherDetail = response.data
        console.log('编辑凭证详情:', voucherDetail)
        
        // 通过事件触发父组件（App.vue）的editVoucher方法
        this.$emit('edit-voucher', voucherDetail)
        
        this.$message({
          type: 'success',
          message: '跳转到编辑凭证页面'
        })
      } catch (error) {
        console.error('获取凭证详情失败:', error)
        this.$message({
          type: 'error',
          message: '获取凭证详情失败'
        })
      }
    },
    
    async deleteVoucher(voucher) {
      try {
        // 弹出删除确认对话框
        await this.$confirm('确定要删除该凭证吗？', '删除确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        // 调用删除凭证接口
        await axios.post(
          `http://localhost:8080/financial/voucher/delete?id=${voucher.voucherId}`
        )
        
        this.$message({
          type: 'success',
          message: '凭证删除成功'
        })
        
        // 重新加载数据
        this.refreshData()
      } catch (error) {
        if (error === 'cancel') {
          // 用户取消删除
          return
        }
        console.error('删除凭证失败:', error)
        this.$message({
          type: 'error',
          message: '删除凭证失败'
        })
      }
    },
    
    // 审核通过凭证
    async approveVoucher(voucher) {
      try {
        // 弹出审核确认对话框
        await this.$confirm('确定要通过该凭证吗？', '审核确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'success'
        })
        
        // 调用审核通过接口
        await axios.post(
          `http://localhost:8080/financial/voucher/approve?id=${voucher.voucherId}`
        )
        
        this.$message({
          type: 'success',
          message: '凭证审核通过成功'
        })
        
        // 关闭详情对话框
        this.showDetailDialog = false
        // 重新加载数据
        this.refreshData()
      } catch (error) {
        if (error === 'cancel') {
          // 用户取消审核
          return
        }
        console.error('审核通过凭证失败:', error)
        this.$message({
          type: 'error',
          message: '审核通过凭证失败'
        })
      }
    },
    
    // 拒绝凭证
    async rejectVoucher(voucher) {
      try {
        // 弹出拒绝确认对话框
        await this.$confirm('确定要拒绝该凭证吗？', '拒绝确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        // 调用拒绝接口
        await axios.post(
          `http://localhost:8080/financial/voucher/reject?id=${voucher.voucherId}`
        )
        
        this.$message({
          type: 'success',
          message: '凭证拒绝成功'
        })
        
        // 关闭详情对话框
        this.showDetailDialog = false
        // 重新加载数据
        this.refreshData()
      } catch (error) {
        if (error === 'cancel') {
          // 用户取消拒绝
          return
        }
        console.error('拒绝凭证失败:', error)
        this.$message({
          type: 'error',
          message: '拒绝凭证失败'
        })
      }
    },
    
    // 获取当前登录用户信息
    getCurrentUser() {
      try {
        const token = localStorage.getItem('token')
        if (token) {
          const userInfo = JSON.parse(token)
          this.currentUser.realname = userInfo.realname || '用户'
        }
      } catch (error) {
        console.error('获取当前用户信息失败:', error)
        this.currentUser.realname = '用户'
      }
    },
    
    // 查看凭证详情
    async viewVoucherDetail(voucher) {
      try {
        // 调用获取凭证详情接口
        const response = await axios.get(
          `http://localhost:8080/financial/voucher/detail?id=${voucher.voucherId}`
        )
        
        this.voucherDetail = response.data
        this.currentVoucher = voucher
        this.showDetailDialog = true
      } catch (error) {
        console.error('获取凭证详情失败:', error)
        this.$message({
          type: 'error',
          message: '获取凭证详情失败'
        })
      }
    }
  }
}
</script>

<style scoped>
.voucher-query-container {
  padding: 20px;
  font-family: Arial, sans-serif;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.period-selector {
  display: flex;
  align-items: center;
  gap: 10px;
}

.period-selector select {
  padding: 5px 10px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}

.filter-options {
  display: flex;
  align-items: center;
  gap: 15px;
}

.search-input {
  padding: 5px 10px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  width: 150px;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
}

.refresh-btn {
  padding: 5px 15px;
  background-color: #f5f7fa;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  cursor: pointer;
}

.refresh-btn:hover {
  background-color: #e4e7ed;
}

.action-buttons {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.primary-btn {
  padding: 8px 15px;
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.primary-btn:hover {
  background-color: #66b1ff;
}

.normal-btn,
.dropdown-btn {
  padding: 8px 15px;
  background-color: white;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  cursor: pointer;
  position: relative;
}

.normal-btn:hover,
.dropdown-btn:hover {
  border-color: #c6e2ff;
  color: #409eff;
}

.table-container {
  overflow-x: auto;
  width: 100%;
  display: block;
}

.voucher-table {
  min-width: 100%;
  width: auto;
  border-collapse: collapse;
  border: 1px solid #ebeef5;
}

.voucher-table th,
.voucher-table td {
  padding: 12px 8px;
  text-align: left;
  border-bottom: 1px solid #ebeef5;
  border-right: 1px solid #ebeef5;
}

.voucher-table th {
  background-color: #f5f7fa;
  font-weight: bold;
}

.voucher-table tr:hover {
  background-color: #f5f7fa;
}

.operation-buttons {
  display: flex;
  gap: 5px;
}

.edit-btn,
.delete-btn {
  padding: 2px 8px;
  font-size: 12px;
  border: none;
  border-radius: 3px;
  cursor: pointer;
}

.edit-btn {
  background-color: #f5f7fa;
  color: #606266;
}

.delete-btn {
  background-color: #fef0f0;
  color: #f56c6c;
}

.edit-btn:hover {
  background-color: #e4e7ed;
}

.delete-btn:hover {
  background-color: #fde2e2;
}

.approve-btn {
  background-color: #f0f9eb;
  color: #67c23a;
}

.approve-btn:hover {
  background-color: #e1f3d8;
}

.reject-btn {
  background-color: #fef0f0;
  color: #f56c6c;
}

.reject-btn:hover {
  background-color: #fde2e2;
}

.voucher-number {
  color: #409eff;
  font-weight: bold;
}

.amount {
  text-align: right;
}

.attachment-link {
  color: #409eff;
  cursor: pointer;
}

.attachment-link:hover {
  text-decoration: underline;
}

.total-row {
  background-color: #fafafa;
}

.total-label {
  font-weight: bold;
  text-align: right;
}

.total-amount {
  font-weight: bold;
  text-align: right;
}

/* 查看按钮样式 */
.view-btn {
  background-color: #ecf5ff;
  color: #409eff;
  padding: 2px 8px;
  font-size: 12px;
  border: none;
  border-radius: 3px;
  cursor: pointer;
}

.view-btn:hover {
  background-color: #d9ecff;
}

/* 凭证详情样式 */
.voucher-detail-container {
  padding: 20px;
}

.voucher-info {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.info-row {
  display: flex;
  gap: 20px;
  align-items: center;
}

.info-label {
  font-weight: bold;
  color: #606266;
}

.info-value {
  color: #303133;
}

.status-0 {
  color: #909399;
}

.status-1 {
  color: #e6a23c;
}

.status-2 {
  color: #67c23a;
}

.status-3 {
  color: #f56c6c;
}

.status-4 {
  color: #409eff;
}

.voucher-entries-table {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 20px;
}

.voucher-entries-table th,
.voucher-entries-table td {
  border: 1px solid #ebeef5;
  padding: 10px;
  text-align: left;
}

.voucher-entries-table th {
  background-color: #f5f7fa;
  font-weight: bold;
}

.voucher-entries-table .amount {
  text-align: right;
}

.voucher-entries-table .total-row {
  background-color: #fafafa;
  font-weight: bold;
}

.voucher-entries-table .total-label {
  text-align: right;
}

.voucher-entries-table .total-amount {
  text-align: right;
}

.approve-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 20px;
}

</style>