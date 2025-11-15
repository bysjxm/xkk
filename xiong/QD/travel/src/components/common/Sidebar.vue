<template>
  <div class="sidebar-container" :class="{ 'sidebar-collapsed': isCollapsed }">
    <!-- 简化的侧边栏头部 -->
    <div class="sidebar-header">
      <div class="sidebar-logo" @click="router.push('/')">
        <el-icon class="logo-icon"><Location /></el-icon>
        <span class="logo-text" v-if="!isCollapsed">旅行攻略</span>
      </div>
      <el-icon class="collapse-icon" @click="toggleCollapse">
        <Fold v-if="!isCollapsed" />
        <Expand v-else />
      </el-icon>
    </div>

    <!-- 侧边栏菜单 -->
    <div class="sidebar-menu">
      <div 
        v-for="item in menuItems" 
        :key="item.command"
        class="menu-item"
        :class="{ 'active': activeMenu === item.command }"
        @click="handleMenuClick(item)"
      >
        <el-icon class="menu-icon">
          <component :is="item.icon" />
        </el-icon>
        <span class="menu-text">{{ item.text }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import { 
  Location,
  User, 
  Document, 
  Pointer, 
  Star, 
  UserFilled, 
  Avatar, 
  View,
  Fold,
  Expand
} from '@element-plus/icons-vue';
import { useAuth } from '@/composables/useAuth';

// 定义Props
interface SidebarProps {
  isCollapsed?: boolean;
}

const props = withDefaults(defineProps<SidebarProps>(), {
  isCollapsed: false
});

// 定义事件
const emit = defineEmits<{
  (e: 'toggle', collapsed: boolean): void;
}>();

// 状态
const router = useRouter();
const route = useRoute();
const { isLogin, currentUser } = useAuth();

const activeMenu = ref('');

// 菜单配置
const menuItems = [
  { command: 'home', icon: User, text: '我的' },
  { command: 'strategies', icon: Document, text: '我的攻略' },
  { command: 'likes', icon: Pointer, text: '我的点赞' },
  { command: 'collections', icon: Star, text: '我的收藏' },
  { command: 'follow', icon: UserFilled, text: '我的关注' },
  { command: 'fan', icon: Avatar, text: '我的粉丝' },
  { command: 'followed', icon: View, text: '关注动态' }
];

// 切换侧边栏折叠状态
const toggleCollapse = () => {
  const newCollapsedState = !props.isCollapsed;
  emit('toggle', newCollapsedState);
};

// 处理菜单点击
const handleMenuClick = (item: any) => {
  if (!isLogin.value) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return;
  }

  const userId = currentUser.value?.id;
  if (!userId) return;

  activeMenu.value = item.command;

  switch (item.command) {
    case 'home':
      router.replace(`/user/home/${userId}`);
      break;
    case 'strategies':
      router.push('/user/strategies');
      break;
    case 'likes':
      router.push('/user/likes');
      break;
    case 'collections':
      router.push('/user/collections');
      break;
    case 'follow':
      router.push('/user/follow');
      break;
    case 'fan':
      router.push('/user/fan');
      break;
    case 'followed':
      router.push('/strategy/followed');
      break;
  }
};

// 根据当前路由设置激活菜单
const setActiveMenuFromRoute = () => {
  const path = route.path;
  if (path.includes('/user/home')) {
    const routeUserId = Number(route.params.id);
    const currentUserId = currentUser.value?.id;
    if (routeUserId === currentUserId) {
      activeMenu.value = 'home';
    } else {
      activeMenu.value = '';
    }
  } else if (path.includes('/user/strategies')) activeMenu.value = 'strategies';
  else if (path.includes('/user/likes')) activeMenu.value = 'likes';
  else if (path.includes('/user/collections')) activeMenu.value = 'collections';
  else if (path.includes('/user/follow')) activeMenu.value = 'follow';
  else if (path.includes('/user/fan')) activeMenu.value = 'fan';
  else if (path.includes('/strategy/followed')) activeMenu.value = 'followed';
  else activeMenu.value = '';
};

