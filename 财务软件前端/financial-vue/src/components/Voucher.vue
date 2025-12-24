<template>
  <div class="voucher-container">
    <div class="voucher-header">
      <h2>记账凭证</h2>
      <span>{{ currentPeriod }}</span>
      <div class="voucher-actions">
      </div>
    </div>

    <!-- 凭证字号选择框 -->
    <div class="voucher-number-section">
      <label>凭证字号:</label>
      <div class="voucher-number-input">
        <span>记字第</span>
        <input type="number" v-model="voucherNumber" min="1"  style="width: 60px; text-align: center;">
        <span>号</span>
      </div>
      
      <!-- 日期选择器 -->
      <div class="date-picker-container">
        <span class="demonstration">选择日期</span>
        <el-date-picker 
          v-model="value2" 
          align="right" 
          type="date" 
          placeholder="选择日期" 
          :picker-options="pickerOptions"> 
        </el-date-picker>
      </div>
      
      <!-- 左右箭头按钮 -->
      <div class="arrow-buttons">
        <button class="arrow-btn left-arrow" @click="previousVoucher">&lt;</button>
        <button class="arrow-btn right-arrow" @click="nextVoucher">&gt;</button>
      </div>
    </div>


    <!-- 凭证表格 -->
    <table class="voucher-table">
      <thead>
        <tr class="header-row">
          <th></th>
          <th>摘要</th>
          <th>科目</th>
          <th>数量</th>
          <th>借方金额</th>
          <th>贷方金额</th>
        </tr>
        <!-- 移除金额单位显示行 -->
      </thead>
      <tbody>
        <tr v-for="(row, index) in rows" :key="index">
          <td class="row-number">{{ index + 1 }}</td>
          <td class="summary-cell">
            <div 
              class="summary-wrapper" 
              @click="editSummary(index)"
              ref="summaryCells"
            >
              <span class="summary-text">{{ getTruncatedSummary(row.summary) }}</span>
            </div>
          </td>
          <td class="subject-cell">
            <div class="subject-selector">
              <input 
                type="text" 
                class="subject-input" 
                v-model="row.subject" 
                placeholder="科目" 
                readonly 
                @click="openAccountTree(index)"
              />
              <span class="dropdown-arrow" @click="openAccountTree(index)">▼</span>
            </div>
          </td>
          <td class="quantity-cell">
            <input type="text" class="quantity-input" v-model="row.quantity" placeholder="数量" />
          </td>
          <td class="amount-cell">
            <!-- 简化为单个数字输入框 -->
            <input 
              type="text" 
              class="single-amount-input" 
              :value="row.debitAmount === 0 ? '' : row.debitAmount" 
              placeholder="0.00" 
              @input="handleAmountInput(index, 'debit', $event.target.value)"
            />
          </td>
          <td class="amount-cell">
            <!-- 简化为单个数字输入框 -->
            <input 
              type="text" 
              class="single-amount-input" 
              :value="row.creditAmount === 0 ? '' : row.creditAmount" 
              placeholder="0.00" 
              @input="handleAmountInput(index, 'credit', $event.target.value)"
            />
          </td>
        </tr>
        <tr class="total-row">
          <td></td>
          <td class="total-label" colspan="3"><strong>合计:</strong></td>
          <td class="amount-cell">
            <!-- 合计显示也简化，并确保正确处理 -->
            <input type="text" class="single-amount-input total-amount" readonly :value="(parseFloat(totalDebitAmount) || 0).toFixed(2)" />
          </td>
          <td class="amount-cell">
            <!-- 合计显示也简化，并确保正确处理 -->
            <input type="text" class="single-amount-input total-amount" readonly :value="(parseFloat(totalCreditAmount) || 0).toFixed(2)" />
          </td>
        </tr>
        <tr class="total-text-row">
          <td></td>
          <td class="total-text" colspan="5"><strong>合计: {{ toChineseAmount(parseFloat(totalDebitAmount) || 0) }}</strong></td>
        </tr>
      </tbody>
    </table>

    <!-- 制单人信息 -->
    <div class="creator-info">
      <span>制单人: {{ realname }}</span>
      <div class="action-buttons">
        <button class="save-new-btn" @click="handleSaveAndNew">保存并新增</button>
        <button class="save-btn" @click="handleSave">保存</button>
        <button class="draft-btn" @click="handleDraft">暂存</button>
      </div>
    </div>

    <!-- 科目树选择对话框 -->
    <el-dialog
      v-model="showAccountTree"
      title="选择科目"
      width="500px"
      :before-close="cancelAccountSelect"
    >
      <el-tree
        :data="accountTreeData"
        :props="{ label: 'label' }"
        node-key="id"
        default-expand-all
        @node-click="handleAccountSelect"
        style="max-height: 400px; overflow-y: auto;"
      />
      <template #footer>
        <span class="dialog-footer">
          <el-button type="danger" @click="clearAccountSelection()">取消选择</el-button>
          <el-button @click="cancelAccountSelect">关闭</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 摘要编辑浮框 -->
    <div 
      v-if="showSummaryPopup" 
      class="summary-popup" 
      :style="{ left: popupLeft + 'px', top: popupTop + 'px' }"
    >
      <div class="popup-header">
        <span>编辑摘要</span>
        <button class="close-btn" @click="finishEditingSummary">×</button>
      </div>
      <textarea 
        v-model="tempSummary" 
        class="summary-textarea" 
        placeholder="请输入摘要内容"
        ref="summaryTextarea"
        @blur="finishEditingSummary"
        @keyup.enter.ctrl="finishEditingSummary"
      ></textarea>
      <div class="popup-footer">
        <button class="confirm-btn" @click="finishEditingSummary">确认</button>
      </div>
    </div>
  </div>
