<template>
  <div id="app" :class="themeClass">
    <!-- 侧边栏组件 -->
    <Sidebar :is-collapsed="isSidebarCollapsed" @toggle="handleSidebarToggle" />

    <!-- 头部组件 -->
    <Header @toggle-theme="handleToggleTheme" />

    <!-- 主内容区域 -->
    <main class="app-main" :class="{ 'with-sidebar': true, 'sidebar-collapsed': isSidebarCollapsed }">
      <div class="main-content">
        <router-view />
      </div>
    </main>

    <!-- 底部组件 -->
    <Footer :is-sidebar-collapsed="isSidebarCollapsed" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue';
import Header from '@/components/common/Header.vue';
import Footer from '@/components/common/Footer.vue';
import Sidebar from '@/components/common/Sidebar.vue';
import { useTheme } from '@/composables/useTheme';

// 主题管理
const { isDark, toggleTheme } = useTheme();

// 侧边栏折叠状态
const isSidebarCollapsed = ref(false);

// 计算主题类名
const themeClass = computed(() => {
  return isDark.value ? 'theme-dark' : 'theme-light';
});

// 处理侧边栏切换
const handleSidebarToggle = (collapsed: boolean) => {
  isSidebarCollapsed.value = collapsed;
};

// 处理主题切换
const handleToggleTheme = () => {
  toggleTheme();
};
</script>

<style scoped lang="scss">
#app {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  position: relative;
  transition: background-color 0.3s ease;
}

.app-main {
  flex: 1;
  width: 100%;
  margin: 0 auto;
  padding: 20px 0;
  transition: all 0.3s ease;

  // 主内容容器
  .main-content {
    width: 100%;
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 20px;
  }

  // 有侧边栏时的样式
  &.with-sidebar {
    margin-left: var(--sidebar-width);
    width: calc(100% - var(--sidebar-width));
    
    .main-content {
      max-width: none;
      padding: 0 var(--content-padding);
    }

    // 侧边栏折叠时的样式
    &.sidebar-collapsed {
      margin-left: var(--sidebar-collapsed-width);
      width: calc(100% - var(--sidebar-collapsed-width));
    }
  }
}

// 响应式样式
@media (max-width: 1200px) {
  .app-main.with-sidebar {
    margin-left: 180px;
    width: calc(100% - 180px);
    
    &.sidebar-collapsed {
      margin-left: var(--sidebar-collapsed-width);
      width: calc(100% - var(--sidebar-collapsed-width));
    }
    
    .main-content {
      padding: 0 var(--content-padding-md);
    }
  }
}

@media (max-width: 992px) {
  .app-main.with-sidebar {
    margin-left: 160px;
    width: calc(100% - 160px);
    
    &.sidebar-collapsed {
      margin-left: var(--sidebar-collapsed-width);
      width: calc(100% - var(--sidebar-collapsed-width));
    }
    
    .main-content {
      padding: 0 var(--content-padding-sm);
    }
  }
}

@media (max-width: 768px) {
  .app-main.with-sidebar {
    margin-left: 0;
    width: 100%;
    
    .main-content {
      padding: 0 var(--content-padding-xs);
    }
    
    // 移动端侧边栏折叠状态
    &.sidebar-collapsed {
      margin-left: 0;
      width: 100%;
    }
  }
}
</style>