// 监听路由变化
onMounted(() => {
  setActiveMenuFromRoute();
});

// 监听路由变化，更新激活菜单
watch(
  () => route.path,
  () => {
    setActiveMenuFromRoute();
  }
);

// 监听用户信息变化
watch(
  () => currentUser.value,
  () => {
    setActiveMenuFromRoute();
  }
);
</script>

<style scoped lang="scss">
.sidebar-container {
  width: var(--sidebar-width);
  height: 100vh;
  background-color: var(--sidebar-bg);
  border-right: 1px solid var(--border);
  transition: all var(--transition-normal);
  position: fixed;
  left: 0;
  top: 0;
  z-index: 998;
  display: flex;
  flex-direction: column;
  overflow-y: auto;

  &.sidebar-collapsed {
    width: var(--sidebar-collapsed-width);

    .logo-text,
    .menu-text {
      display: none;
    }

    .collapse-icon {
      margin-left: 0;
    }
  }

  // 简化的侧边栏头部
  .sidebar-header {
    padding: var(--spacing-md);
    border-bottom: 1px solid var(--border);
    display: flex;
    align-items: center;
    justify-content: space-between;
    background-color: var(--sidebar-bg);
    height: 64px;
    position: sticky;
    top: 10%;
    z-index: 10;
    transition: background-color 0.3s ease;

    .sidebar-logo {
      display: flex;
      align-items: center;
      gap: var(--spacing-sm);
      cursor: pointer;
      transition: opacity var(--transition-normal);

      &:hover {
        opacity: 0.8;
      }

      .logo-icon {
        font-size: 24px;
        color: var(--primary);
      }

      .logo-text {
        font-size: var(--font-size-lg);
        font-weight: var(--font-weight-bold);
        color: var(--primary);
        white-space: nowrap;
      }
    }

    .collapse-icon {
      font-size: 16px;
      color: var(--text-secondary);
      cursor: pointer;
      transition: color var(--transition-normal);
      flex-shrink: 0;

      &:hover {
        color: var(--primary);
      }
    }
  }

  // 侧边栏菜单
  .sidebar-menu {
    flex: 1;
    padding: var(--spacing-md) 0;
    overflow-y: auto;
    margin-top: 70px;

    .menu-item {
      display: flex;
      align-items: center;
      padding: var(--spacing-md) var(--spacing-lg);
      cursor: pointer;
      transition: all var(--transition-normal);
      margin: var(--spacing-xs) 0;
      color: var(--text);

      &:hover {
        background-color: var(--primary-light);
        color: var(--primary);
      }

      &.active {
        background-color: var(--primary-light);
        color: var(--primary);
        border-right: 3px solid var(--primary);
      }

      .menu-icon {
        font-size: 18px;
        margin-right: var(--spacing-md);
        flex-shrink: 0;
      }

      .menu-text {
        font-size: var(--font-size-md);
        font-weight: var(--font-weight-medium);
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
    }
  }
}

// 响应式样式
@media (max-width: 1200px) {
  .sidebar-container {
    width: 180px;
    
    &.sidebar-collapsed {
      width: var(--sidebar-collapsed-width);
    }
  }
}

@media (max-width: 992px) {
  .sidebar-container {
    width: 160px;
    
    &.sidebar-collapsed {
      width: var(--sidebar-collapsed-width);
    }
  }
}

@media (max-width: 768px) {
  .sidebar-container {
    transform: translateX(-100%);
    width: var(--sidebar-width);

    &.sidebar-collapsed {
      transform: translateX(0);
      width: var(--sidebar-collapsed-width);
    }

    &:not(.sidebar-collapsed) {
      transform: translateX(0);
      width: var(--sidebar-width);
    }
  }
}
</style>