</template>

<script>
import { ElDatePicker, ElTree, ElDialog, ElButton } from 'element-plus'
import axios from 'axios'

export default {
  name: 'VoucherComponent',
  components: {
    ElDatePicker,
    ElTree,
    ElDialog,
    ElButton
  },
  props: {
    editData: {
      type: Object,
      default: null
    }
  },
  data() {
    return {
      pickerOptions: {
        disabledDate(time) {
          return time.getTime() > Date.now();
        },
        shortcuts: [{
          text: '今天',
          onClick(picker) {
            picker.$emit('pick', new Date());
          }
        }, {
          text: '昨天',
          onClick(picker) {
            const date = new Date();
            date.setTime(date.getTime() - 3600 * 1000 * 24);
            picker.$emit('pick', date);
          }
        }, {
          text: '一周前',
          onClick(picker) {
            const date = new Date();
            date.setTime(date.getTime() - 3600 * 1000 * 24 * 7);
            picker.$emit('pick', date);
          }
        }]
      },
      value2: '',
      // 初始化5行凭证数据 - 包含示例数据
      rows: [
        {
          id: 1,
          summary: '',
          subject: '',
          quantity: '',
          debitAmount: 0,
          creditAmount: 0
        },
        {
          id: 2,
          summary: '',
          subject: '',
          quantity: '',
          debitAmount: 0,
          creditAmount: 0
        },
        {
          id: 3,
          summary: '',
          subject: '',
          quantity: '',
          debitAmount: 0,
          creditAmount: 0
        },
        {
          id: 4,
          summary: '',
          subject: '',
          quantity: '',
          debitAmount: 0,
          creditAmount: 0
        },
        {
          id: 5,
          summary: '',
          subject: '',
          quantity: '',
          debitAmount: 0,
          creditAmount: 0
        }
      ],
      // 账期、用户名称和头像变量
      currentPeriod: '2023年第11期',
      realname: localStorage.getItem('token') ? JSON.parse(localStorage.getItem('token')).realname : '',
      // 凭证字号选择
      voucherNumber: '',
      // 科目树相关数据
      accountTreeData: [],
      showAccountTree: false,
      selectedRowIndex: -1,
      // 摘要编辑相关
      showSummaryPopup: false,
      editingSummaryIndex: -1,
      tempSummary: '',
      popupLeft: 0,
      popupTop: 0,
      mockAccountData: [
        { id: 1, code: '1001', name: '库存现金', parentId: null, type: '资产' },
        { id: 2, code: '1002', name: '银行存款', parentId: null, type: '资产' },
        { id: 3, code: '100201', name: '工商银行', parentId: 2, type: '资产' },
        { id: 4, code: '100202', name: '建设银行', parentId: 2, type: '资产' },
        { id: 5, code: '1122', name: '应收账款', parentId: null, type: '资产' },
        { id: 6, code: '112201', name: '客户A', parentId: 5, type: '资产' },
        { id: 7, code: '112202', name: '客户B', parentId: 5, type: '资产' },
        { id: 8, code: '1221', name: '其他应收款', parentId: null, type: '资产' },
        { id: 9, code: '2001', name: '短期借款', parentId: null, type: '负债' },
        { id: 10, code: '2202', name: '应付账款', parentId: null, type: '负债' },
        { id: 11, code: '2221', name: '应交税费', parentId: null, type: '负债' },
        { id: 12, code: '222101', name: '增值税', parentId: 11, type: '负债' },
        { id: 13, code: '222102', name: '所得税', parentId: 11, type: '负债' },
        { id: 14, code: '4001', name: '实收资本', parentId: null, type: '所有者权益' },
        { id: 15, code: '6001', name: '主营业务收入', parentId: null, type: '收入' },
        { id: 16, code: '6401', name: '主营业务成本', parentId: null, type: '成本' },
        { id: 17, code: '6601', name: '销售费用', parentId: null, type: '费用' },
        { id: 18, code: '660101', name: '差旅费', parentId: 17, type: '费用' },
        { id: 19, code: '660102', name: '办公费', parentId: 17, type: '费用' },
        { id: 20, code: '6602', name: '管理费用', parentId: null, type: '费用' },
        { id: 21, code: '660201', name: '工资', parentId: 20, type: '费用' },
        { id: 22, code: '660202', name: '福利费', parentId: 20, type: '费用' }
      ]
    }
  },
  computed: {
    // 计算合计金额
    totalDebitAmount() {
      return this.rows.reduce((sum, row) => sum + (row.debitAmount || 0), 0)
    },
    
    totalCreditAmount() {
      return this.rows.reduce((sum, row) => sum + (row.creditAmount || 0), 0)
    }
  },
  inject: ['currentPage'],
  watch: {
    // 监听编辑数据变化，更新表单
    editData: {
      async handler(newData) {
        if (newData) {
          // 确保科目树数据已加载
          if (this.accountTreeData.length === 0) {
            await this.fetchAccountTreeData()
          }
          this.loadVoucherData(newData)
        }
      },
      immediate: true
    },
    // 监听页面变化，从录凭证页面离开时自动保存草稿
    currentPage: {
      async handler(newPage, oldPage) {
        if (oldPage === 'voucher' && newPage !== 'voucher') {
          // 自动保存草稿
          await this.handleAutoSaveDraft()
        }
      }
    }
  },
  methods: {
    // 左右箭头按钮相关方法
    previousVoucher() {
      // 实现上一张凭证的逻辑
      console.log('上一张凭证')
    },
    
    nextVoucher() {
      // 实现下一张凭证的逻辑
      console.log('下一张凭证')
    },

    // 简化的金额输入处理方法
    handleAmountInput(index, type, value) {
      // 只允许输入数字和小数点
      const cleanedValue = value.replace(/[^0-9.]/g, '')
      
      // 确保只有一个小数点
      const parts = cleanedValue.split('.')
      let formattedValue = parts[0]
      if (parts.length > 1) {
        // 限制小数位为两位
        formattedValue += '.' + parts[1].substring(0, 2)
      }
      
      // 转换为数字
      let amount = parseFloat(formattedValue) || 0
      
      // 更新金额
      if (type === 'debit') {
        this.rows[index].debitAmount = amount
      } else {
        this.rows[index].creditAmount = amount
      }
    },
    
    // 转换金额为中文大写
    toChineseAmount(amount) {
      const digits = ['零', '壹', '贰', '叁', '肆', '伍', '陆', '柒', '捌', '玖']
      const units = ['', '拾', '佰', '仟', '万', '拾', '佰', '仟', '亿']
      const decimalUnits = ['角', '分']
      
      if (amount === 0) return '零元整'
      
      let integerPart = Math.floor(amount).toString()
      let decimalPart = Math.round((amount - integerPart) * 100).toString().padStart(2, '0')
      
      let result = ''
      
      // 处理整数部分
      for (let i = 0; i < integerPart.length; i++) {
        const digit = parseInt(integerPart[i])
        const position = integerPart.length - i - 1
        
        if (digit !== 0) {
          if (i > 0 && parseInt(integerPart[i - 1]) === 0) {
            result += digits[0]
          }
          result += digits[digit] + units[position]
        }
      }
      
      result += '元'
      
      // 处理小数部分
      if (decimalPart === '00') {
        result += '整'
      } else {
        if (decimalPart[0] !== '0') {
          result += digits[parseInt(decimalPart[0])] + decimalUnits[0]
        }
        if (decimalPart[1] !== '0') {
          result += digits[parseInt(decimalPart[1])] + decimalUnits[1]
        }
      }
      
      return result
    },
    
    // 保存凭证
    async saveVoucher() {
      try {
        // 准备凭证数据
        // 验证凭证编号是否为空
        if (!this.voucherNumber) {
          this.$message({
            type: 'warning',
            message: '请输入凭证编号'
          })
          return false
        }
        
        // 准备凭证数据
        // 验证所有有金额的行都必须有科目
        const invalidRows = this.rows.filter(row => {
          const hasAmount = (row.debitAmount || 0) > 0 || (row.creditAmount || 0) > 0
          const hasSubject = row.subject && row.subject.trim() !== ''
          return hasAmount && !hasSubject
        })
        
        if (invalidRows.length > 0) {
          this.$message({
            type: 'error',
            message: '第' + (invalidRows[0].id || invalidRows[0].index + 1) + '行：有金额的行必须选择科目'
          })
          return false
        }
        
        // 准备凭证数据
        const voucherData = {
          id: this.editData ? this.editData.id : null,
          number: `记字第${this.voucherNumber}号`,
          voucherDate: this.value2 ? new Date(this.value2).toISOString() : new Date().toISOString(),
          preparerId: localStorage.getItem('userId') ? parseInt(localStorage.getItem('userId')) : 1,
          reviewerId: "",
          status: 1,
          description: this.rows[0].summary || '记账凭证',
          entries: this.rows
            .filter(row => {
              // 只保留有意义的行：有摘要或科目或金额
              return row.summary || row.subject || row.debitAmount > 0 || row.creditAmount > 0
            })
            .map(row => {
              // 从subject中提取纯数字代码
              const codeMatch = row.subject.match(/^\d+/)
              const code = codeMatch ? codeMatch[0] : ''
              
              // 确保code不为空
              if (!code) {
                console.error('无效的科目代码:', row.subject)
                return null
              }
              
              return {
                code: code,
                debit: row.debitAmount || 0,
                credit: row.creditAmount || 0,
                abstractInfo: row.summary || ''
              }
            })
            .filter(entry => entry !== null) // 过滤掉无效的条目
        }
        
        // 验证entries数组不为空
        if (voucherData.entries.length === 0) {
          this.$message({
            type: 'warning',
            message: '请至少填写一行有效的凭证数据'
          })
          return false
        }
        
        // 调用对应的接口：如果有editData则调用更新接口，否则调用创建接口
        const url = this.editData 
          ? 'http://localhost:8080/financial/voucher/update'
          : 'http://localhost:8080/financial/voucher/create'
        
        const response = await axios.post(
          url,
          voucherData
        )
        
        // 检查后端返回的具体结果
        if (response.status >= 200 && response.status < 300) {
          const resultMessage = response.data
          console.log('后端返回结果:', resultMessage)
          
          if (resultMessage && resultMessage.includes('成功')) {
            this.$message({
              type: 'success',
              message: resultMessage
            })
            
            return true
          } else {
            console.error('保存凭证失败:', resultMessage)
            this.$message({
              type: 'error',
              message: resultMessage || '保存凭证失败，请稍后重试'
            })
            
            return false
          }
        } else {
          console.error('保存凭证失败，HTTP状态码:', response.status)
          this.$message({
            type: 'error',
            message: '保存凭证失败，请稍后重试'
          })
          
          return false
        }
      } catch (error) {
        // 捕获并显示详细错误信息
        console.error('保存凭证失败:', error)
        
        let errorMessage = '保存凭证失败，请稍后重试'
        if (error.response) {
          // 后端返回了错误响应
          const { status, data } = error.response
          console.error('后端错误响应:', { status, data })
          
          // 将所有可能的错误来源转换为字符串
          let errorDetail = ''
          if (typeof data === 'string') {
            errorDetail = data
          } else if (data && typeof data === 'object') {
            // 尝试获取各种可能的错误信息字段
            errorDetail = JSON.stringify(data)
              + (data.message ? ` ${data.message}` : '')
              + (data.error ? ` ${data.error}` : '')
              + (data.exception ? ` ${data.exception}` : '')
          } else {
            errorDetail = JSON.stringify(data)
          }
          
          // 优先使用后端返回的具体错误信息
          if (data && data.message) {
            errorMessage = data.message
          } 
          // 如果后端返回的是字符串形式的错误信息
          else if (typeof data === 'string') {
            errorMessage = data
          }
          // 否则尝试识别常见错误类型
          else if (errorDetail.includes('Duplicate entry') || 
                   errorDetail.includes('for key') || 
                   errorDetail.includes('重复') || 
                   errorDetail.includes('duplicate') ||
                   errorDetail.includes('è®°å­—ç¬¬')) {
            errorMessage = '凭证编号重复，请使用其他编号'
          } else {
            errorMessage = `保存失败，状态码: ${status}`
          }
        } else if (error.request) {
          // 请求已发送但没有收到响应
          console.error('请求未收到响应:', error.request)
          errorMessage = '网络错误，未收到服务器响应'
        } else {
          // 请求配置错误
          console.error('请求配置错误:', error.message)
          errorMessage = `请求错误: ${error.message}`
        }
        
        this.$message({
          type: 'error',
          message: errorMessage
        })
        return false
      }
    },
    
    // 保存并新增
    async handleSaveAndNew() {
      const success = await this.saveVoucher()
      if (success) {
        // 重置表单
        this.resetForm()
      }
    },
    
    // 仅保存
    async handleSave() {
      await this.saveVoucher()
    },
    
    // 暂存
    async handleDraft() {
      // 暂存与保存逻辑类似，只是状态不同
      try {
        // 验证凭证编号是否为空
        if (!this.voucherNumber) {
          this.$message({
            type: 'warning',
            message: '请输入凭证编号'
          })
          return
        }
        
        // 验证所有有金额的行都必须有科目
        const invalidRows = this.rows.filter(row => {
          const hasAmount = (row.debitAmount || 0) > 0 || (row.creditAmount || 0) > 0
          const hasSubject = row.subject && row.subject.trim() !== ''
          return hasAmount && !hasSubject
        })
        
        if (invalidRows.length > 0) {
          this.$message({
            type: 'error',
            message: '第' + (invalidRows[0].id || invalidRows[0].index + 1) + '行：有金额的行必须选择科目'
          })
          return
        }
        
        const voucherData = {
          number: `记字第${this.voucherNumber}号`,
          voucherDate: this.value2 ? new Date(this.value2).toISOString() : new Date().toISOString(),
          preparerId: localStorage.getItem('userId') ? parseInt(localStorage.getItem('userId')) : 1,
          reviewerId: 1,
          status: 0, // 0表示草稿状态
          description: this.rows[0].summary || '记账凭证草稿',
          entries: this.rows
            .filter(row => {
              // 只保留有意义的行：有摘要或科目或金额
              return row.summary || row.subject || row.debitAmount > 0 || row.creditAmount > 0
            })
            .map(row => {
              // 从subject中提取纯数字代码
              const codeMatch = row.subject.match(/^\d+/)
              const code = codeMatch ? codeMatch[0] : ''
              
              // 确保code不为空
              if (!code) {
                console.error('无效的科目代码:', row.subject)
                return null
              }
              
              return {
                code: code,
                debit: row.debitAmount || 0,
                credit: row.creditAmount || 0,
                abstractInfo: row.summary || ''
              }
            })
            .filter(entry => entry !== null) // 过滤掉无效的条目
        }
        
        // 验证entries数组不为空
        if (voucherData.entries.length === 0) {
          this.$message({
            type: 'warning',
            message: '请至少填写一行有效的凭证数据'
          })
          return
        }
        
        // 使用create接口，通过status字段区分正式凭证和草稿
        const response = await axios.post(
          'http://localhost:8080/financial/voucher/create',
          voucherData
        )
        
        // 检查后端返回的具体结果
        if (response.status >= 200 && response.status < 300) {
          const resultMessage = response.data
          console.log('后端返回结果:', resultMessage)
          
          if (resultMessage && resultMessage.includes('成功')) {
            this.$message({
              type: 'success',
              message: resultMessage
            })
          } else {
            console.error('暂存凭证失败:', resultMessage)
            this.$message({
              type: 'error',
              message: resultMessage || '暂存凭证失败，请稍后重试'
            })
          }
        } else {
          console.error('暂存凭证失败，HTTP状态码:', response.status)
          this.$message({
            type: 'error',
            message: '暂存凭证失败，请稍后重试'
          })
        }
      } catch (error) {
        // 捕获并显示详细错误信息
        console.error('暂存凭证失败:', error)
        
        let errorMessage = '暂存凭证失败，请稍后重试'
        if (error.response) {
          // 后端返回了错误响应
          const { status, data } = error.response
          console.error('后端错误响应:', { status, data })
          
          // 将所有可能的错误来源转换为字符串
          let errorDetail = ''
          if (typeof data === 'string') {
            errorDetail = data
          } else if (data && typeof data === 'object') {
            // 尝试获取各种可能的错误信息字段
            errorDetail = JSON.stringify(data)
              + (data.message ? ` ${data.message}` : '')
              + (data.error ? ` ${data.error}` : '')
              + (data.exception ? ` ${data.exception}` : '')
          } else {
            errorDetail = JSON.stringify(data)
          }
          
          // 优先使用后端返回的具体错误信息
          if (data && data.message) {
            errorMessage = data.message
          } 
          // 如果后端返回的是字符串形式的错误信息
          else if (typeof data === 'string') {
            errorMessage = data
          }
          // 否则尝试识别常见错误类型
          else if (errorDetail.includes('Duplicate entry') || 
                   errorDetail.includes('for key') || 
                   errorDetail.includes('重复') || 
                   errorDetail.includes('duplicate') ||
                   errorDetail.includes('è®°å­—ç¬¬')) {
            errorMessage = '凭证编号重复，请使用其他编号'
          } else {
            errorMessage = `暂存失败，状态码: ${status}`
          }
        } else if (error.request) {
          // 请求已发送但没有收到响应
          console.error('请求未收到响应:', error.request)
          errorMessage = '网络错误，未收到服务器响应'
        } else {
          // 请求配置错误
          console.error('请求配置错误:', error.message)
          errorMessage = `请求错误: ${error.message}`
        }
        
        this.$message({
          type: 'error',
          message: errorMessage
        })
      }
    },
    
    // 自动保存草稿（页面切换时调用）
    async handleAutoSaveDraft() {
      // 自动保存草稿，不显示错误信息，只在成功时显示提示
      try {
        // 简化的草稿保存逻辑，不进行严格验证
        const voucherData = {
          number: this.voucherNumber ? `记字第${this.voucherNumber}号` : '草稿凭证',
          voucherDate: this.value2 ? new Date(this.value2).toISOString() : new Date().toISOString(),
          preparerId: localStorage.getItem('userId') ? parseInt(localStorage.getItem('userId')) : 1,
          reviewerId: 1,
          status: 0, // 0表示草稿状态
          description: this.rows[0].summary || '记账凭证草稿',
          entries: this.rows
            .filter(row => {
              // 只保留有意义的行：有摘要或科目或金额
              return row.summary || row.subject || row.debitAmount > 0 || row.creditAmount > 0
            })
            .map(row => {
              // 从subject中提取纯数字代码
              const codeMatch = row.subject.match(/^\d+/)
              const code = codeMatch ? codeMatch[0] : ''
              
              // 如果没有科目代码，跳过该行
              if (!code) {
                return null
              }
              
              return {
                code: code,
                debit: row.debitAmount || 0,
                credit: row.creditAmount || 0,
                abstractInfo: row.summary || ''
              }
            })
            .filter(entry => entry !== null) // 过滤掉无效的条目
        }
        
        // 如果没有有效条目，不保存草稿
        if (voucherData.entries.length === 0) {
          return
        }
        
        // 使用create接口，通过status字段区分正式凭证和草稿
        const response = await axios.post(
          'http://localhost:8080/financial/voucher/create',
          voucherData
        )
        
        // 检查后端返回的具体结果
        if (response.status >= 200 && response.status < 300) {
          const resultMessage = response.data
          console.log('自动保存草稿结果:', resultMessage)
          
          if (resultMessage && resultMessage.includes('成功')) {
            this.$message({
              type: 'success',
              message: '凭证已自动保存为草稿'
            })
          }
        }
      } catch (error) {
        // 自动保存草稿失败，不显示错误信息，只在控制台记录
        console.error('自动保存草稿失败:', error)
      }
    },
    
    // 重置表单
    resetForm() {
      this.voucherNumber = ''
      this.value2 = ''
      this.rows = [
        { id: 1, summary: '', subject: '', quantity: '', debitAmount: 0, creditAmount: 0 },
        { id: 2, summary: '', subject: '', quantity: '', debitAmount: 0, creditAmount: 0 },
        { id: 3, summary: '', subject: '', quantity: '', debitAmount: 0, creditAmount: 0 },
        { id: 4, summary: '', subject: '', quantity: '', debitAmount: 0, creditAmount: 0 },
        { id: 5, summary: '', subject: '', quantity: '', debitAmount: 0, creditAmount: 0 }
      ]
    },

    // 获取科目树数据
    async fetchAccountTreeData() {
      try {
        // 尝试从接口获取数据
        const response = await axios.get('http://localhost:8080/financial/account/list')
        this.accountTreeData = this.transformToTree(response.data)
      } catch (error) {
        console.error('获取科目数据失败:', error)
        // 如果接口调用失败，使用模拟数据
        this.accountTreeData = this.transformToTree(this.mockAccountData)
      }
    },
    
    // 将扁平数据转换为树状结构
    transformToTree(data, parentId = null) {
      return data
        .filter(item => item.parentId === parentId)
        .map(item => ({
          id: item.id,
          label: `${item.code} ${item.name}`,
          code: item.code,
          name: item.name,
          children: this.transformToTree(data, item.id)
        }))
    },
    
    // 打开科目树选择对话框
    openAccountTree(index) {
      this.selectedRowIndex = index
      this.fetchAccountTreeData()
      this.showAccountTree = true
    },
    
    // 选择科目
    handleAccountSelect(data) {
      if (this.selectedRowIndex !== -1) {
        this.rows[this.selectedRowIndex].subject = `${data.code} ${data.name}`
      }
      this.showAccountTree = false
    },
    
    // 取消选择
    cancelAccountSelect() {
      this.showAccountTree = false
    },
    
    // 取消选择科目
    clearAccountSelection() {
      if (this.selectedRowIndex !== -1) {
        this.rows[this.selectedRowIndex].subject = ''
      }
      this.showAccountTree = false
    },
    
    // 编辑摘要
    editSummary(index) {
      this.editingSummaryIndex = index
      this.tempSummary = this.rows[index].summary || ''
      
      // 计算浮框位置
      const cell = this.$refs.summaryCells[index]
      if (cell) {
        const rect = cell.getBoundingClientRect()
        const containerRect = document.querySelector('.voucher-container').getBoundingClientRect()
        this.popupLeft = rect.left - containerRect.left + 20
        this.popupTop = rect.top - containerRect.top + rect.height + 5
      }
      
      this.showSummaryPopup = true
      
      // 下一帧聚焦文本框
      this.$nextTick(() => {
        if (this.$refs.summaryTextarea) {
          this.$refs.summaryTextarea.focus()
        }
      })
    },
    
    // 完成摘要编辑
    finishEditingSummary() {
      if (this.editingSummaryIndex !== -1) {
        this.rows[this.editingSummaryIndex].summary = this.tempSummary
      }
      this.showSummaryPopup = false
      this.editingSummaryIndex = -1
    },
    
    // 获取截断后的摘要文本
    getTruncatedSummary(text) {
      if (!text) return '摘要'
      if (text.length <= 10) return text
      return text.substring(0, 10) + '...'
    },
    
    // 根据科目代码获取科目名称
    getAccountNameByCode(code) {
      if (!code) {
        return ''
      }
      
      // 先尝试从模拟数据中直接查找，避免树状结构查找的复杂性
      const directFind = this.mockAccountData.find(item => item.code === code)
      if (directFind) {
        return directFind.name
      }
      
      // 如果直接查找失败，再尝试递归查找树状结构
      const findAccount = (data) => {
        for (const item of data) {
          if (item.code === code) {
            return item.name
          }
          if (item.children && item.children.length > 0) {
            const found = findAccount(item.children)
            if (found) {
              return found
            }
          }
        }
        return ''
      }
      return findAccount(this.accountTreeData)
    },
    
    // 加载凭证数据到表单
    loadVoucherData(voucher) {
      this.voucherNumber = voucher.number ? voucher.number.replace(/[^0-9]/g, '') : ''
      this.value2 = voucher.voucherDate ? new Date(voucher.voucherDate) : ''
      
      // 清空现有行
      this.rows = []
      
      // 加载凭证条目
      if (voucher.entries && Array.isArray(voucher.entries)) {
        voucher.entries.forEach((entry, index) => {
          // 获取科目名称
          let accountName = ''
          let subjectValue = ''
          
          if (entry.code) {
            // 无论accountTreeData是否为空，都尝试获取科目名称
            accountName = this.getAccountNameByCode(entry.code)
            subjectValue = `${entry.code} ${accountName}`.trim()
          }
          
          this.rows.push({
            id: index + 1,
            summary: entry.abstractInfo || '',
            subject: subjectValue,
            quantity: '',
            debitAmount: entry.debit || 0,
            creditAmount: entry.credit || 0
          })
        })
      }
      
      // 确保至少有5行
      while (this.rows.length < 5) {
        this.rows.push({
          id: this.rows.length + 1,
          summary: '',
          subject: '',
          quantity: '',
          debitAmount: 0,
          creditAmount: 0
        })
      }
    }
  },
  
  mounted() {
    // 组件挂载时获取科目数据
    this.fetchAccountTreeData()
    
    // 点击外部关闭摘要浮框
    document.addEventListener('click', (e) => {
      if (this.showSummaryPopup) {
        const popup = document.querySelector('.summary-popup')
        const summaryCell = this.$refs.summaryCells[this.editingSummaryIndex]
        if (popup && !popup.contains(e.target) && summaryCell && !summaryCell.contains(e.target)) {
          this.finishEditingSummary()
        }
      }
    })
  }
}
</script>

