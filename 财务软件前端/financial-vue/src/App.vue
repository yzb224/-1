<template>
  <div class="financial-software">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="header-left">
        <span class="current-period">{{ currentPeriod }}</span>
      </div>
      <div class="header-right">
        <div v-if="!isLoggedIn" class="user-info">
          <el-button type="primary" @click="handleShowLogin">登录 / 注册</el-button>
        </div>
        <div v-else class="user-info">
          <el-dropdown trigger="click">
            <div class="user-profile">
              <img :src="userAvatar" alt="用户头像" class="user-avatar" />
              <span>{{ realname }}</span>
              <span class="dropdown-trigger">▼</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleModifyInfo">修改信息</el-dropdown-item>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
        
        <!-- 用户信息对话框 -->
        <el-dialog
          v-model="showUserInfoDialog"
          title="修改用户信息"
          width="500px"
        >
          <el-form label-width="100px">
            <el-form-item label="用户ID">
              <el-input v-model="userInfoForm.id" placeholder="用户ID" disabled />
            </el-form-item>
            <el-form-item label="真实姓名">
              <el-input v-model="userInfoForm.realname" placeholder="请输入真实姓名" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="userInfoForm.phoneNumber" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="职位ID">
              <el-input v-model.number="userInfoForm.jobId" type="number" placeholder="请输入职位ID" />
            </el-form-item>
            <el-form-item label="权限ID">
              <el-input v-model.number="userInfoForm.permissionId" type="number" placeholder="请输入权限ID" />
            </el-form-item>
          </el-form>
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="showUserInfoDialog = false">取消</el-button>
              <el-button type="primary" @click="handleUpdateUserInfo">修改</el-button>
              <el-button type="info" @click="showUserInfoDialog = false; showPasswordDialog = true">修改密码</el-button>
            </span>
          </template>
        </el-dialog>
        
        <!-- 密码修改对话框 -->
        <el-dialog
          v-model="showPasswordDialog"
          title="修改密码"
          width="400px"
        >
          <el-form label-width="100px">
            <el-form-item label="用户ID">
              <el-input v-model="passwordForm.id" placeholder="用户ID" disabled />
            </el-form-item>
            <el-form-item label="旧密码">
              <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入旧密码" />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" />
            </el-form-item>
          </el-form>
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="showPasswordDialog = false">取消</el-button>
              <el-button type="primary" @click="handleUpdatePassword">确认修改</el-button>
            </span>
          </template>
        </el-dialog>
      </div>
    </header>

    <!-- 主要内容区域 -->
    <main class="main-content">
      <!-- 左侧导航栏 - 使用Element Plus组件 -->
      <div class="side-nav">

        <el-tabs :tab-position="tabPosition" style="height: 100%;">
          <el-tab-pane label="凭证">
            <div class="tab-content">
              <div class="tab-item" :class="{ active: currentPage === 'voucher' }" @click="showVoucherContent">录凭证</div>
              <div class="tab-item" :class="{ active: currentPage === 'voucherQuery' }" @click="showVoucherQueryContent">查凭证</div>
              <div class="tab-item" :class="{ active: currentPage === 'summary' }" @click="redirectTo('summary')">审凭证</div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="报表">
            <div class="tab-content">
              <div class="tab-item" :class="{ active: currentPage === 'balanceSheet' }" @click="redirectTo('balanceSheet')">资产负债表</div>
              <div class="tab-item" :class="{ active: currentPage === 'incomeStatement' }" @click="redirectTo('incomeStatement')">利润表</div>
              <div class="tab-item" :class="{ active: currentPage === 'cashFlowStatement' }" @click="redirectTo('cashFlowStatement')">现金流量表</div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="发票">
            <div class="tab-content">
              <div class="tab-item" :class="{ active: currentPage === 'invoice' }" @click="redirectTo('invoice')">发票管理</div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="设置">
            <div class="tab-content">
              <div class="tab-item" :class="{ active: currentPage === 'permission' }" @click="redirectTo('permission')">权限管理</div>
              <div class="tab-item" :class="{ active: currentPage === 'userPermission' }" @click="redirectTo('userPermission')">用户权限管理</div>
              <div class="tab-item" :class="{ active: currentPage === 'account' }" @click="redirectTo('account')">科目管理</div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="进销存">
            <div class="tab-content">
              <div class="tab-item" :class="{ active: currentPage === 'supplier' }" @click="redirectTo('supplier')">供应商管理</div>
              <div class="tab-item" :class="{ active: currentPage === 'customer' }" @click="redirectTo('customer')">客户管理</div>
              <div class="tab-item" :class="{ active: currentPage === 'project' }" @click="redirectTo('project')">项目管理</div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>

      <!-- 右侧内容区域 -->
      <div class="content-area">
        <!-- 显示当前选择的页面内容 -->
        <!-- 简化页面显示逻辑，先判断currentPage -->
        <Voucher v-if="currentPage === 'voucher'" :edit-data="editVoucherData" />
        <VoucherQuery v-else-if="currentPage === 'voucherQuery'" :mode="'query'" @edit-voucher="editVoucher" />
        <VoucherQuery v-else-if="currentPage === 'summary'" :mode="'approve'" @edit-voucher="editVoucher" />
        <Invoice v-else-if="currentPage === 'invoice'" />
        <Supplier v-else-if="currentPage === 'supplier'" />
        <Customer v-else-if="currentPage === 'customer'" />
        <Project v-else-if="currentPage === 'project'" />
        <Permission v-else-if="currentPage === 'permission'" />
        <UserPermission v-else-if="currentPage === 'userPermission'" />
        <Account v-else-if="currentPage === 'account'" />
        <BalanceSheet v-else-if="currentPage === 'balanceSheet'" />
        <IncomeStatement v-else-if="currentPage === 'incomeStatement'" />
        <CashFlowStatement v-else-if="currentPage === 'cashFlowStatement'" />
        <!-- 未选择页面时显示欢迎信息 -->
        <div v-else-if="currentPage === ''" class="page-content">
          <h3>欢迎使用财务软件</h3>
          <p>请选择左侧功能菜单进行操作</p>
        </div>
        <div v-else-if="currentPage === 'search'" class="page-content">
          <h3>查凭证</h3>
          <p>凭证查询功能正在开发中...</p>
        </div>

        <div v-else class="page-content">
          <p>请从左侧菜单选择功能</p>
        </div>
      </div>
    </main>
    
    <!-- 登录注册对话框 -->
    <LoginRegister 
      v-model:visible="showLoginDialog"
      @login-success="handleLoginSuccess"
    />
  </div>
