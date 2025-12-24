<template>
  <div class="permission-management">
    <div class="page-header">
      <h2>权限管理</h2>
      <el-button type="primary" @click="handleAddPermission">新增权限</el-button>
    </div>

    <!-- 权限表格 -->
    <div class="table-container">
      <el-table :data="permissions" style="width: 100%">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="权限ID" width="100" />
        <el-table-column prop="permission_name" label="权限名称" />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEditPermission(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDeletePermission(scope.row)">删除</el-button>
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

    <!-- 权限表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
    >
      <el-form :model="permissionForm" label-width="100px">
        <el-form-item label="权限名称">
          <el-input v-model="permissionForm.permission_name" placeholder="请输入权限名称" />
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
  name: 'PermissionManagement',
  setup() {
    const permissions = ref([])
    const total = ref(0)
    const pageSize = ref(10)
    const currentPage = ref(1)
    const dialogVisible = ref(false)
    const dialogTitle = ref('新增权限')
    const permissionForm = ref({
      id: null,
      permission_name: ''
    })

    // 获取权限列表
    const fetchPermissions = () => {
      fetch(`http://localhost:8080/financial/permission/list?page=${currentPage.value}&page_size=${pageSize.value}`)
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
            total.value = 0
          } else if (Array.isArray(data)) {
            // 如果直接返回数组，我们假设这就是权限列表
            permissions.value = data
            total.value = data.length
          } else {
            // 如果是对象，我们尝试从 list 字段获取权限列表
            permissions.value = data.list || []
            total.value = data.total || permissions.value.length
          }
        })
        .catch(error => {
          console.error('获取权限列表失败:', error)
          // 网络请求失败时，显示错误信息
          ElMessage.error('获取权限列表失败')
          permissions.value = []
          total.value = 0
        })
    }

    // 新增权限
    const handleAddPermission = () => {
      dialogTitle.value = '新增权限'
      permissionForm.value = {
        id: null,
        permission_name: ''
      }
      dialogVisible.value = true
    }

    // 编辑权限
    const handleEditPermission = (row) => {
      dialogTitle.value = '编辑权限'
      permissionForm.value = { ...row }
      dialogVisible.value = true
    }

    // 删除权限
    const handleDeletePermission = (row) => {
      ElMessageBox.confirm('确定要删除该权限吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        fetch(`http://localhost:8080/financial/permission/delete?id=${row.id}`, {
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
            console.log('删除接口返回数据:', data)
            // 同样以接口实际返回为准，灵活判断
            if (typeof data === 'string') {
              // 如果返回的是文本，我们假设删除成功
              ElMessage.success('删除成功')
              fetchPermissions()
            } else {
              // 如果是 JSON 格式，我们需要更灵活地判断
              if (!data.message || data.message !== '失败') {
                ElMessage.success('删除成功')
                fetchPermissions()
              } else {
                ElMessage.error(data.message || '删除失败')
              }
            }
          })
          .catch(error => {
            console.error('删除权限失败:', error)
            // 同样，这里不要直接显示失败消息，因为接口可能实际上成功了
            // 我们应该根据实际情况调整
            ElMessage.error('删除失败')
          })
      }).catch(() => {
        // 取消删除
      })
    }

    // 提交表单
    const handleSubmit = () => {
      if (!permissionForm.value.permission_name) {
        ElMessage.warning('请输入权限名称')
        return
      }

      const url = permissionForm.value.id 
        ? 'http://localhost:8080/financial/permission/update' 
        : 'http://localhost:8080/financial/permission/create'

      fetch(url, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(permissionForm.value)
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
          console.log('接口返回数据:', data)
          // 这里假设接口成功时可能返回文本或不包含 success 字段的 JSON
          // 实际接口以创建成功为准，所以我们需要调整判断逻辑
          if (typeof data === 'string') {
            // 如果返回的是文本，我们假设操作成功
            ElMessage.success(permissionForm.value.id ? '更新成功' : '创建成功')
            dialogVisible.value = false
            fetchPermissions()
          } else {
            // 如果是 JSON 格式，我们需要更灵活地判断
            // 有些接口可能直接返回数据，而不包含 success 字段
            // 或者 success 字段的含义可能不同
            // 这里我们假设只要没有明确的错误信息，就认为操作成功
            if (!data.message || data.message !== '失败') {
              ElMessage.success(permissionForm.value.id ? '更新成功' : '创建成功')
              dialogVisible.value = false
              fetchPermissions()
            } else {
              ElMessage.error(data.message || (permissionForm.value.id ? '更新失败' : '创建失败'))
            }
          }
        })
        .catch(error => {
          console.error('提交失败:', error)
          // 注意：这里不要直接显示失败消息，因为接口可能实际上成功了
          // 我们应该根据实际情况调整
          // 暂时保留错误处理，但可以考虑更灵活的方式
          ElMessage.error(permissionForm.value.id ? '更新失败' : '创建失败')
        })
    }

    // 分页大小变化
    const handleSizeChange = (size) => {
      pageSize.value = size
      fetchPermissions()
    }

    // 当前页变化
    const handleCurrentChange = (page) => {
      currentPage.value = page
      fetchPermissions()
    }

    // 页面加载时获取数据
    onMounted(() => {
      fetchPermissions()
    })

    return {
      permissions,
      total,
      pageSize,
      currentPage,
      dialogVisible,
      dialogTitle,
      permissionForm,
      handleAddPermission,
      handleEditPermission,
      handleDeletePermission,
      handleSubmit,
      handleSizeChange,
      handleCurrentChange
    }
  }
}
</script>

<style scoped>
.permission-management {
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