<style scoped>
.voucher-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
  font-family: Arial, sans-serif;
  position: relative;
}

.voucher-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.voucher-header h2 {
  margin: 0;
  color: #333;
}

.voucher-actions {
  display: flex;
  gap: 10px;
}

.voucher-number-section {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
  padding: 10px;
  background-color: #f5f5f5;
  border-radius: 5px;
}

.voucher-number-input {
  display: flex;
  align-items: center;
  gap: 5px;
}

.voucher-number-input input {
  border: 1px solid #ddd;
  border-radius: 3px;
  padding: 5px;
}

.date-picker-container {
  display: flex;
  align-items: center;
  gap: 5px;
}

.arrow-buttons {
  display: flex;
  gap: 5px;
  margin-left: auto;
}

.arrow-btn {
  width: 30px;
  height: 30px;
  border: 1px solid #ddd;
  background-color: #fff;
  border-radius: 3px;
  cursor: pointer;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.arrow-btn:hover {
  background-color: #e6f7ff;
  border-color: #91d5ff;
}

.voucher-table {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 20px;
}

.voucher-table th,
.voucher-table td {
  border: 1px solid #ddd;
  padding: 8px;
  text-align: center;
}

.voucher-table th {
  background-color: #f5f5f5;
  font-weight: bold;
}

.header-row th {
  height: 40px;
}

.subheader-row th {
  height: 30px;
  font-size: 12px;
  font-weight: normal;
}

.amount-header {
  display: flex;
  justify-content: space-around;
}

.amount-header span {
  font-size: 12px;
}

.summary-input,
.quantity-input {
  width: 100%;
  border: none;
  padding: 5px;
  box-sizing: border-box;
  outline: none;
}

.digit-inputs {
  display: flex;
  justify-content: space-around;
}

.digit-input {
  width: 20px;
  height: 24px;
  border: 1px solid #ddd;
  text-align: center;
  padding: 0;
  font-size: 12px;
}

.total-digit {
  background-color: #f5f5f5;
  font-weight: bold;
}

.total-row {
  background-color: #f9f9f9;
}

.total-text-row td {
  padding: 10px;
  background-color: #f5f5f5;
}

.creator-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
}

