<template>
  <div class="user-home-container">
    <!-- 头部组件 -->
    <UserHomeHeader
      v-if="userHomeData"
      :userInfo="userHomeData"
      :isOwnPage="isOwnPage"
      @tabChange="handleTabChange"
      @followChange="handleFollowChange"
      ref="headerRef"
    />

    <!-- 内容区域 -->
    <div class="content-container" v-if="userHomeData">
      <!-- 自己的攻略 -->
      <div class="content-section" v-if="activeTab === 'own'">
        <div class="section-header">
          <h2 class="section-title">
            {{ isOwnPage ? '我的攻略' : 'TA的攻略' }}
            <span v-if="userHomeData.ownStrategyCount !== undefined" class="count-badge">
              ({{ userHomeData.ownStrategyCount }}个)
            </span>
          </h2>
          <el-button type="primary" size="small" @click="$router.push('/strategy/create')" v-if="isOwnPage">
            <el-icon><Plus /></el-icon>
            发布攻略
          </el-button>
        </div>
        <div class="strategy-list" v-if="userHomeData.ownStrategies?.records?.length > 0">
          <StrategyCard
            v-for="strategy in userHomeData.ownStrategies.records"
            :key="strategy.id"
            :strategy="strategy"
          />
        </div>
        <div class="no-data" v-else>
          <el-icon class="no-data-icon"><Document /></el-icon>
          <p class="no-data-text">{{ isOwnPage ? '还没有发布攻略，快去发布你的第一篇攻略吧～' : '该用户还没有发布攻略' }}</p>
        </div>
        <!-- 分页 -->
        <Pagination
          v-if="userHomeData.ownStrategies?.total > 0"
          :page-num="ownPageNum"
          :page-size="ownPageSize"
          :total="userHomeData.ownStrategies.total"
          @size-change="handleOwnSizeChange"
          @current-change="handleOwnCurrentChange"
        />
      </div>

      <!-- 点赞的攻略 -->
      <div class="content-section" v-else-if="activeTab === 'liked'">
        <div class="section-header">
          <h2 class="section-title">
            {{ isOwnPage ? '点赞的攻略' : 'TA点赞的攻略' }}
            <span v-if="userHomeData.likeStrategyCount !== undefined" class="count-badge">
              ({{ userHomeData.likeStrategyCount }}个)
            </span>
          </h2>
        </div>
        <div class="strategy-list" v-if="userHomeData.likedStrategies?.records?.length > 0">
          <StrategyCard
            v-for="strategy in userHomeData.likedStrategies.records"
            :key="strategy.id"
            :strategy="strategy"
          />
        </div>
        <div class="no-data" v-else>
          <el-icon class="no-data-icon"><Star /></el-icon>
          <p class="no-data-text">{{ isOwnPage ? '还没有点赞过攻略，快去点赞喜欢的攻略吧～' : '该用户还没有点赞过攻略' }}</p>
        </div>
        <!-- 分页 -->
        <Pagination
          v-if="userHomeData.likedStrategies?.total > 0"
          :page-num="likedPageNum"
          :page-size="likedPageSize"
          :total="userHomeData.likedStrategies.total"
          @size-change="handleLikedSizeChange"
          @current-change="handleLikedCurrentChange"
        />
      </div>

      <!-- 收藏的攻略 -->
      <div class="content-section" v-else-if="activeTab === 'collected'">
        <div class="section-header">
          <h2 class="section-title">
            {{ isOwnPage ? '收藏的攻略' : 'TA收藏的攻略' }}
            <span v-if="userHomeData.collectStrategyCount !== undefined" class="count-badge">
              ({{ userHomeData.collectStrategyCount }}个)
            </span>
          </h2>
        </div>
        <div class="strategy-list" v-if="userHomeData.collectedStrategies?.records?.length > 0">
          <StrategyCard
            v-for="strategy in userHomeData.collectedStrategies.records"
            :key="strategy.id"
            :strategy="strategy"
          />
        </div>
        <div class="no-data" v-else>
          <el-icon class="no-data-icon"><Star /></el-icon>
          <p class="no-data-text">{{ isOwnPage ? '还没有收藏攻略，快去收藏喜欢的攻略吧～' : '该用户还没有收藏攻略' }}</p>
        </div>
        <!-- 分页 -->
        <Pagination
          v-if="userHomeData.collectedStrategies?.total > 0"
          :page-num="collectedPageNum"
          :page-size="collectedPageSize"
          :total="userHomeData.collectedStrategies.total"
          @size-change="handleCollectedSizeChange"
          @current-change="handleCollectedCurrentChange"
        />
      </div>
    </div>

    <!-- 加载状态 -->
    <div class="loading-container" v-else>
      <el-skeleton :rows="10" animated />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue';
