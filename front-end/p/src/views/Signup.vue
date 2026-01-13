<template>
  <div class="signup-container">
    <div class="signup-form-wrapper">
      <h2 class="signup-title">用户注册</h2>
      
      <el-form 
        ref="signupFormRef" 
        :model="signupForm" 
        :rules="signupRules" 
        label-position="top"
        class="signup-form"
      >
        <el-form-item label="用户名" prop="username">
          <el-input 
            v-model="signupForm.username" 
            placeholder="请输入用户名" 
            :prefix-icon="User" 
            size="large"
          />
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input 
            v-model="signupForm.password" 
            type="password" 
            placeholder="请输入密码" 
            :prefix-icon="Lock" 
            show-password
            size="large"
          />
        </el-form-item>
        
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input 
            v-model="signupForm.confirmPassword" 
            type="password" 
            placeholder="请再次输入密码" 
            :prefix-icon="Lock" 
            show-password
            size="large"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            :loading="loading" 
            @click="handleSignup" 
            class="signup-btn"
            size="large"
          >
            注册
          </el-button>
        </el-form-item>
        
        <div class="signup-footer">
          <span>已有账号？</span>
          <router-link to="/login" class="login-link">立即登录</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { User, Lock } from '@element-plus/icons-vue';
import { authApi } from '../services/api';

const router = useRouter();
const signupFormRef = ref();
const loading = ref(false);

// 注册表单
const signupForm = reactive({
  username: '',
  password: '',
  confirmPassword: ''
});

// 表单验证规则
const signupRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' },
    { 
      pattern: /^(?=.*[a-zA-Z])(?=.*\d)[a-zA-Z\d]{6,20}$/, 
      message: '密码必须包含至少一个字母和一个数字', 
      trigger: 'blur' 
    }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { 
      validator: (rule: any, value: string, callback: any) => {
        if (value !== signupForm.password) {
          callback(new Error('两次输入的密码不一致'));
        } else {
          callback();
        }
      }, 
      trigger: 'blur' 
    }
  ]
};

// 注册处理
const handleSignup = async () => {
  if (!signupFormRef.value) return;
  
  try {
    // 表单验证
    await signupFormRef.value.validate();
    loading.value = true;
    
    // 调用注册API
    const response = await authApi.signup({
      username: signupForm.username,
      password: signupForm.password
    });
    
    if (response.status === 200) {
      ElMessage.success('注册成功，请登录');
      router.push('/login');
    } else {
      ElMessage.error(response.message || '注册失败');
    }
  } catch (error: any) {
    console.error('注册失败:', error);
    ElMessage.error(error.response?.data?.message || '注册失败，请稍后重试');
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.signup-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 60px);
  background-color: #f5f7fa;
}

.signup-form-wrapper {
  background-color: white;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 400px;
}

.signup-title {
  text-align: center;
  margin-bottom: 30px;
  color: #303133;
}

.signup-form {
  width: 100%;
}

.signup-btn {
  width: 100%;
  margin-top: 10px;
}

.signup-footer {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #606266;
}

.login-link {
  color: #409eff;
  margin-left: 8px;
  text-decoration: none;
}

.login-link:hover {
  color: #66b1ff;
}
</style>