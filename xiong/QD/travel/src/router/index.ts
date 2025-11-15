import { createRouter, createWebHistory } from 'vue-router';
import { setupRouterGuard } from './guard';

// 路由配置
const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/HomeView.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginView.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/RegisterView.vue')
  },
  // 攻略相关路由
  {
    path: '/strategy/list',
    name: 'StrategyList',
    component: () => import('@/views/strategy/StrategyListView.vue')
  },
  {
    path: '/strategy/detail/:id',
    name: 'StrategyDetail',
    component: () => import('@/views/strategy/StrategyDetailView.vue'),
    props: true // 路由参数映射为组件props
  },
  {
    path: '/strategy/create',
    name: 'StrategyCreate',
    component: () => import('@/views/strategy/StrategyCreateView.vue')
  },
  {
    path: '/strategy/edit/:id',
    name: 'StrategyEdit',
    component: () => import('@/views/strategy/StrategyEditView.vue'),
    props: true
  },
  // 关注的人的攻略列表
  {
    path: '/strategy/followed',
    name: 'FollowedStrategies',
    component: () => import('@/views/strategy/FollowedStrategiesView.vue')
  },
  // 用户相关路由
  {
    path: '/user/home/:id',
    name: 'UserHome',
    component: () => import('@/views/user/UserHomeView.vue'),
    props: true
  },
  {
    path: '/user/profile',
    name: 'UserProfile',
    component: () => import('@/views/user/UserProfileView.vue')
  },
  {
    path: '/user/strategies',
    name: 'UserStrategies',
    component: () => import('@/views/user/UserStrategiesView.vue')
  },
  {
  path: '/user/likes',
  name: 'UserLikes',
  component: () => import('@/views/user/UserLikesView.vue')
  },
  {
    path: '/user/collections',
    name: 'UserCollections',
    component: () => import('@/views/user/UserCollectionsView.vue')
  },
  {
    path: '/user/follow',
    name: 'Follow',
    component: () => import('@/views/user/FollowView.vue')
  },
  {
    path: '/user/fan',
    name: 'Fan',
    component: () => import('@/views/user/FanView.vue')
  },
  // 404页面
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFoundView.vue')
  }
];

// 创建路由实例
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
});

// 注册路由守卫
setupRouterGuard(router);

export default router;