.action-buttons {
  display: flex;
  gap: 10px;
}

.save-new-btn,
.save-btn,
.draft-btn {
  padding: 8px 16px;
  border: none;
  border-radius: 3px;
  cursor: pointer;
  font-size: 14px;
}

.save-new-btn {
  background-color: #1890ff;
  color: white;
}

.save-btn {
  background-color: #52c41a;
  color: white;
}

.draft-btn {
  background-color: #faad14;
  color: white;
}

.save-new-btn:hover,
.save-btn:hover,
.draft-btn:hover {
  opacity: 0.8;
}

/* 科目选择器样式 */
.subject-selector {
  position: relative;
  width: 100%;
}

.subject-input {
  width: 100%;
  border: 1px solid #ddd;
  padding: 5px 25px 5px 5px;
  box-sizing: border-box;
  background-color: #fff;
  cursor: pointer;
  outline: none;
}

.subject-input:hover {
  border-color: #91d5ff;
}

.dropdown-arrow {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 12px;
  color: #999;
  cursor: pointer;
  pointer-events: auto;
}

.dropdown-arrow:hover {
  color: #1890ff;
}

/* 摘要样式 */
.summary-cell {
  position: relative;
}

.summary-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
  padding: 5px;
  box-sizing: border-box;
  cursor: pointer;
  text-align: left;
}