</template>

<script>
import { ref, provide } from 'vue'
import { ElTabs, ElTabPane, ElDropdown, ElDropdownMenu, ElDropdownItem, ElDialog, ElForm, ElFormItem, ElInput, ElButton, ElMessage } from 'element-plus'
import Voucher from './components/Voucher.vue'
import VoucherQuery from './components/VoucherQuery.vue'
import LoginRegister from './components/LoginRegister.vue'
import Invoice from './components/Invoice.vue'
import Supplier from './components/Supplier.vue'
import Customer from './components/Customer.vue'
import Project from './components/Project.vue'
import Permission from './components/Permission.vue'
import UserPermission from './components/UserPermission.vue'
import Account from './components/Account.vue'
import BalanceSheet from './components/BalanceSheet.vue'
import IncomeStatement from './components/IncomeStatement.vue'
import CashFlowStatement from './components/CashFlowStatement.vue'

export default {
  name: 'App',
  components: {
    ElTabs,
    ElTabPane,
    ElDropdown,
    ElDropdownMenu,
    ElDropdownItem,
    ElDialog,
    ElForm,
    ElFormItem,
    ElInput,
    ElButton,
    Voucher,
    VoucherQuery,
    LoginRegister,
    Invoice,
    Supplier,
    Customer,
    Project,
    Permission,
    UserPermission,
    Account,
    BalanceSheet,
    IncomeStatement,
    CashFlowStatement
  },
  setup() {
    // 当前显示的页面，初始为空
    const currentPage = ref('')
    // 存储用户上次尝试访问的页面
    const lastAttemptedPage = ref('')
    // 存储编辑凭证的数据
    const editVoucherData = ref(null)

    // 账期、用户名称和头像变量
    const currentPeriod = ref('2023年第11期')
    const realname = ref('体验用户')
    const userAvatar = ref('https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png') // 默认头像URL
    
    // 提供currentPage给子组件
    provide('currentPage', currentPage)
    
    // 登录状态
    const isLoggedIn = ref(false)
    const showLoginDialog = ref(false)
    const showUserInfoDialog = ref(false)
    const showPasswordDialog = ref(false)
    
    // 用户信息表单
    const userInfoForm = ref({
      id: '',
      realname: '',
      phoneNumber: '',
      jobId: 1,
      permissionId: 1
    })
    
    // 密码修改表单
    const passwordForm = ref({
      id: '',
      oldPassword: '',
      newPassword: ''
    })

    // 导航栏标签位置
    const tabPosition = ref('left')

    // 重定向方法
    const redirectTo = (page) => {
      console.log(`重定向到页面: ${page}`)
      // 检查是否登录
      if (!isLoggedIn.value) {
        ElMessage.warning('请先登录')
        lastAttemptedPage.value = page
        showLoginDialog.value = true
        return
      }
      currentPage.value = page
    }

    // 显示记账凭证内容
    const showVoucherContent = () => {
      console.log('显示记账凭证内容')
      // 检查是否登录
      if (!isLoggedIn.value) {
        ElMessage.warning('请先登录')
        lastAttemptedPage.value = 'voucher'
        showLoginDialog.value = true
        return
      }
      currentPage.value = 'voucher'
    }

    // 编辑凭证
    const editVoucher = (voucherData) => {
      console.log('编辑凭证:', voucherData)
      editVoucherData.value = voucherData
      currentPage.value = 'voucher'
    }

    // 显示查凭证内容
    const showVoucherQueryContent = () => {
      console.log('显示查凭证内容')
      // 检查是否登录
      if (!isLoggedIn.value) {
        ElMessage.warning('请先登录')
        lastAttemptedPage.value = 'voucherQuery'
        showLoginDialog.value = true
        return
      }
      currentPage.value = 'voucherQuery'
    }
    
    // 显示登录对话框
    const handleShowLogin = () => {
      showLoginDialog.value = true
    }
    
    // 处理登录成功
    const handleLoginSuccess = (userInfo) => {
      // 存储用户信息到localStorage作为token
      localStorage.setItem('token', JSON.stringify(userInfo))
      
      // 设置登录状态
      isLoggedIn.value = true
      realname.value = userInfo.realName || userInfo.realname || '用户'
      userAvatar.value = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
      
      // 将用户ID存储到localStorage
      if (userInfo.id) {
        localStorage.setItem('userId', userInfo.id.toString())
      }
      
      // 初始化用户信息表单
      userInfoForm.value = {
        id: userInfo.id || 1, // 默认ID为1
        realname: userInfo.realName || userInfo.realname || '测试用户',
        phoneNumber: userInfo.phoneNumber || '13800138000',
        jobId: userInfo.jobId || userInfo.jobid || 1,
        permissionId: userInfo.permissionId || 1
      }
      // 初始化密码表单的用户ID
      passwordForm.value.id = userInfo.id || 1
      
      // 登录成功后，无论是否有尝试过的页面，都设置默认页面
      // 优先使用lastAttemptedPage，如果没有则设置为voucher
      currentPage.value = lastAttemptedPage.value || 'voucher'
      lastAttemptedPage.value = ''
    }
    
    // 移除监听，简化逻辑
    // 直接在handleLoginSuccess中处理页面跳转

    // 修改用户信息相关方法
    const handleModifyInfo = () => {
      // 在打开对话框时，确保密码表单中的用户ID与当前用户信息一致
      passwordForm.value.id = userInfoForm.value.id
      showUserInfoDialog.value = true
    }

    const handleUpdateUserInfo = () => {
      // 更新用户信息
      fetch('/api/financial/user/update', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(userInfoForm.value)
      })
      .then(response => response.text())
      .then(message => {
        console.log('更新结果:', message)
        // 显示成功消息
        alert(message)
        // 如果更新成功
        if (message === 'User information updated successfully') {
          showUserInfoDialog.value = false
        }
      })
      .catch(error => {
        console.error('更新失败:', error)
        alert('更新失败，请稍后重试')
      })
    }
    
    const handleUpdatePassword = () => {
      // 更新密码
      // 构建查询参数
      const params = new URLSearchParams()
      params.append('id', passwordForm.value.id)
      params.append('oldPassword', passwordForm.value.oldPassword)
      params.append('newPassword', passwordForm.value.newPassword)
      
      fetch(`/api/financial/user/updatePassword?${params.toString()}`, {
        method: 'GET'
      })
      .then(response => response.text())
      .then(message => {
        console.log('密码更新结果:', message)
        // 显示结果消息
        alert(message)
        // 如果更新成功
        if (message === 'Password updated successfully') {
          // 清空表单
          passwordForm.value = {
            id: passwordForm.value.id,
            oldPassword: '',
            newPassword: ''
          }
          showPasswordDialog.value = false
        }
      })
      .catch(error => {
        console.error('密码更新失败:', error)
        alert('密码更新失败，请稍后重试')
      })
    }
    
    // 退出登录
    const handleLogout = () => {
      isLoggedIn.value = false
      realname.value = '体验用户'
      userAvatar.value = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
      // 清空用户信息表单
      userInfoForm.value = {
        id: '',
        realname: '',
        phoneNumber: '',
        jobId: '',
        permissionId: ''
      }
      // 清空密码表单
      passwordForm.value = {
        id: '',
        oldPassword: '',
        newPassword: ''
      }
    }
    
    return {
      currentPage,
      currentPeriod,
      realname,
      userAvatar,
      tabPosition,
      redirectTo,
      showVoucherContent,
      showVoucherQueryContent,
      editVoucher,
      editVoucherData,
      isLoggedIn,
      showLoginDialog,
      showUserInfoDialog,
      showPasswordDialog,
      userInfoForm,
      passwordForm,
      handleShowLogin,
      handleLoginSuccess,
      handleLogout,
      handleModifyInfo,
      handleUpdateUserInfo,
      handleUpdatePassword
    }
  }
}
</script>

<style scoped>
.page-content {
  padding: 20px;
  text-align: center;
  color: #666;
}

.page-content h3 {
  margin-bottom: 10px;
}

.dropdown-trigger {
  cursor: pointer;
  margin-left: 5px;
  font-size: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 5px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-profile:hover {
  background-color: rgba(0, 0, 0, 0.05);
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
}  
      .dialog-footer {
        text-align: right;
      }
  </style>