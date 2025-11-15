<template>
  <footer class="footer" :class="{ 'with-sidebar': true, 'sidebar-collapsed': isSidebarCollapsed }">
    <div class="footer-content">
      <div class="footer-logo">
        <h2>旅行攻略分享平台</h2>
        <p>分享你的旅行故事，发现精彩世界</p>
      </div>
      <div class="footer-links">
        <div class="link-group">
          <h3>快速链接</h3>
          <ul>
            <li><router-link to="/">首页</router-link></li>
            <li><router-link to="/strategy/list">发现</router-link></li>
            <li><span @click="handleFollowedStrategies">关注</span></li>
          </ul>
        </div>
        <div class="link-group">
          <h3>关于我们</h3>
          <ul>
            <li>平台介绍</li>
            <li>联系方式</li>
            <li>隐私政策</li>
          </ul>
        </div>
        <div class="link-group">
          <h3>帮助中心</h3>
          <ul>
            <li>使用指南</li>
            <li>常见问题</li>
            <li>意见反馈</li>
          </ul>
        </div>
      </div>
    </div>
    <div class="footer-copyright">
      <p>© 2025 旅行攻略分享平台 版权所有</p>
    </div>
  </footer>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useAuth } from '@/composables/useAuth';

// 定义Props
interface FooterProps {
  isSidebarCollapsed?: boolean;
}

const props = withDefaults(defineProps<FooterProps>(), {
  isSidebarCollapsed: false
});

// 状态
const router = useRouter();
const { isLogin } = useAuth();

// 处理关注点击
const handleFollowedStrategies = () => {
  if (!isLogin.value) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return;
  }
  router.push('/strategy/followed');
};
</script>

<style scoped lang="scss">
.footer {
  width: 100%;
  background-color: var(--footer-bg);
  border-top: 1px solid var(--border);
  padding: var(--spacing-lg) 0;
  margin-top: auto;
  transition: all 0.3s ease;

  // 有侧边栏时的样式
  &.with-sidebar {
    margin-left: var(--sidebar-width);
    width: calc(100% - var(--sidebar-width));

    // 侧边栏折叠时的样式
    &.sidebar-collapsed {
      margin-left: var(--sidebar-collapsed-width);
      width: calc(100% - var(--sidebar-collapsed-width));
    }
  }

  .footer-content {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 var(--content-padding);
    display: flex;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: var(--spacing-lg);

    .footer-logo {
      flex: 1;
      min-width: 200px;

      h2 {
        font-size: var(--font-size-lg);
        color: var(--primary);
        margin-bottom: var(--spacing-sm);
      }

      p {
        color: var(--text-secondary);
        font-size: var(--font-size-sm);
        line-height: 1.5;
      }
    }

    .footer-links {
      display: flex;
      gap: var(--spacing-xl);
      flex-wrap: wrap;

      .link-group {
        min-width: 120px;

        h3 {
          font-size: var(--font-size-md);
          color: var(--text);
          margin-bottom: var(--spacing-sm);
          font-weight: var(--font-weight-medium);
        }

        ul {
          list-style: none;

          li {
            margin-bottom: var(--spacing-xs);
            cursor: pointer;

            span {
              color: var(--text-secondary);
              text-decoration: none;
              font-size: var(--font-size-sm);
              transition: color var(--transition-normal);
              cursor: pointer;

              &:hover {
                color: var(--primary);
              }
            }

            a {
              color: var(--text-secondary);
              text-decoration: none;
              font-size: var(--font-size-sm);
              transition: color var(--transition-normal);

              &:hover {
                color: var(--primary);
              }
            }
          }
        }
      }
    }
  }

  .footer-copyright {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 var(--content-padding);
    text-align: center;
    color: var(--text-placeholder);
    font-size: var(--font-size-xs);
    padding-top: var(--spacing-sm);
    border-top: 1px solid var(--border);
    margin-top: var(--spacing-lg);
  }
}

// 响应式样式
@media (max-width: 1200px) {
  .footer.with-sidebar {
    margin-left: 180px;
    width: calc(100% - 180px);
    
    &.sidebar-collapsed {
      margin-left: var(--sidebar-collapsed-width);
      width: calc(100% - var(--sidebar-collapsed-width));
    }
    
    .footer-content,
    .footer-copyright {
      padding: 0 var(--content-padding-md);
    }
  }
}

@media (max-width: 992px) {
  .footer.with-sidebar {
    margin-left: 160px;
    width: calc(100% - 160px);
    
    &.sidebar-collapsed {
      margin-left: var(--sidebar-collapsed-width);
      width: calc(100% - var(--sidebar-collapsed-width));
    }
    
    .footer-content,
    .footer-copyright {
      padding: 0 var(--content-padding-sm);
    }
  }
}

@media (max-width: 768px) {
  .footer.with-sidebar {
    margin-left: 0;
    width: 100%;
    
    .footer-content,
    .footer-copyright {
      padding: 0 var(--content-padding-xs);
    }
    
    // 移动端侧边栏折叠状态
    &.sidebar-collapsed {
      margin-left: 0;
      width: 100%;
    }
  }

  .footer-content {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }

  .footer-links {
    justify-content: center;
  }
}
</style>