.summary-wrapper:hover {
  background-color: #f5f7fa;
}

.summary-text {
  display: block;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  width: 100%;
  color: #333;
}

/* 摘要编辑浮框样式 */
.summary-popup {
  position: absolute;
  width: 300px;
  background: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  z-index: 1000;
  padding: 10px;
}

.popup-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-weight: bold;
  color: #303133;
}

.close-btn {
  background: none;
  border: none;
  font-size: 18px;
  color: #909399;
  cursor: pointer;
  padding: 0;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-btn:hover {
  color: #606266;
}

.summary-textarea {
  width: 100%;
  height: 100px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 8px;
  box-sizing: border-box;
  resize: vertical;
  font-family: inherit;
  font-size: 14px;
  margin-bottom: 10px;
}

.summary-textarea:focus {
  outline: none;
  border-color: #409eff;
}

.popup-footer {
  display: flex;
  justify-content: flex-end;
}

.confirm-btn {
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 6px 15px;
  cursor: pointer;
  font-size: 14px;
}

.confirm-btn:hover {
  background-color: #66b1ff;
}

/* 添加新的单个金额输入框样式 */
.single-amount-input {
  width: 100%;
  height: 32px;
  padding: 4px 8px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  text-align: right;
  font-size: 14px;
}

.single-amount-input:focus {
  outline: none;
  border-color: #409eff;
}

.total-amount {
  background-color: #f5f7fa;
  font-weight: bold;
}
</style>