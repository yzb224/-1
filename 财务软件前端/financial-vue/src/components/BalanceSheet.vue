<template>
  <div class="balance-sheet-container">
    <h2>资产负债表</h2>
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
          <h4>科目余额</h4>
          <pre>{{ JSON.stringify(debugAccountBalances, null, 2) }}</pre>
          <h4>错误信息</h4>
          <pre>{{ debugError || '无错误' }}</pre>
        </div>
      </el-collapse-item>
    </el-collapse>
    
    <div class="report-content">
      <div class="report-header">
        <div class="company-info">
          <h3>{{ companyName }}</h3>
          <p>资产负债表</p>
          <p>{{ reportDate }}</p>
        </div>
      </div>
      
      <div class="table-section">
        <h4>资产</h4>
        <el-table :data="assets" border style="width: 100%">
          <el-table-column prop="name" label="项目" width="300" />
          <el-table-column prop="value" label="期末余额" align="right" />
          <el-table-column prop="previousValue" label="期初余额" align="right" />
        </el-table>
        <div class="total-row">
          <span class="total-label">资产总计</span>
          <span class="total-value">{{ totalAssets }}</span>
          <span class="total-value">{{ totalPreviousAssets }}</span>
        </div>
      </div>
      
      <div class="table-section">
        <h4>负债和所有者权益</h4>
        <el-table :data="liabilitiesAndEquity" border style="width: 100%">
          <el-table-column prop="name" label="项目" width="300" />
          <el-table-column prop="value" label="期末余额" align="right" />
          <el-table-column prop="previousValue" label="期初余额" align="right" />
        </el-table>
        <div class="total-row">
          <span class="total-label">负债和所有者权益总计</span>
          <span class="total-value">{{ totalLiabilitiesAndEquity }}</span>
          <span class="total-value">{{ totalPreviousLiabilitiesAndEquity }}</span>
        </div>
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
  name: 'BalanceSheet',
  data() {
    return {
      dateRange: '',
      companyName: 'XX企业',
      reportDate: '',
      assets: [],
      liabilitiesAndEquity: [],
      totalAssets: 0,
      totalPreviousAssets: 0,
      totalLiabilitiesAndEquity: 0,
      totalPreviousLiabilitiesAndEquity: 0,
      // 调试相关数据
      showDebug: false,
      debugAccounts: [],
      debugVouchers: [],
      debugAccountBalances: {},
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
        
        // 计算科目余额
        const accountBalances = this.calculateAccountBalances(accounts, vouchers)
        
        // 保存调试数据
        this.debugAccountBalances = accountBalances
        
        // 构建资产负债表数据
        this.buildBalanceSheet(accountBalances)
        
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
        { code: '1001', name: '库存现金', type: '资产', total: 0, parentId: null, isDetail: true },
        { code: '1002', name: '银行存款', type: '资产', total: 0, parentId: null, isDetail: true },
        { code: '1122', name: '应收账款', type: '资产', total: 0, parentId: null, isDetail: true },
        { code: '1403', name: '原材料', type: '资产', total: 0, parentId: null, isDetail: true },
        { code: '1601', name: '固定资产', type: '资产', total: 0, parentId: null, isDetail: true },
        { code: '2001', name: '短期借款', type: '负债', total: 0, parentId: null, isDetail: true },
        { code: '2202', name: '应付账款', type: '负债', total: 0, parentId: null, isDetail: true },
        { code: '2211', name: '应付职工薪酬', type: '负债', total: 0, parentId: null, isDetail: true },
        { code: '4001', name: '实收资本', type: '所有者权益', total: 0, parentId: null, isDetail: true },
        { code: '4002', name: '资本公积', type: '所有者权益', total: 0, parentId: null, isDetail: true },
        { code: '4101', name: '盈余公积', type: '所有者权益', total: 0, parentId: null, isDetail: true },
        { code: '4103', name: '本年利润', type: '所有者权益', total: 0, parentId: null, isDetail: true }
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
            // 每月固定的业务
            { code: '1002', debit: 10000.00, credit: 0.00, abstractInfo: '本月销售收入' },
            { code: '6001', debit: 0.00, credit: 10000.00, abstractInfo: '主营业务收入' },
            // 购买原材料
            { code: '1403', debit: 6000.00, credit: 0.00, abstractInfo: '购买原材料' },
            { code: '2202', debit: 0.00, credit: 6000.00, abstractInfo: '应付账款' },
            // 支付工资
            { code: '2211', debit: 3000.00, credit: 0.00, abstractInfo: '应付职工薪酬' },
            { code: '1002', debit: 0.00, credit: 3000.00, abstractInfo: '银行存款' }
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
            // 每月固定的业务
            { code: '1002', debit: 8000.00, credit: 0.00, abstractInfo: '本月销售收入' },
            { code: '6001', debit: 0.00, credit: 8000.00, abstractInfo: '主营业务收入' },
            // 购买原材料
            { code: '1403', debit: 5000.00, credit: 0.00, abstractInfo: '购买原材料' },
            { code: '2202', debit: 0.00, credit: 5000.00, abstractInfo: '应付账款' },
            // 支付工资
            { code: '2211', debit: 2500.00, credit: 0.00, abstractInfo: '应付职工薪酬' },
            { code: '1002', debit: 0.00, credit: 2500.00, abstractInfo: '银行存款' }
          ]
        })
      }
      
      // 添加一些一次性业务凭证
      vouchers.push({
        number: `记账凭证${currentDate.getFullYear()}001`,
        voucherDate: new Date(currentDate.getFullYear(), 0, 5).toISOString(),
        entries: [
          { code: '1001', debit: 50000.00, credit: 0.00, abstractInfo: '实收资本投入' },
          { code: '4001', debit: 0.00, credit: 50000.00, abstractInfo: '实收资本' }
        ]
      })
      
      vouchers.push({
        number: `记账凭证${currentDate.getFullYear()}002`,
        voucherDate: new Date(currentDate.getFullYear(), 1, 10).toISOString(),
        entries: [
          { code: '1601', debit: 30000.00, credit: 0.00, abstractInfo: '购买办公设备' },
          { code: '2001', debit: 0.00, credit: 30000.00, abstractInfo: '短期借款' }
        ]
      })
      
      return vouchers
    },
    calculateAccountBalances(accounts, vouchers) {
      // 初始化科目余额
      const balances = {}
      // 创建科目映射，通过accountId关联科目代码
      const accountMap = new Map()
      accounts.forEach(account => {
        balances[account.code] = {
          name: account.name,
          type: account.type,
          // 期末余额：日期范围内的累计余额
          current: 0,
          // 期初余额：日期范围开始前的累计余额
          previous: 0
        }
        // 创建id到code的映射
        accountMap.set(account.id, account.code)
      })
      
      // 将日期范围转换为Date对象以便比较
      const endDate = new Date(this.dateRange[1])
      const startDate = new Date(this.dateRange[0])
      
      // 计算凭证金额，区分期初和期末余额
      vouchers.forEach(voucher => {
        const voucherDate = new Date(voucher.voucherDate)
        
        voucher.entries.forEach(entry => {
          try {
            // 获取科目代码，优先使用entry.code，否则通过accountId查找
            let accountCode = entry.code
            if (!accountCode && entry.accountId) {
              accountCode = accountMap.get(entry.accountId)
            }
            
            if (balances[accountCode]) {
              const amount = entry.debit - entry.credit
              
              // 期末余额：日期范围内的所有凭证金额
              if (voucherDate >= startDate && voucherDate <= endDate) {
                balances[accountCode].current += amount
              }
              
              // 期初余额：日期范围开始前的所有凭证金额
              if (voucherDate < startDate) {
                balances[accountCode].previous += amount
              }
            }
          } catch (error) {
            console.warn('处理凭证条目时出错:', error, entry)
          }
        })
      })
      
      return balances
    },
    buildBalanceSheet(accountBalances) {
      // 资产
      const assets = [
        { name: '货币资金', value: 0, previousValue: 0 },
        { name: '应收账款', value: 0, previousValue: 0 },
        { name: '存货', value: 0, previousValue: 0 },
        { name: '固定资产', value: 0, previousValue: 0 }
      ]
      
      // 负债
      const liabilities = [
        { name: '短期借款', value: 0, previousValue: 0 },
        { name: '应付账款', value: 0, previousValue: 0 },
        { name: '应付职工薪酬', value: 0, previousValue: 0 }
      ]
      
      // 所有者权益
      const equity = [
        { name: '实收资本', value: 0, previousValue: 0 },
        { name: '资本公积', value: 0, previousValue: 0 },
        { name: '盈余公积', value: 0, previousValue: 0 },
        { name: '未分配利润', value: 0, previousValue: 0 }
      ]
      
      // 根据科目代码和类型分类计算金额
      for (const code in accountBalances) {
        const balance = accountBalances[code]
        
        // 计算期初余额：日期范围开始前的累计余额
        let openingBalance = balance.previous
        // 计算期末余额：期初余额 + 本期发生额
        let closingBalance = openingBalance + balance.current
        
        // 根据科目类型处理金额方向
        // 资产类科目：借方余额为正
        // 负债和所有者权益类科目：贷方余额为正
        if (balance.type === '负债' || balance.type === '所有者权益') {
          openingBalance = -openingBalance
          closingBalance = -closingBalance
        }
        
        // 确保金额为正数
        openingBalance = Math.max(openingBalance, 0)
        closingBalance = Math.max(closingBalance, 0)
        
        // 根据科目代码分类计算金额
        if (code.startsWith('1001') || code.startsWith('1002')) {
          // 货币资金（库存现金+银行存款）
          assets[0].value += closingBalance
          assets[0].previousValue += openingBalance
        } else if (code.startsWith('1122')) {
          // 应收账款
          assets[1].value += closingBalance
          assets[1].previousValue += openingBalance
        } else if (code.startsWith('1403')) {
          // 存货（原材料）
          assets[2].value += closingBalance
          assets[2].previousValue += openingBalance
        } else if (code.startsWith('1601')) {
          // 固定资产
          assets[3].value += closingBalance
          assets[3].previousValue += openingBalance
        } else if (code.startsWith('2001')) {
          // 短期借款
          liabilities[0].value += closingBalance
          liabilities[0].previousValue += openingBalance
        } else if (code.startsWith('2202')) {
          // 应付账款
          liabilities[1].value += closingBalance
          liabilities[1].previousValue += openingBalance
        } else if (code.startsWith('2211')) {
          // 应付职工薪酬
          liabilities[2].value += closingBalance
          liabilities[2].previousValue += openingBalance
        } else if (code.startsWith('4001')) {
          // 实收资本
          equity[0].value += closingBalance
          equity[0].previousValue += openingBalance
        } else if (code.startsWith('4002')) {
          // 资本公积
          equity[1].value += closingBalance
          equity[1].previousValue += openingBalance
        } else if (code.startsWith('4101')) {
          // 盈余公积
          equity[2].value += closingBalance
          equity[2].previousValue += openingBalance
        } else if (code.startsWith('4103')) {
          // 本年利润
          equity[3].value += closingBalance
          equity[3].previousValue += openingBalance
        }
      }
      
      this.assets = assets
      this.liabilitiesAndEquity = [...liabilities, ...equity]
      
      // 计算总计
      this.totalAssets = assets.reduce((sum, item) => sum + item.value, 0)
      this.totalPreviousAssets = assets.reduce((sum, item) => sum + item.previousValue, 0)
      this.totalLiabilitiesAndEquity = this.liabilitiesAndEquity.reduce((sum, item) => sum + item.value, 0)
      this.totalPreviousLiabilitiesAndEquity = this.liabilitiesAndEquity.reduce((sum, item) => sum + item.previousValue, 0)
    }
  }
}
</script>

<style scoped>
.balance-sheet-container {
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

.table-section h4 {
  background-color: #f5f7fa;
  padding: 10px;
  margin-bottom: 10px;
  color: #606266;
  font-weight: bold;
}

.total-row {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  padding: 10px;
  background-color: #f5f7fa;
  font-weight: bold;
  margin-top: -1px;
}

.total-label {
  width: 300px;
  text-align: left;
}

.total-value {
  width: 180px;
  text-align: right;
  margin-left: 10px;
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