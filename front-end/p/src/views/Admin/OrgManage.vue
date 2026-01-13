<template>
  <div class="org-manage-container">
    <h2 class="page-title">组织管理</h2>
    
    <!-- 创建组织 -->
    <el-card class="create-org-card">
      <template #header>
        <div class="card-header">
          <span>创建新组织</span>
        </div>
      </template>
      <el-form 
        ref="createOrgFormRef" 
        :model="createOrgForm" 
        label-position="top"
        inline
        class="create-org-form"
      >
        <el-form-item label="组织名称" prop="org_name">
          <el-input v-model="createOrgForm.org_name" placeholder="请输入组织名称" style="width: 300px;" />
        </el-form-item>
        
        <el-form-item label="组织描述">
          <el-input v-model="createOrgForm.description" placeholder="请输入组织描述" style="width: 300px;" />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleCreateOrg" :loading="creating">
            <el-icon><Plus /></el-icon>
            创建组织
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 组织列表 -->
    <el-card class="org-list-card">
      <template #header>
        <div class="card-header">
          <span>组织列表</span>
        </div>
      </template>
      
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="5" animated />
      </div>
      
      <!-- 组织表格 -->
      <el-table v-else :data="orgs" style="width: 100%" border>
        <el-table-column prop="org_id" label="组织ID" width="180" />
        <el-table-column prop="org_name" label="组织名称" width="180" />
        <el-table-column prop="description" label="组织描述" />
        <el-table-column prop="created_at" label="创建时间" width="180" />
        <el-table-column prop="manager_id" label="管理者ID" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleSetManager(scope.row)">
              设置管理者
            </el-button>
            <el-button type="danger" size="small" @click="handleDeleteOrg(scope.row.org_id)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-container" v-if="orgs.length > 0">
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
        <el-empty description="暂无组织" />
      </div>
    </el-card>
    
    <!-- 设置管理者对话框 -->
    <el-dialog
      v-model="managerDialogVisible"
      title="设置组织管理者"
      width="500px"
    >
      <el-form ref="managerFormRef" :model="managerForm" label-position="top">
        <el-form-item label="组织名称" disabled>
          <el-input v-model="managerForm.org_name" />
        </el-form-item>
        
        <el-form-item label="新管理者ID" prop="user_id">
          <el-input v-model="managerForm.user_id" placeholder="请输入用户ID" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="managerDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleConfirmSetManager" :loading="settingManager">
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
import { Plus } from '@element-plus/icons-vue';
import { orgApi } from '../../services/api';

// 创建组织表单
const createOrgFormRef = ref();
const createOrgForm = reactive({
  org_name: '',
  description: ''
});
const creating = ref(false);

// 组织列表
const orgs = ref<any[]>([]);
const loading = ref(false);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

// 设置管理者对话框
const managerDialogVisible = ref(false);
const managerFormRef = ref();
const managerForm = reactive({
  org_id: '',
  org_name: '',
  user_id: ''
});
const settingManager = ref(false);

// 获取组织列表
const fetchOrgs = async () => {
  loading.value = true;
  try {
    const response = await orgApi.list();
    if (response.status === 200) {
      orgs.value = response.orgs || [];
      total.value = response.total || 0;
    } else {
      ElMessage.error(response.message || '获取组织列表失败');
    }
  } catch (error: any) {
    console.error('获取组织列表失败:', error);
    ElMessage.error(error.response?.data?.message || '获取组织列表失败，请稍后重试');
  } finally {
    loading.value = false;
  }
};

// 创建组织
const handleCreateOrg = async () => {
  if (!createOrgFormRef.value) return;
  
  try {
    await createOrgFormRef.value.validate();
    creating.value = true;
    
    const response = await orgApi.create(createOrgForm);
    if (response.status === 200) {
      ElMessage.success('组织创建成功');
      // 重置表单
      createOrgForm.org_name = '';
      createOrgForm.description = '';
      // 刷新组织列表
      fetchOrgs();
    } else {
      ElMessage.error(response.message || '组织创建失败');
    }
  } catch (error: any) {
    console.error('创建组织失败:', error);
    ElMessage.error(error.response?.data?.message || '组织创建失败，请稍后重试');
  } finally {
    creating.value = false;
  }
};

// 设置管理者
const handleSetManager = (org: any) => {
  managerForm.org_id = org.org_id;
  managerForm.org_name = org.org_name;
  managerForm.user_id = '';
  managerDialogVisible.value = true;
};

// 确认设置管理者
const handleConfirmSetManager = async () => {
  if (!managerFormRef.value) return;
  
  try {
    await managerFormRef.value.validate();
    settingManager.value = true;
    
    const response = await orgApi.setAdmin({
      org_id: managerForm.org_id,
      user_id: managerForm.user_id
    });
    
    if (response.status === 200) {
      ElMessage.success('组织管理者设置成功');
      managerDialogVisible.value = false;
      // 刷新组织列表
      fetchOrgs();
    } else {
      ElMessage.error(response.message || '设置管理者失败');
    }
  } catch (error: any) {
    console.error('设置管理者失败:', error);
    ElMessage.error(error.response?.data?.message || '设置管理者失败，请稍后重试');
  } finally {
    settingManager.value = false;
  }
};

// 删除组织
const handleDeleteOrg = async (orgId: string) => {
  try {
    const response = await orgApi.delete(orgId);
    if (response.status === 200) {
      ElMessage.success('组织删除成功');
      // 刷新组织列表
      fetchOrgs();
    } else {
      ElMessage.error(response.message || '组织删除失败');
    }
  } catch (error: any) {
    console.error('删除组织失败:', error);
    ElMessage.error(error.response?.data?.message || '组织删除失败，请稍后重试');
  }
};

// 分页大小变化
const handleSizeChange = (size: number) => {
  pageSize.value = size;
  fetchOrgs();
};

// 当前页变化
const handleCurrentChange = (page: number) => {
  currentPage.value = page;
  fetchOrgs();
};

// 页面挂载时获取组织列表
onMounted(() => {
  fetchOrgs();
});
</script>

<style scoped>
.org-manage-container {
  max-width: 1200px;
  margin: 0 auto;
}

.page-title {
  font-size: 24px;
  margin-bottom: 20px;
  color: #303133;
}

.create-org-card {
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.org-list-card {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.card-header {
  font-weight: bold;
}

.create-org-form {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  align-items: flex-end;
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