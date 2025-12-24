<template>
  <div class="income-statement-container">
    <h2>利润表</h2>
    <div class="date-range">
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        format="YYYY-MM-DD"
        @change="handleDateChange"
      />
      <el-button type="primary" @click="generateReport">生成报表</el-button>
      <el-button type="info" @click="toggleDebugInfo">{{ showDebug ? '隐藏调试信息' : '显示调试信息' }}</el-button>
    </div>
    
    <!-- 调试信息 -->
    <el-collapse v-if="showDebug" style="margin-bottom: 20px;">
      <el-collapse-item title="调试信息">
        <div class="debug-info">
          <h4>科目数据</h4>
          <pre>{{ JSON.stringify(debugAccounts, null, 2) }}</pre>
          <h4>凭证数据</h4>
          <pre>{{ JSON.stringify(debugVouchers, null, 2) }}</pre>
          <h4>科目发生额</h4>
          <pre>{{ JSON.stringify(debugAccountAmounts, null, 2) }}</pre>
          <h4>错误信息</h4>
          <pre>{{ debugError || '无错误' }}</pre>
        </div>
      </el-collapse-item>
    </el-collapse>
    
    <div class="report-content">
      <div class="report-header">
        <div class="company-info">
          <h3>{{ companyName }}</h3>
          <p>利润表</p>
          <p>{{ reportDate }}</p>
        </div>
      </div>
      
      <div class="table-section">
        <el-table :data="incomeStatementData" border style="width: 100%">
          <el-table-column prop="name" label="项目" width="300" />
          <el-table-column prop="currentValue" label="本期金额" align="right" />
          <el-table-column prop="previousValue" label="上期金额" align="right" />
        </el-table>
      </div>
      
      <div class="report-footer">
        <div class="signature">
          <p>单位负责人：__________</p>
          <p>财务负责人：__________</p>
          <p>制表人：__________</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'IncomeStatement',
  data() {
    return {
      dateRange: '',
      companyName: 'XX企业',
      reportDate: '',
      incomeStatementData: [],
      // 调试相关数据
      showDebug: false,
      debugAccounts: [],
      debugVouchers: [],
      debugAccountAmounts: {},
      debugError: null
    }
  },
  methods: {
    toggleDebugInfo() {
      this.showDebug = !this.showDebug
    },
    handleDateChange() {
      if (this.dateRange) {
        this.reportDate = `${this.dateRange[0]} 至 ${this.dateRange[1]}`
      }
    },
    async generateReport() {
      if (!this.dateRange) {
        this.$message.warning('请选择日期范围')
        return
      }
      
      // 重置调试数据
      this.debugError = null
      
      try {
        // 尝试获取真实数据
        let accounts = []
        let vouchers = []
        
        try {
          // 获取科目列表
          const accountsResponse = await this.$http.get('/account/list')
          accounts = accountsResponse.data || []
          
          // 获取凭证列表
          const vouchersResponse = await this.$http.get('/voucher/list')
          vouchers = vouchersResponse.data || []
        } catch (apiError) {
          this.debugError = `API请求失败: ${apiError.message}`
          console.warn('获取真实数据失败，使用模拟数据:', apiError)
          // 使用模拟数据
          accounts = this.getMockAccounts()
          vouchers = this.getMockVouchers()
        }
        
        // 保存调试数据
        this.debugAccounts = accounts
        this.debugVouchers = vouchers
        
        // 验证数据完整性
        if (!Array.isArray(accounts) || accounts.length === 0) {
          throw new Error('没有获取到有效科目数据')
        }
        
        if (!Array.isArray(vouchers) || vouchers.length === 0) {
          throw new Error('没有获取到有效凭证数据')
        }
        
        // 确保凭证有entries字段
        vouchers = vouchers.map(voucher => ({
          ...voucher,
          entries: voucher.entries || []
        }))
        
        // 计算科目发生额
        const accountAmounts = this.calculateAccountAmounts(accounts, vouchers)
        
        // 保存调试数据
        this.debugAccountAmounts = accountAmounts
        
        // 构建利润表数据
        this.buildIncomeStatement(accountAmounts)
        
        this.$message.success('报表生成成功')
      } catch (error) {
        this.debugError = {
          message: error.message,
          stack: error.stack,
          timestamp: new Date().toLocaleString()
        }
        console.error('生成报表失败:', error)
        // 显示详细错误信息
        this.$message.error({
          message: '生成报表失败',
          detail: `错误原因: ${error.message}\n请点击"显示调试信息"查看详细数据和错误堆栈`,
          duration: 5000
        })
        // 自动显示调试信息
        this.showDebug = true
      }
    },
    getMockAccounts() {
      // 模拟科目数据
      return [
        { code: '6001', name: '主营业务收入', type: '收入', total: 0, parentId: null, isDetail: true },
        { code: '6051', name: '其他业务收入', type: '收入', total: 0, parentId: null, isDetail: true },
        { code: '6401', name: '主营业务成本', type: '成本', total: 0, parentId: null, isDetail: true },
        { code: '6402', name: '其他业务成本', type: '成本', total: 0, parentId: null, isDetail: true },
        { code: '6403', name: '税金及附加', type: '费用', total: 0, parentId: null, isDetail: true },
        { code: '6601', name: '销售费用', type: '费用', total: 0, parentId: null, isDetail: true },
        { code: '6602', name: '管理费用', type: '费用', total: 0, parentId: null, isDetail: true },
        { code: '6603', name: '财务费用', type: '费用', total: 0, parentId: null, isDetail: true }
      ]
    },
    getMockVouchers() {
      // 获取当前日期，生成最近12个月的模拟凭证
      const currentDate = new Date()
      const vouchers = []
      
      // 生成今年的凭证
      for (let i = 0; i < 12; i++) {
        const voucherDate = new Date(currentDate.getFullYear(), i, 15)
        
        vouchers.push({
          number: `记账凭证${currentDate.getFullYear()}${(i + 1).toString().padStart(2, '0')}`,
          voucherDate: voucherDate.toISOString(),
          entries: [
            // 主营业务收入
            { code: '6001', debit: 0.00, credit: 50000.00, abstractInfo: '本月主营业务收入' },
            { code: '1002', debit: 50000.00, credit: 0.00, abstractInfo: '银行存款' },
            // 其他业务收入
            { code: '6051', debit: 0.00, credit: 8000.00, abstractInfo: '本月其他业务收入' },
            { code: '1002', debit: 8000.00, credit: 0.00, abstractInfo: '银行存款' },
            // 主营业务成本
            { code: '6401', debit: 25000.00, credit: 0.00, abstractInfo: '本月主营业务成本' },
            { code: '1403', debit: 0.00, credit: 25000.00, abstractInfo: '库存商品' },
            // 其他业务成本
            { code: '6402', debit: 4000.00, credit: 0.00, abstractInfo: '本月其他业务成本' },
            { code: '1403', debit: 0.00, credit: 4000.00, abstractInfo: '原材料' },
            // 税金及附加
            { code: '6403', debit: 3000.00, credit: 0.00, abstractInfo: '本月税金及附加' },
            { code: '2221', debit: 0.00, credit: 3000.00, abstractInfo: '应交税费' },
            // 销售费用
            { code: '6601', debit: 6000.00, credit: 0.00, abstractInfo: '本月销售费用' },
            { code: '1002', debit: 0.00, credit: 6000.00, abstractInfo: '银行存款' },
            // 管理费用
            { code: '6602', debit: 9000.00, credit: 0.00, abstractInfo: '本月管理费用' },
            { code: '1002', debit: 0.00, credit: 9000.00, abstractInfo: '银行存款' },
            // 财务费用
            { code: '6603', debit: 1000.00, credit: 0.00, abstractInfo: '本月财务费用' },
            { code: '1002', debit: 0.00, credit: 1000.00, abstractInfo: '银行存款' }
          ]
        })
      }
      
      // 生成去年同期的凭证
      for (let i = 0; i < 12; i++) {
        const voucherDate = new Date(currentDate.getFullYear() - 1, i, 15)
        
        vouchers.push({
          number: `记账凭证${currentDate.getFullYear() - 1}${(i + 1).toString().padStart(2, '0')}`,
          voucherDate: voucherDate.toISOString(),
          entries: [
            // 主营业务收入
            { code: '6001', debit: 0.00, credit: 45000.00, abstractInfo: '本月主营业务收入' },
            { code: '1002', debit: 45000.00, credit: 0.00, abstractInfo: '银行存款' },
            // 其他业务收入
            { code: '6051', debit: 0.00, credit: 7000.00, abstractInfo: '本月其他业务收入' },
            { code: '1002', debit: 7000.00, credit: 0.00, abstractInfo: '银行存款' },
            // 主营业务成本
            { code: '6401', debit: 22000.00, credit: 0.00, abstractInfo: '本月主营业务成本' },
            { code: '1403', debit: 0.00, credit: 22000.00, abstractInfo: '库存商品' },
            // 其他业务成本
            { code: '6402', debit: 3500.00, credit: 0.00, abstractInfo: '本月其他业务成本' },
            { code: '1403', debit: 0.00, credit: 3500.00, abstractInfo: '原材料' },
            // 税金及附加
            { code: '6403', debit: 2800.00, credit: 0.00, abstractInfo: '本月税金及附加' },
            { code: '2221', debit: 0.00, credit: 2800.00, abstractInfo: '应交税费' },
            // 销售费用
            { code: '6601', debit: 5500.00, credit: 0.00, abstractInfo: '本月销售费用' },
            { code: '1002', debit: 0.00, credit: 5500.00, abstractInfo: '银行存款' },
            // 管理费用
            { code: '6602', debit: 8000.00, credit: 0.00, abstractInfo: '本月管理费用' },
            { code: '1002', debit: 0.00, credit: 8000.00, abstractInfo: '银行存款' },
            // 财务费用
            { code: '6603', debit: 900.00, credit: 0.00, abstractInfo: '本月财务费用' },
            { code: '1002', debit: 0.00, credit: 900.00, abstractInfo: '银行存款' }
          ]
        })
      }
      
      return vouchers
    },
    calculateAccountAmounts(accounts, vouchers) {
      // 初始化科目发生额
      const amounts = {}
      // 创建科目映射，通过accountId关联科目代码
      const accountMap = new Map()
      accounts.forEach(account => {
        amounts[account.code] = {
          name: account.name,
          type: account.type,
          current: 0,
          previous: 0
        }
        // 创建id到code的映射
        accountMap.set(account.id, account.code)
      })
      
      // 将日期范围转换为Date对象以便比较
      const startDate = new Date(this.dateRange[0])
      const endDate = new Date(this.dateRange[1])
      
      // 计算上一年同期的日期范围
      const previousStartDate = new Date(startDate)
      previousStartDate.setFullYear(previousStartDate.getFullYear() - 1)
      const previousEndDate = new Date(endDate)
      previousEndDate.setFullYear(previousEndDate.getFullYear() - 1)
      
      // 计算凭证金额（考虑科目类型和日期范围）
      vouchers.forEach(voucher => {
        const voucherDate = new Date(voucher.voucherDate)
        
        voucher.entries.forEach(entry => {
          try {
            // 获取科目代码，优先使用entry.code，否则通过accountId查找
            let accountCode = entry.code
            if (!accountCode && entry.accountId) {
              accountCode = accountMap.get(entry.accountId)
            }
            
            if (amounts[accountCode]) {
              const account = amounts[accountCode]
              let amount = entry.debit - entry.credit
              
              // 根据科目类型调整金额方向
              // 收入类科目：贷方增加，借方减少
              // 费用类科目：借方增加，贷方减少
              if (account.type === '收入') {
                amount = -amount // 收入类科目反转金额
              }
              
              // 根据凭证日期判断是本期还是上期
              if (voucherDate >= startDate && voucherDate <= endDate) {
                account.current += amount
              } else if (voucherDate >= previousStartDate && voucherDate <= previousEndDate) {
                account.previous += amount
              }
            }
          } catch (error) {
            console.warn('处理凭证条目时出错:', error, entry)
          }
        })
      })
      
      return amounts
    },
    buildIncomeStatement(accountAmounts) {
      // 营业收入
      const operatingRevenue = this.calculateCategoryAmount(accountAmounts, ['6001', '6051'])
      
      // 营业成本
      const operatingCost = this.calculateCategoryAmount(accountAmounts, ['6401', '6402'])
      
      // 税金及附加
      const taxesAndSurcharges = this.calculateCategoryAmount(accountAmounts, ['6403'])
      
      // 销售费用
      const sellingExpenses = this.calculateCategoryAmount(accountAmounts, ['6601'])
      
      // 管理费用
      const managementExpenses = this.calculateCategoryAmount(accountAmounts, ['6602'])
      
      // 财务费用
      const financialExpenses = this.calculateCategoryAmount(accountAmounts, ['6603'])
      
      // 营业利润
      const operatingProfit = operatingRevenue - operatingCost - taxesAndSurcharges - sellingExpenses - managementExpenses - financialExpenses
      
      // 利润总额
      const totalProfit = operatingProfit
      
      // 净利润
      const netProfit = totalProfit
      
      // 构建利润表数据
      this.incomeStatementData = [
        { name: '一、营业收入', currentValue: operatingRevenue, previousValue: 0 },
        { name: '减：营业成本', currentValue: operatingCost, previousValue: 0 },
        { name: '税金及附加', currentValue: taxesAndSurcharges, previousValue: 0 },
        { name: '销售费用', currentValue: sellingExpenses, previousValue: 0 },
        { name: '管理费用', currentValue: managementExpenses, previousValue: 0 },
        { name: '财务费用', currentValue: financialExpenses, previousValue: 0 },
        { name: '资产减值损失', currentValue: 0, previousValue: 0 },
        { name: '加：公允价值变动收益', currentValue: 0, previousValue: 0 },
        { name: '投资收益', currentValue: 0, previousValue: 0 },
        { name: '二、营业利润', currentValue: operatingProfit, previousValue: 0 },
        { name: '加：营业外收入', currentValue: 0, previousValue: 0 },
        { name: '减：营业外支出', currentValue: 0, previousValue: 0 },
        { name: '三、利润总额', currentValue: totalProfit, previousValue: 0 },
        { name: '减：所得税费用', currentValue: 0, previousValue: 0 },
        { name: '四、净利润', currentValue: netProfit, previousValue: 0 },
        { name: '五、其他综合收益的税后净额', currentValue: 0, previousValue: 0 },
        { name: '六、综合收益总额', currentValue: netProfit, previousValue: 0 },
        { name: '七、每股收益', currentValue: 0, previousValue: 0 }
      ]
    },
    calculateCategoryAmount(accountAmounts, categoryCodes) {
      let total = 0
      for (const code in accountAmounts) {
        if (categoryCodes.some(prefix => code.startsWith(prefix))) {
          total += Math.abs(accountAmounts[code].current) // 取绝对值，确保金额为正
        }
      }
      return total
    }
  }
}
</script>

<style scoped>
.income-statement-container {
  padding: 20px;
  background-color: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

h2 {
  text-align: center;
  margin-bottom: 20px;
  color: #333;
}

.date-range {
  margin-bottom: 20px;
  display: flex;
  justify-content: center;
  gap: 10px;
}

.report-content {
  margin-top: 30px;
}

.report-header {
  text-align: center;
  margin-bottom: 30px;
}

.company-info h3 {
  margin-bottom: 10px;
  color: #333;
}

.table-section {
  margin-bottom: 30px;
}

.report-footer {
  margin-top: 50px;
  text-align: right;
}

.signature {
  display: flex;
  justify-content: space-around;
  width: 60%;
  margin-left: auto;
}

.signature p {
  margin: 5px 0;
}
</style>