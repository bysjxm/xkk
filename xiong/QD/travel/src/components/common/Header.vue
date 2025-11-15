<template>
  <header class="app-header">
    <div class="header-container">
      <!-- Logo -->
      <div class="header-logo" @click="$router.push('/')">
        <h1>旅行攻略分享平台</h1>
      </div>

      <!-- 导航菜单 -->
      <nav class="header-nav">
        <router-link to="/" class="nav-item">首页</router-link>
        <router-link to="/strategy/list" class="nav-item">发现</router-link>
        <span 
          class="nav-item" 
          :class="{ 'router-link-active': isFollowedActive }"
          @click="handleFollowedStrategies"
        >
          关注
        </span>
      </nav>

      <!-- 用户操作区 -->
      <div class="header-actions">
        <!-- 主题切换按钮 -->
        <el-tooltip :content="isDark ? '切换到浅色主题' : '切换到深色主题'">
          <el-button 
            type="text" 
            class="theme-toggle-btn"
            @click="$emit('toggle-theme')"
          >
            <el-icon v-if="isDark" class="theme-icon"><Sunny /></el-icon>
            <el-icon v-else class="theme-icon"><Moon /></el-icon>
          </el-button>
        </el-tooltip>

        <!-- 未登录状态 -->
        <template v-if="!isLogin">
          <el-button type="text" @click="$router.push('/login')">登录</el-button>
          <el-button type="primary" @click="$router.push('/register')">注册</el-button>
        </template>

        <!-- 已登录状态 -->
        <template v-else>
          <!-- 用户头像下拉菜单 -->
          <el-dropdown @command="handleUserCommand" class="user-dropdown">
            <div class="user-avatar">
              <img :src="currentUser?.avatar" alt="用户头像" class="avatar-img" />
              <span class="username">{{ currentUser?.username }}</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile" :icon="Edit">
                  个人资料
                </el-dropdown-item>
                <el-dropdown-item divided command="logout" :icon="SwitchButton">
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage, ElMessageBox, ElDropdown, ElDropdownMenu, ElDropdownItem, ElButton, ElIcon, ElTooltip } from 'element-plus';
import { Edit, SwitchButton, ArrowDown, Sunny, Moon } from '@element-plus/icons-vue';
import { useAuth } from '@/composables/useAuth';
import { useUserStore } from '@/store/modules/userStore';
import { useTheme } from '@/composables/useTheme';

// 定义事件
defineEmits(['toggle-theme']);

// 状态
const router = useRouter();
const route = useRoute();
const { isLogin, currentUser } = useAuth();
const userStore = useUserStore();
const { isDark } = useTheme();

// 计算关注按钮的激活状态
const isFollowedActive = computed(() => {
  return route.path === '/strategy/followed';
});

// 处理关注点击
const handleFollowedStrategies = () => {
  if (!isLogin.value) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return;
  }
  router.push('/strategy/followed');
};

// 用户菜单命令处理
const handleUserCommand = async (command: string) => {
  switch (command) {
    case 'profile':
      router.push('/user/profile');
      break;
    case 'logout':
      await handleLogout();
      break;
  }
};

// 退出登录处理
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要退出登录吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );
    
    await userStore.logout();
    ElMessage.success('退出登录成功');
    router.push('/');
  } catch (error: any) {
    if (error === 'cancel') {
      return;
    }
    ElMessage.error('退出登录失败，请稍后再试');
    console.error('退出登录失败：', error);
  }
};
</script>

<style scoped lang="scss">
.app-header {
  background-color: var(--header-bg);
  box-shadow: var(--shadow-sm);
  position: sticky;
  top: 0;
  z-index: 1000;
  transition: background-color 0.3s ease;

  .header-container {
    display: flex;
    align-items: center;
    justify-content: space-between;
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 20px;
    height: var(--header-height);

    // Logo样式
    .header-logo {
      cursor: pointer;

      h1 {
        font-size: 20px;
        font-weight: 700;
        color: var(--primary);
        margin: 0;
      }
    }

    // 导航菜单样式
    .header-nav {
      display: flex;
      gap: 32px;

      .nav-item {
        color: var(--text);
        text-decoration: none;
        font-size: 16px;
        font-weight: 500;
        padding: 8px 0;
        position: relative;
        transition: color 0.3s ease;
        cursor: pointer;

        &:hover {
          color: var(--primary);
        }

        // 手动管理关注按钮的激活样式
        &.router-link-active {
          color: var(--primary);

          &::after {
            content: '';
            position: absolute;
            bottom: 0;
            left: 0;
            width: 100%;
            height: 2px;
            background-color: var(--primary);
            border-radius: 1px;
          }
        }
      }
    }

    // 用户操作区样式
    .header-actions {
      display: flex;
      align-items: center;
      gap: 16px;

      // 主题切换按钮
      .theme-toggle-btn {
        color: var(--text);
        padding: 8px;
        border-radius: 50%;
        
        &:hover {
          background-color: var(--primary-light);
          color: var(--primary);
        }
        
        .theme-icon {
          font-size: 18px;
        }
      }

      // 用户下拉菜单样式
      .user-dropdown {
        cursor: pointer;

        .user-avatar {
          display: flex;
          align-items: center;
          gap: 8px;
          padding: 4px 8px;
          border-radius: 4px;
          transition: background-color 0.3s ease;

          &:hover {
            background-color: var(--primary-light);
          }

          .avatar-img {
            width: 32px;
            height: 32px;
            border-radius: 50%;
            object-fit: cover;
          }

          .username {
            font-size: 14px;
            color: var(--text);
            max-width: 100px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }

          .dropdown-icon {
            color: var(--text-light);
            font-size: 12px;
          }
        }
      }
    }
  }
}

// 响应式样式
@media (max-width: 768px) {
  .header-container {
    padding: 0 16px !important;

    .header-nav {
      gap: 16px !important;

      .nav-item {
        font-size: 14px !important;
      }
    }

    .username {
      display: none !important;
    }
  }
}
</style>