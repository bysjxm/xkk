<template>
  <el-form
    ref="loginFormRef"
    :model="loginForm"
    :rules="formRules"
    class="login-form"
    label-width="80px"
  >
    <h2 class="login-title">Login</h2>
    <el-form-item label="用户名" prop="username">
      <el-input
        v-model="loginForm.username"
        placeholder="请输入用户名"
        prefix-icon="User"
        @keyup.enter="handleLogin"
      />
    </el-form-item>
    <el-form-item label="密码" prop="password">
      <el-input
        v-model="loginForm.password"
        type="password"
        placeholder="请输入密码"
        prefix-icon="Lock"
        @keyup.enter="handleLogin"
      />
    </el-form-item>
    <el-form-item class="login-btn-group">
      <el-button type="primary" @click="handleLogin" class="login-btn">登录</el-button>
      <el-button @click="$router.push('/register')" class="register-btn">注册</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { ElForm, ElFormItem, ElInput, ElButton, ElMessage } from 'element-plus';
import { useUserStore } from '@/store/modules/userStore';
import type { LoginReq } from '@/types/user';
import { validateUsername, validatePassword } from '@/utils/validator';

// 定义事件
const emit = defineEmits(['loginSuccess']);

// 状态
const userStore = useUserStore();
const loginFormRef = ref<InstanceType<typeof ElForm>>();
const loginForm = ref<LoginReq>({
  username: '',
  password: ''
});

// 表单校验规则
const formRules = ref({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { validator: (rule: any, value: string, callback: any) => {
        if (!validateUsername(value)) {
          callback(new Error('用户名需3-20位'));
        } else {
          callback();
        }
      }, trigger: 'blur'
    }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { validator: (rule: any, value: string, callback: any) => {
        if (!validatePassword(value)) {
          callback(new Error('密码需6-32位'));
        } else {
          callback();
        }
      }, trigger: 'blur'
    }
  ]
});

// 登录操作
const handleLogin = async () => {
  // 表单校验
  if (!loginFormRef.value) return;
  
  const valid = await loginFormRef.value.validate();
  if (!valid) return;

  try {
    // 调用登录接口
    await userStore.login(loginForm.value.username, loginForm.value.password);
    ElMessage.success('登录成功');
    // 通知父组件登录成功
    emit('loginSuccess');
    // 跳转首页或回调页面
    const redirect = new URLSearchParams(window.location.search).get('redirect') || '/';
    window.location.href = redirect;
  } catch (error: any) {
    ElMessage.error(error.msg || '登录失败，请检查用户名或密码');
    console.error(error);
  }
};
</script>

<style scoped lang="scss">
.login-form {
  width: 100%;
  max-width: 400px;
  height:400px;
  margin: 0 auto;
  background-color: var(--card-background);
  padding: 32px;
  border-radius: 8px;
  box-shadow: var(--shadow-md);
  border: 1px solid var(--border);

  // 新增标题样式
  .login-title {
    text-align: center;
    color: var(--text);
    margin: 20px 0 24px 0;
    font-size: 20px;
    font-weight: 600;
  }

  .el-form-item {
    margin: 30px auto;
    width: 300px;

    :deep(.el-form-item__label) {
      color: var(--text-secondary);
    }
  }

  .login-btn-group {
    display: flex;
    gap: 16px;
    margin-top: 20px;

    .login-btn,
    .register-btn {
      flex: 1;
    }
  }

  // 输入框样式适配 - 修复深色主题下的边框和背景问题
  :deep(.el-input) {
    .el-input__wrapper {
      background-color: var(--card-background);
      border: 1px solid var(--border);
      box-shadow: none;
      
      &:hover {
        border-color: var(--primary);
      }
      
      &.is-focus {
        border-color: var(--primary);
        box-shadow: 0 0 0 1px var(--primary) inset;
      }
    }
    
    .el-input__inner {
      background-color: transparent;
      color: var(--text);
      
      &::placeholder {
        color: var(--text-placeholder);
      }
    }
  }

  :deep(.el-input__prefix) {
    color: var(--text-secondary);
  }
}
</style>