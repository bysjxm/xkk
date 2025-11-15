<template>
  <div class="user-profile-container">
    <h1 class="page-title">个人资料编辑</h1>
    <el-form
      ref="profileFormRef"
      :model="profileForm"
      :rules="formRules"
      class="profile-form"
      label-width="120px"
    >
      <!-- 头像 -->
      <el-form-item label="用户头像">
        <ImageUpload
          ref="avatarUploadRef"
          :defaultUrl="profileForm.avatar"
          @fileSelected="handleAvatarSelected"
          @delete="handleAvatarDelete"
          :is-avatar="true"
        />
      </el-form-item>

      <!-- 用户名 -->
      <el-form-item label="用户名" prop="username">
        <el-input
          v-model="profileForm.username"
          placeholder="请输入用户名"
          maxlength="20"
          show-word-limit
        />
      </el-form-item>

      <!-- 个人简介 -->
      <el-form-item label="个人简介">
        <el-input
          v-model="profileForm.introduction"
          placeholder="请输入个人简介（不超过40字）"
          maxlength="40"
          show-word-limit
          type="textarea"
          :rows="3"
        />
      </el-form-item>

      <!-- 密码修改 -->
      <el-form-item label="修改密码">
        <el-button type="text" @click="showPasswordDialog = true">点击修改密码</el-button>
      </el-form-item>

      <!-- 提交按钮 -->
      <el-form-item class="submit-btn-group">
        <el-button type="primary" @click="handleSubmit" :loading="loading">保存修改</el-button>
        <el-button @click="handleCancel">取消</el-button>
      </el-form-item>
    </el-form>

    <!-- 密码修改弹窗 -->
    <el-dialog
      title="修改密码"
      v-model="showPasswordDialog"
      width="400px"
      :before-close="handlePasswordDialogClose"
    >
      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordFormRules"
        class="password-form"
        label-width="120px"
      >
        <el-form-item label="新密码" prop="password">
          <el-input
            v-model="passwordForm.password"
            type="password"
            placeholder="请输入新密码"
            maxlength="32"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            placeholder="请再次输入新密码"
            maxlength="32"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPasswordDialog = false">取消</el-button>
        <el-button type="primary" @click="handlePasswordSubmit" :loading="passwordLoading">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElForm, ElFormItem, ElInput, ElButton, ElDialog, ElMessage } from 'element-plus';
import ImageUpload from '@/components/common/ImageUpload.vue';
import { getUserInfo, updateInfo, updatePassword } from '@/api/user';
import type { UserInfo } from '@/types/user';
import { validateUsername, validatePassword } from '@/utils/validator';
import { useAuth } from '@/composables/useAuth';
import { useUserStore } from '@/store/modules/userStore';

// 状态
const router = useRouter();
const userStore = useUserStore();
const { currentUser, requireAuth } = useAuth();
const profileFormRef = ref<InstanceType<typeof ElForm>>();
const passwordFormRef = ref<InstanceType<typeof ElForm>>();
const avatarUploadRef = ref<InstanceType<typeof ImageUpload>>();
const profileForm = ref<UserInfo>({
  id: currentUser.value?.id || 0,
  username: currentUser.value?.username || '',
  avatar: currentUser.value?.avatar || '/upload/avatar/user.png',
  backgroundImage: currentUser.value?.backgroundImage || '',
  introduction: currentUser.value?.introduction || '',
  status: 1
});
const passwordForm = ref({
  password: '',
  confirmPassword: ''
});
const showPasswordDialog = ref(false);
const loading = ref(false);
const passwordLoading = ref(false);
const avatarFile = ref<File | null>(null);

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
  ]
});

// 密码表单校验规则
const passwordFormRules = ref({
  password: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { validator: (rule: any, value: string, callback: any) => {
        if (!validatePassword(value)) {
          callback(new Error('密码需6-32位，至少包含字母和数字'));
        } else {
          callback();
        }
      }, trigger: 'blur'
    }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: (rule: any, value: string, callback: any) => {
        if (value !== passwordForm.value.password) {
          callback(new Error('两次输入的密码不一致'));
        } else {
          callback();
        }
      }, trigger: 'blur'
    }
  ]
});

// 页面进入时校验登录
const init = () => {
  if (!requireAuth()) {
    return;
  }
  getUserProfile();
};

// 获取用户信息（初始化）
const getUserProfile = async () => {
  try {
    const res = await getUserInfo(profileForm.value.id);
    const userData = res.data || res;
    profileForm.value = {
      ...profileForm.value,
      ...userData
    };
  } catch (error) {
    ElMessage.error('个人资料加载失败，请稍后再试');
    console.error(error);
  }
};

// 初始化加载
onMounted(() => {
  init();
});

// 头像文件选择
const handleAvatarSelected = (file: File) => {
  avatarFile.value = file;
  ElMessage.success('头像已选择');
};

// 头像删除
const handleAvatarDelete = () => {
  avatarFile.value = null;
  profileForm.value.avatar = '/upload/avatar/user.png'; // 重置为默认头像
};

