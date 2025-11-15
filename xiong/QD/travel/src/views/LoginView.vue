<template>
  <div class="login-page-container">
    <div class="login-left">
      <div class="login-logo">
        <h1>旅行攻略分享平台</h1>
        <p>分享你的旅行故事，发现精彩世界</p>
      </div>
      <div class="login-banner">
        <img src="@/assets/images/login.jpg" alt="登录Banner" class="banner-img" />
      </div>
    </div>
    <div class="login-right">
      <LoginForm @loginSuccess="handleLoginSuccess" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import LoginForm from '@/components/user/LoginForm.vue';
import { useAuth } from '@/composables/useAuth';
import { useUserStore } from '@/store/modules/userStore';

// 状态
const { isLogin } = useAuth();
const userStore = useUserStore();

// 登录成功处理
const handleLoginSuccess = () => {
  ElMessage.success('登录成功，即将跳转到首页');
  // 使用setTimeout确保状态更新完成
  setTimeout(() => {
    const redirect = new URLSearchParams(window.location.search).get('redirect') || '/';
    // 使用replace而不是href，避免产生历史记录
    window.location.replace(redirect);
  }, 1000);
};

onMounted(() => {
  // 已登录用户跳转首页 - 添加更严格的判断
  if (isLogin.value && userStore.userInfo) {
    // 添加延迟，确保路由守卫逻辑执行完毕
    setTimeout(() => {
      const redirect = new URLSearchParams(window.location.search).get('redirect') || '/';
      window.location.replace(redirect);
    }, 100);
  }
});
</script>

<style scoped lang="scss">
.login-page-container {
  display: flex;
  height: 70vh;
  background-color: var(--background);

  // 左侧样式
  .login-left {
    flex: 1;
    background: linear-gradient(135deg, var(--primary) 0%, #66b1ff 100%);
    color: #fff;
    padding: 40px;
    display: flex;
    flex-direction: column;
    justify-content: center;

    .login-logo {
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

    .login-banner {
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
  .login-right {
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
  .login-page-container {
    flex-direction: column;
    height: auto;

    .login-left {
      flex: none;
      text-align: center;

      .login-banner {
        margin: 0 auto;
      }
    }

    .login-right {
      max-width: 100%;
      padding: 40px 20px;
    }
  }
}
</style>