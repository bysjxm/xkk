<template>
  <el-form
    ref="registerFormRef"
    :model="registerForm"
    :rules="formRules"
    class="register-form"
    label-width="80px"
  >
  <h2 class="register-title">Register</h2>
    <el-form-item label="用户名" prop="username">
      <el-input
        v-model="registerForm.username"
        placeholder="请输入用户名"
        prefix-icon="User"
        @keyup.enter="handleRegister"
      />
    </el-form-item>
    <el-form-item label="密码" prop="password">
      <el-input
        v-model="registerForm.password"
        type="password"
        placeholder="请输入密码"
        prefix-icon="Lock"
        @keyup.enter="handleRegister"
      />
    </el-form-item>
    <el-form-item class="register-btn-group">
      <el-button type="primary" @click="handleRegister" class="register-btn">注册</el-button>
      <el-button @click="router.push('/login')" class="login-btn">登录</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElForm, ElFormItem, ElInput, ElButton, ElMessage } from 'element-plus';
import { useUserStore } from '@/store/modules/userStore';
import type { RegisterReq } from '@/types/user';
import { validateUsername, validatePassword } from '@/utils/validator';

// 定义事件
const emit = defineEmits(['registerSuccess']);

// 状态
const userStore = useUserStore();
const router = useRouter();
const registerFormRef = ref<InstanceType<typeof ElForm>>();
const registerForm = ref<RegisterReq>({
  username: '',
  password: ''
});

// 表单校验规则
const formRules = ref({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { validator: (rule: any, value: string, callback: any) => {
        if (!validateUsername(value)) {
          callback(new Error('用户名需3-20位，支持字母、数字、下划线'));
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
          callback(new Error('密码需6-32位，至少包含字母和数字'));
        } else {
          callback();
        }
      }, trigger: 'blur'
    }
  ]
});

// 注册操作
const handleRegister = async () => {
  // 表单校验
  if (!registerFormRef.value) return;
  
  const valid = await registerFormRef.value.validate();
  if (!valid) return;

  try {
    // 调用注册接口
    await userStore.register(registerForm.value.username, registerForm.value.password);
    ElMessage.success('注册成功，即将跳转到登录页');
    // 通知父组件注册成功
    emit('registerSuccess');
    // 3秒后跳转登录页
    setTimeout(() => {
      router.push('/login');
    }, 3000);
  } catch (error: any) {
    ElMessage.error(error.msg || '注册失败，请稍后再试');
    console.error(error);
  }
};
</script>

<style scoped lang="scss">
.register-form {
  width: 100%;
  max-width: 400px;
  height: 400px;
  margin: 0 auto;
  background-color: var(--card-background);
  padding: 32px;
  border-radius: 8px;
  box-shadow: var(--shadow-md);
  border: 1px solid var(--border);

  // 新增标题样式
  .register-title {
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

  .register-btn-group {
    display: flex;
    gap: 16px;
    margin-top: 16px;

    .register-btn,
    .login-btn {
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