// 保存个人资料修改
const handleSubmit = async () => {
  // 表单校验
  if (!profileFormRef.value) return;
  
  const valid = await profileFormRef.value.validate();
  if (!valid) return;

  loading.value = true;

  try {
    // 构建FormData
    const formData = new FormData();
    formData.append('id', profileForm.value.id.toString());
    formData.append('username', profileForm.value.username);
    formData.append('introduction', profileForm.value.introduction || '');
    
    // 如果有新头像文件，添加到表单数据
    if (avatarFile.value) {
      formData.append('imageFile', avatarFile.value);
    }

    console.log('提交的用户数据:', {
      id: profileForm.value.id,
      username: profileForm.value.username,
      introduction: profileForm.value.introduction,
      hasAvatarFile: !!avatarFile.value
    });

    // 调用更新接口
    await updateInfo(formData);
    
    // 更新用户Store信息
    await userStore.getCurrentUserInfo();
    ElMessage.success('个人资料修改成功');
    
    // 重置头像文件状态
    avatarFile.value = null;
    
    // 跳转个人主页
    router.push(`/user/home/${profileForm.value.id}`);
  } catch (error: any) {
    console.error('更新失败:', error);
    ElMessage.error(error.msg || '个人资料修改失败，请稍后再试');
  } finally {
    loading.value = false;
  }
};

// 取消操作
const handleCancel = () => {
  router.push(`/user/home/${profileForm.value.id}`);
};

// 密码弹窗关闭时重置表单
const handlePasswordDialogClose = () => {
  if (passwordFormRef.value) {
    passwordFormRef.value.resetFields();
  }
  showPasswordDialog.value = false;
};

// 提交密码修改
const handlePasswordSubmit = async () => {
  // 密码表单校验
  if (!passwordFormRef.value) return;
  
  const valid = await passwordFormRef.value.validate();
  if (!valid) return;

  passwordLoading.value = true;

  try {
    // 调用修改密码接口
    await updatePassword({
      id: profileForm.value.id,
      password: passwordForm.value.password
    });
    ElMessage.success('密码修改成功，请重新登录');
    // 关闭弹窗并登出
    showPasswordDialog.value = false;
    await userStore.logout();
    // 跳转登录页
    router.push('/login');
  } catch (error: any) {
    ElMessage.error(error.msg || '密码修改失败，请稍后再试');
    console.error(error);
  } finally {
    passwordLoading.value = false;
  }
};
</script>

<style scoped lang="scss">
.user-profile-container {
  width: 100%;
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  background-color: var(--background);
  min-height: calc(100vh - 140px);

  .page-title {
    font-size: 24px;
    font-weight: 700;
    color: var(--text);
    margin-bottom: 20px;
    padding-bottom: 10px;
    border-bottom: 1px solid var(--border);
  }

  .profile-form {
    background-color: var(--card-background);
    padding: 30px;
    border-radius: 8px;
    box-shadow: var(--shadow-sm);
    border: 1px solid var(--border);

    .submit-btn-group {
      display: flex;
      gap: 16px;
      justify-content: flex-end;
      margin-top: 20px;
    }

    // 修复表单标签文字颜色
    :deep(.el-form-item__label) {
      color: var(--text);
      font-weight: 500;
    }

    // 修复个人资料页面输入框样式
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

      // 修复输入框长度提示文字颜色
      .el-input__count {
        background-color: transparent;
        color: var(--text-secondary);
        
        .el-input__count-inner {
          background-color: transparent;
          color: var(--text-secondary);
        }
      }
    }

    // 修复文本域样式
    :deep(.el-textarea) {
      .el-textarea__inner {
        background-color: var(--card-background);
        border: 1px solid var(--border);
        color: var(--text);
        box-shadow: none;
        
        &:hover {
          border-color: var(--primary);
        }
        
        &:focus {
          border-color: var(--primary);
          box-shadow: 0 0 0 1px var(--primary) inset;
        }
        
        &::placeholder {
          color: var(--text-placeholder);
        }
      }

      // 修复文本域长度提示文字颜色
      .el-input__count {
        background-color: transparent;
        color: var(--text-secondary);
        
        .el-input__count-inner {
          background-color: transparent;
          color: var(--text-secondary);
        }
      }
    }
  }

  .password-form {
    margin-top: 20px;

    // 修复密码弹窗中的表单标签文字颜色
    :deep(.el-form-item__label) {
      color: var(--text);
      font-weight: 500;
    }

    // 修复密码弹窗中的输入框样式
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

      // 修复密码输入框长度提示文字颜色
      .el-input__count {
        background-color: transparent;
        color: var(--text-secondary);
        
        .el-input__count-inner {
          background-color: transparent;
          color: var(--text-secondary);
        }
      }
    }
  }

  // 修复弹窗标题颜色
  :deep(.el-dialog) {
    background-color: var(--card-background);
    border: 1px solid var(--border);
    
    .el-dialog__header {
      border-bottom: 1px solid var(--border);
      
      .el-dialog__title {
        color: var(--text);
        font-weight: 600;
      }
    }
    
    .el-dialog__body {
      color: var(--text);
    }
  }
}
</style>