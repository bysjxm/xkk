<template>
  <div class="register-page-container">
    <div class="register-left">
      <div class="register-logo">
        <h1>旅行攻略分享平台</h1>
        <p>加入我们，开启旅行分享之旅</p>
      </div>
      <div class="register-banner">
        <img src="@/assets/images/register.jpg" alt="注册Banner" class="banner-img" />
      </div>
    </div>
    <div class="register-right">
      <RegisterForm @registerSuccess="handleRegisterSuccess" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import RegisterForm from '@/components/user/RegisterForm.vue';
import { useAuth } from '@/composables/useAuth';

// 状态
const { isLogin } = useAuth();

// 注册成功处理
const handleRegisterSuccess = () => {
  ElMessage.success('注册成功，即将跳转到登录页');
};

// 已登录用户跳转首页
if (isLogin.value) {
  window.location.href = '/';
}
</script>

<style scoped lang="scss">
.register-page-container {
  display: flex;
  height: 70vh;
  background-color: var(--background);

  // 左侧样式
  .register-left {
    flex: 1;
    background: linear-gradient(135deg, var(--success) 0%, #85ce61 100%);
    color: #fff;
    padding: 40px;
    display: flex;
    flex-direction: column;
    justify-content: center;

    .register-logo {
      margin-bottom: 20px;

      h1 {
        font-size: 32px;
        font-weight: 700;
        margin-bottom: 16px;
      }

      p {
        font-size: 18px;
        opacity: 0.9;
      }
    }

    .register-banner {
      width: 100%;
      max-width: 500px;

      .banner-img {
        width: 100%;
        height: auto;
        border-radius: 8px;
        box-shadow: var(--shadow-md);
      }
    }
  }

  // 右侧样式
  .register-right {
    width: 100%;
    max-width: 500px;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 40px;
    background-color: var(--background);
  }
}

// 响应式样式
@media (max-width: 992px) {
  .register-page-container {
    flex-direction: column;
    height: auto;

    .register-left {
      flex: none;
      text-align: center;

      .register-banner {
        margin: 0 auto;
      }
    }

    .register-right {
      max-width: 100%;
      padding: 40px 20px;
    }
  }
}
</style>