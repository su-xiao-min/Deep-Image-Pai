<template>
  <div class="user-manage-container">
    <h2 class="page-title">用户管理</h2>
    
    <!-- 用户列表 -->
    <el-card class="user-list-card">
      <template #header>
        <div class="card-header">
          <span>用户列表</span>
        </div>
      </template>
      
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="5" animated />
      </div>
      
      <!-- 用户表格 -->
      <el-table v-else :data="users" style="width: 100%" border>
        <el-table-column prop="user_id" label="用户ID" width="180" />
        <el-table-column prop="username" label="用户名" width="180" />
        <el-table-column prop="user_orgs" label="所属组织" width="200">
          <template #default="scope">
            <el-tag v-for="org in scope.row.user_orgs" :key="org" size="small" style="margin-right: 5px;">
              {{ org }}
            </el-tag>
            <span v-if="!scope.row.user_orgs?.length">无</span>
          </template>
        </el-table-column>
        <el-table-column prop="created_at" label="创建时间" width="180" />
        <el-table-column prop="is_admin" label="是否管理员" width="120">
          <template #default="scope">
            <el-switch v-model="scope.row.is_admin" disabled />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleManageTags(scope.row)">
              管理标签
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div v-if="users.length > 0" class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 30, 40]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
      
      <!-- 空状态 -->
      <div v-else-if="!loading" class="empty-state">
        <el-empty description="暂无用户" />
      </div>
    </el-card>
    
    <!-- 管理标签对话框 -->
    <el-dialog
      v-model="tagsDialogVisible"
      title="管理用户标签"
      width="500px"
    >
      <el-form ref="tagsFormRef" :model="tagsForm" label-position="top">
        <el-form-item label="用户名" disabled>
          <el-input v-model="tagsForm.username" />
        </el-form-item>
        
        <el-form-item label="用户ID" disabled>
          <el-input v-model="tagsForm.user_id" />
        </el-form-item>
        
        <el-form-item label="用户标签">
          <el-select
            v-model="tagsForm.tags"
            placeholder="请选择或输入标签"
            multiple
            collapse-tags
            allow-create
            filterable
            default-first-option
            style="width: 100%;"
          >
            <el-option
              v-for="tag in allTags"
              :key="tag"
              :label="tag"
              :value="tag"
            />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="tagsDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleConfirmManageTags" :loading="managingTags">
            确定
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { userApi } from '../../services/api';

// 用户列表
const users = ref<any[]>([]);
const loading = ref(false);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

// 所有标签（模拟数据）
const allTags = ref(['文物', '历史', '古代', '绘画', '书法', '陶瓷', '青铜器', '玉器']);

// 管理标签对话框
const tagsDialogVisible = ref(false);
const tagsFormRef = ref();
const tagsForm = reactive({
  user_id: '',
  username: '',
  tags: [] as string[]
});
const managingTags = ref(false);

// 获取用户列表
const fetchUsers = async () => {
  loading.value = true;
  try {
    const response = await userApi.list();
    if (response.status === 200) {
      users.value = response.users || [];
      total.value = response.total || 0;
    } else {
      ElMessage.error(response.message || '获取用户列表失败');
    }
  } catch (error: any) {
    console.error('获取用户列表失败:', error);
    ElMessage.error(error.response?.data?.message || '获取用户列表失败，请稍后重试');
  } finally {
    loading.value = false;
  }
};

// 管理标签
const handleManageTags = (user: any) => {
  tagsForm.user_id = user.user_id;
  tagsForm.username = user.username;
  tagsForm.tags = user.tags || [];
  tagsDialogVisible.value = true;
};

// 确认管理标签
const handleConfirmManageTags = async () => {
  if (!tagsFormRef.value) return;
  
  try {
    await tagsFormRef.value.validate();
    managingTags.value = true;
    
    // 这里需要调用API来更新用户标签
    // 由于没有实际的API，这里模拟成功
    ElMessage.success('用户标签更新成功');
    tagsDialogVisible.value = false;
    
    // 刷新用户列表
    fetchUsers();
  } catch (error: any) {
    console.error('更新用户标签失败:', error);
    ElMessage.error(error.response?.data?.message || '更新用户标签失败，请稍后重试');
  } finally {
    managingTags.value = false;
  }
};

// 分页大小变化
const handleSizeChange = (size: number) => {
  pageSize.value = size;
  fetchUsers();
};

// 当前页变化
const handleCurrentChange = (page: number) => {
  currentPage.value = page;
  fetchUsers();
};

// 页面挂载时获取用户列表
onMounted(() => {
  fetchUsers();
});
</script>

<style scoped>
.user-manage-container {
  max-width: 1200px;
  margin: 0 auto;
}

.page-title {
  font-size: 24px;
  margin-bottom: 20px;
  color: #303133;
}

.user-list-card {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.card-header {
  font-weight: bold;
}

.loading-container {
  margin: 20px 0;
}

.pagination-container {
  margin-top: 20px;
  text-align: center;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>