import { ElMessage, ElButton, ElSkeleton } from 'element-plus';
import { Plus, Document, Star } from '@element-plus/icons-vue';
import { useRoute } from 'vue-router';
import UserHomeHeader from '@/components/user/UserHomeHeader.vue';
import StrategyCard from '@/components/strategy/StrategyCard.vue';
import Pagination from '@/components/common/Pagination.vue';
import { getUserHomeData } from '@/api/user';
import type { UserHomeVO, UserHomeQueryDTO } from '@/types/user';
import { useAuth } from '@/composables/useAuth';

// 状态
const route = useRoute();
const headerRef = ref<InstanceType<typeof UserHomeHeader>>();
const { currentUser } = useAuth();
const targetUserId = ref(Number(route.params.id));
const userHomeData = ref<UserHomeVO | null>(null);
const activeTab = ref('own');
// 分页参数
const ownPageNum = ref(1);
const ownPageSize = ref(20);
const likedPageNum = ref(1);
const likedPageSize = ref(20);
const collectedPageNum = ref(1);
const collectedPageSize = ref(20);
// 是否为当前用户自己的主页
const isOwnPage = computed(() => {
  return currentUser.value?.id === targetUserId.value;
});

// 获取个人主页数据
const getHomeData = async () => {
  try {
    const params: UserHomeQueryDTO = {
      targetUserId: targetUserId.value,
      ownPageNum: ownPageNum.value,
      ownPageSize: ownPageSize.value,
      likedPageNum: likedPageNum.value,
      likedPageSize: likedPageSize.value,
      collectedPageNum: collectedPageNum.value,
      collectedPageSize: collectedPageSize.value
    };
    const res = await getUserHomeData(params);
    // 处理API响应数据
    userHomeData.value = res.data || res;
  } catch (error) {
    ElMessage.error('个人主页数据加载失败，请稍后再试');
    console.error(error);
  }
};

// 初始化加载
onMounted(() => {
  getHomeData();
});

// 监听路由参数变化
watch(
  () => route.params.id,
  (newId) => {
    if (newId) {
      targetUserId.value = Number(newId);
      // 重置分页参数
      ownPageNum.value = 1;
      likedPageNum.value = 1;
      collectedPageNum.value = 1;
      getHomeData();
    }
  }
);

// Tab切换
const handleTabChange = (tabName: string) => {
  activeTab.value = tabName;
};

// 关注状态变化 - 重新获取数据
const handleFollowChange = () => {
  getHomeData();
};

// 自己的攻略分页事件
const handleOwnSizeChange = (size: number) => {
  ownPageSize.value = size;
  ownPageNum.value = 1;
  getHomeData();
};

const handleOwnCurrentChange = (num: number) => {
  ownPageNum.value = num;
  getHomeData();
};

// 点赞的攻略分页事件
const handleLikedSizeChange = (size: number) => {
  likedPageSize.value = size;
  likedPageNum.value = 1;
  getHomeData();
};

const handleLikedCurrentChange = (num: number) => {
  likedPageNum.value = num;
  getHomeData();
};

// 收藏的攻略分页事件
const handleCollectedSizeChange = (size: number) => {
  collectedPageSize.value = size;
  collectedPageNum.value = 1;
  getHomeData();
};

const handleCollectedCurrentChange = (num: number) => {
  collectedPageNum.value = num;
  getHomeData();
};
</script>

<style scoped lang="scss">
.user-home-container {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  background-color: var(--background);
  min-height: calc(100vh - 140px);

  // 内容区域样式
  .content-container {
    background-color: var(--card-background);
    border-radius: 8px;
    padding: 20px;
    box-shadow: var(--shadow-sm);
    border: 1px solid var(--border);

    .content-section {
      margin-bottom: 20px;

      .section-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 20px;
      }

      .section-title {
        font-size: 18px;
        font-weight: 500;
        color: var(--text);
        display: flex;
        align-items: center;
        gap: 8px;

        .count-badge {
          font-size: 14px;
          color: var(--primary);
          font-weight: 400;
          background-color: var(--primary-light);
          padding: 2px 8px;
          border-radius: 12px;
        }
      }

      .strategy-list {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
        gap: 20px;
        margin-bottom: 20px;
      }

      .no-data {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        height: 300px;
        color: var(--text-light);

        .no-data-icon {
          font-size: 64px;
          margin-bottom: 16px;
        }

        .no-data-text {
          font-size: 16px;
        }
      }
    }
  }

  // 加载状态样式
  .loading-container {
    background-color: var(--card-background);
    border-radius: 8px;
    padding: 20px;
    box-shadow: var(--shadow-sm);
    border: 1px solid var(--border);
  }
}

// 响应式样式
@media (max-width: 768px) {
  .content-container {
    .strategy-list {
      grid-template-columns: 1fr !important;
    }
  }
}
</style>