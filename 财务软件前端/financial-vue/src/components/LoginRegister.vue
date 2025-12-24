<template>
  <div>
    <!-- 登录注册对话框 -->
    <el-dialog title="" :model-value="visible" @update:model-value="$emit('update:visible', $event)" width="400px" :show-close="false">
      <!-- 切换标签 -->
      <div class="tab-switch">
        <div 
          :class="['tab', { active: isLogin }]" 
          @click="isLogin = true">
          登录
        </div>
        <div 
          :class="['tab', { active: !isLogin }]" 
          @click="isLogin = false">
          注册
        </div>
      </div>
      
      <!-- 登录表单 -->
      <el-form v-if="isLogin" :model="loginForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="loginForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" style="width: 100%">登录</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 注册表单 -->
      <el-form v-else :model="registerForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="registerForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="registerForm.password" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="registerForm.realname" placeholder="请输入真实姓名"></el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="registerForm.phone_number" placeholder="请输入手机号"></el-input>
        </el-form-item>
        <el-form-item label="职位">
          <el-input v-model="registerForm.job" placeholder="请输入职位"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleRegister" style="width: 100%">注册</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  name: 'LoginRegister',
  props: {
    visible: {
      type: Boolean,
      default: false
    }
  },
  emits: ['update:visible', 'login-success'],

  data() {
    return {
      isLogin: true,
      loginForm: {
        username: '',
        password: ''
      },
      registerForm: {
        username: '',
        password: '',
        realname: '',
        phone_number: '',
        job: ''
      }
    };
  },
  methods: {
    async handleLogin() {
      try {
        // 调用登录接口
        const response = await axios.get(
          `http://localhost:8080/financial/user/signin?username=${this.loginForm.username}&password=${this.loginForm.password}`
        );
        
        // 根据后端返回的整数结果进行处理，确保转换为整数类型
        const result = parseInt(response.data, 10);
        
        if (result > 0) {
          // 登录成功，result是用户ID
          const response = await axios.get(
          `http://localhost:8080/financial/user/findUserById?id=${result}`);
          const userInfo = response.data;
          
          this.$message({
            type: 'success',
            message: '登录成功'
          });
          
          // 登录成功后隐藏对话框
          this.$emit('update:visible', false);
          
          // 发送登录成功事件给父组件，传递完整的用户信息
          this.$emit('login-success', { id: result, ...userInfo });
          
          // 重置表单
          this.loginForm.username = '';
          this.loginForm.password = '';
        } else if (result === 0) {
          // 用户不存在
          this.$message({
            type: 'error',
            message: '用户不存在'
          });
        } else if (result === -1) {
          // 密码错误
          this.$message({
            type: 'error',
            message: '密码错误'
          });
        } else {
          // 其他错误
          this.$message({
            type: 'error',
            message: '登录失败，请稍后重试'
          });
        }
      } catch (error) {
        this.$message({
          type: 'error',
          message: '网络错误，请检查服务器连接'
        });
      }
    },
    
    async handleRegister() {
      try {
        // 调用注册接口
        const response = await axios.post(
          'http://localhost:8080/financial/user/signup',
          this.registerForm
        );
        
        // 检查响应数据
        if (typeof response.data === 'string' && response.data.includes('already exists')) {
          // 用户名重复情况
          this.$message({
            type: 'error',
            message: '用户名已存在，请更换用户名'
          });
        } else {
          // 注册成功情况
          this.$message({
            type: 'success',
            message: '注册成功，请登录'
          });
          
          // 注册成功后切换到登录界面
          this.isLogin = true;
          
          // 重置注册表单
          this.registerForm = {
            username: '',
            password: '',
            realname: '',
            phone_number: '',
            job: ''
          };
        }
      } catch (error) {
        // 处理网络错误或其他错误
        if (error.response && error.response.data) {
          // 从响应数据中获取错误信息
          const errorMessage = error.response.data;
          if (typeof errorMessage === 'string' && errorMessage.includes('already exists')) {
            this.$message({
              type: 'error',
              message: '用户名已存在，请更换用户名'
            });
            return;
          }
        }
        
        // 其他错误情况
        this.$message({
          type: 'error',
          message: '注册失败，请稍后重试'
        });
      }
    }
  }
};
</script>

<style scoped>
.tab-switch {
  display: flex;
  margin-bottom: 20px;
  border-bottom: 1px solid #e6e6e6;
}

.tab {
  flex: 1;
  text-align: center;
  padding: 10px 0;
  cursor: pointer;
  color: #606266;
}

.tab.active {
  color: #409eff;
  border-bottom: 2px solid #409eff;
}
</style>