<template>
  <div class="user-permission-management">
    <div class="page-header">
      <h2>用户权限管理</h2>
      <el-button type="primary" @click="handleAddUserPermission">新增用户权限</el-button>
    </div>

    <!-- 用户权限表格 -->
    <div class="table-container">
      <el-table :data="userPermissions" style="width: 100%">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="user_id" label="用户ID" width="100" />
        <el-table-column prop="permission_id" label="权限ID" width="100" />
        <el-table-column label="权限名称">
          <template #default="scope">
            {{ getPermissionName(scope.row.permission_id) }}
          </template>
        </el-table-column>
        <el-table-column label="用户名称">
          <template #default="scope">
            {{ getUserName(scope.row.user_id) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEditUserPermission(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDeleteUserPermission(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        :page-size="pageSize"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <!-- 用户权限表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
    >
      <el-form :model="userPermissionForm" label-width="100px">
        <el-form-item label="用户">
          <el-select v-model.number="userPermissionForm.user_id" placeholder="请选择用户">
            <el-option
              v-for="user in users"
              :key="user.id"
              :label="user.realname || user.username"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="权限ID">
          <el-select v-model.number="userPermissionForm.permission_id" placeholder="请选择权限">
            <el-option
              v-for="permission in permissions"
              :key="permission.id"
              :label="permission.permission_name"
              :value="permission.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确认</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'UserPermissionManagement',
  setup() {
    const userPermissions = ref([])
    const permissions = ref([])
    const users = ref([])
    const total = ref(0)
    const pageSize = ref(10)
    const currentPage = ref(1)
    const dialogVisible = ref(false)
    const dialogTitle = ref('新增用户权限')
    const userPermissionForm = ref({
      id: null,
      user_id: null,
      permission_id: null
    })

    // 获取用户权限列表
    const fetchUserPermissions = () => {
      fetch(`http://localhost:8080/financial/user_permission/list?page=${currentPage.value}&page_size=${pageSize.value}`)
        .then(response => {
          // 先检查响应是否成功
          if (!response.ok) {
            throw new Error('网络响应失败')
          }
          // 尝试解析为 JSON
          return response.json().catch(() => {
            // 如果解析失败，返回响应文本
            return response.text()
          })
        })
        .then(data => {
          console.log('获取用户权限列表接口返回数据:', data)
          // 灵活处理不同类型的返回数据
          if (typeof data === 'string') {
            // 如果返回的是文本，我们假设没有用户权限数据
            userPermissions.value = []
            total.value = 0
          } else if (Array.isArray(data)) {
            // 如果直接返回数组，我们假设这就是用户权限列表
            userPermissions.value = data
            total.value = data.length
          } else {
            // 如果是对象，我们尝试从 list 字段获取用户权限列表
            userPermissions.value = data.list || []
            total.value = data.total || userPermissions.value.length
          }
        })
        .catch(error => {
          console.error('获取用户权限列表失败:', error)
          // 网络请求失败时，显示错误信息
          ElMessage.error('获取用户权限列表失败')
          userPermissions.value = []
          total.value = 0
        })
    }

    // 获取权限列表
    const fetchPermissions = () => {
      fetch('http://localhost:8080/financial/permission/list')
        .then(response => {
          // 先检查响应是否成功
          if (!response.ok) {
            throw new Error('网络响应失败')
          }
          // 尝试解析为 JSON
          return response.json().catch(() => {
            // 如果解析失败，返回响应文本
            return response.text()
          })
        })
        .then(data => {
          console.log('获取权限列表接口返回数据:', data)
          // 灵活处理不同类型的返回数据
          if (typeof data === 'string') {
            // 如果返回的是文本，我们假设没有权限数据
            permissions.value = []
          } else if (Array.isArray(data)) {
            // 如果直接返回数组，我们假设这就是权限列表
            permissions.value = data
          } else {
            // 如果是对象，我们尝试从 list 字段获取权限列表
            permissions.value = data.list || []
          }
        })
        .catch(error => {
          console.error('获取权限列表失败:', error)
          permissions.value = []
        })
    }

    // 获取用户列表
    const fetchUsers = () => {
      fetch('http://localhost:8080/financial/user/list')
        .then(response => {
          // 先检查响应是否成功
          if (!response.ok) {
            throw new Error('网络响应失败')
          }
          // 尝试解析为 JSON
          return response.json().catch(() => {
            // 如果解析失败，返回响应文本
            return response.text()
          })
        })
        .then(data => {
          console.log('获取用户列表接口返回数据:', data)
          // 灵活处理不同类型的返回数据
          if (typeof data === 'string') {
            // 如果返回的是文本，我们假设没有用户数据
            users.value = []
          } else if (Array.isArray(data)) {
            // 如果直接返回数组，我们假设这就是用户列表
            users.value = data
          } else {
            // 如果是对象，我们尝试从 list 字段获取用户列表
            users.value = data.list || []
          }
        })
        .catch(error => {
          console.error('获取用户列表失败:', error)
          users.value = []
        })
    }

    // 新增用户权限
    const handleAddUserPermission = () => {
      dialogTitle.value = '新增用户权限'
      userPermissionForm.value = {
        id: null,
        user_id: null,
        permission_id: null
      }
      dialogVisible.value = true
    }

    // 编辑用户权限
    const handleEditUserPermission = (row) => {
      dialogTitle.value = '编辑用户权限'
      userPermissionForm.value = { ...row }
      dialogVisible.value = true
    }

    // 删除用户权限
    const handleDeleteUserPermission = (row) => {
      ElMessageBox.confirm('确定要删除该用户权限吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        fetch(`http://localhost:8080/financial/user_permission/delete?id=${row.id}`, {
          method: 'POST'
        })
          .then(response => {
            // 先检查响应是否成功
            if (!response.ok) {
              throw new Error('网络响应失败')
            }
            // 尝试解析为 JSON
            return response.json().catch(() => {
              // 如果解析失败，返回响应文本
              return response.text()
            })
          })
          .then(data => {
            console.log('删除用户权限接口返回数据:', data)
            // 灵活判断删除是否成功
            if (typeof data === 'string') {
              // 如果返回的是文本，我们假设删除成功
              ElMessage.success('删除成功')
              fetchUserPermissions()
            } else {
              // 如果是 JSON 格式，我们需要更灵活地判断
              if (!data.message || data.message !== '失败') {
                ElMessage.success('删除成功')
                fetchUserPermissions()
              } else {
                ElMessage.error(data.message || '删除失败')
              }
            }
          })
          .catch(error => {
            console.error('删除用户权限失败:', error)
            ElMessage.error('删除失败')
          })
      }).catch(() => {
        // 取消删除
      })
    }

    // 提交表单
    const handleSubmit = () => {
      if (!userPermissionForm.value.user_id) {
        ElMessage.warning('请输入用户ID')
        return
      }
      if (!userPermissionForm.value.permission_id) {
        ElMessage.warning('请选择权限')
        return
      }

      const url = userPermissionForm.value.id 
        ? 'http://localhost:8080/financial/user_permission/update' 
        : 'http://localhost:8080/financial/user_permission/create'

      fetch(url, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(userPermissionForm.value)
      })
        .then(response => {
          // 先检查响应是否成功
          if (!response.ok) {
            throw new Error('网络响应失败')
          }
          // 尝试解析为 JSON
          return response.json().catch(() => {
            // 如果解析失败，返回响应文本
            return response.text()
          })
        })
        .then(data => {
          console.log('提交用户权限接口返回数据:', data)
          // 灵活判断操作是否成功
          if (typeof data === 'string') {
            // 如果返回的是文本，我们假设操作成功
            ElMessage.success(userPermissionForm.value.id ? '更新成功' : '创建成功')
            dialogVisible.value = false
            fetchUserPermissions()
          } else {
            // 如果是 JSON 格式，我们需要更灵活地判断
            if (!data.message || data.message !== '失败') {
              ElMessage.success(userPermissionForm.value.id ? '更新成功' : '创建成功')
              dialogVisible.value = false
              fetchUserPermissions()
            } else {
              ElMessage.error(data.message || (userPermissionForm.value.id ? '更新失败' : '创建失败'))
            }
          }
        })
        .catch(error => {
          console.error('提交失败:', error)
          ElMessage.error(userPermissionForm.value.id ? '更新失败' : '创建失败')
        })
    }

    // 分页大小变化
    const handleSizeChange = (size) => {
      pageSize.value = size
      fetchUserPermissions()
    }

    // 当前页变化
    const handleCurrentChange = (page) => {
      currentPage.value = page
      fetchUserPermissions()
    }

    // 根据权限ID获取权限名称
    const getPermissionName = (permissionId) => {
      const permission = permissions.value.find(p => p.id === permissionId)
      return permission ? permission.permission_name : '未知权限'
    }

    // 根据用户ID获取用户名称
    const getUserName = (userId) => {
      const user = users.value.find(u => u.id === userId)
      return user ? user.realname || user.username : '未知用户'
    }

    // 页面加载时获取数据
    onMounted(() => {
      fetchUserPermissions()
      fetchPermissions()
      fetchUsers()
    })

    return {
      userPermissions,
      permissions,
      users,
      total,
      pageSize,
      currentPage,
      dialogVisible,
      dialogTitle,
      userPermissionForm,
      getPermissionName,
      getUserName,
      handleAddUserPermission,
      handleEditUserPermission,
      handleDeleteUserPermission,
      handleSubmit,
      handleSizeChange,
      handleCurrentChange
    }
  }
}
</script>

<style scoped>
.user-permission-management {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.table-container {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
}
</style>