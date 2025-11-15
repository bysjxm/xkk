<template>
  <div class="followed-strategies-container">
    <div class="page-header">
      <h1>关注动态</h1>
    </div>

    <!-- 攻略列表 -->
    <div class="strategies-section">
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="6" animated />
      </div>

      <div v-else-if="strategyList.length === 0" class="empty-container">
        <el-empty description="暂无关注的攻略">
          <template #description>
            <p>暂无内容</p>
            <p class="empty-tip">去发现一些有趣的旅行者吧！</p>
          </template>
          <el-button type="primary" @click="$router.push('/strategy/list')">
            浏览攻略
          </el-button>
        </el-empty>
      </div>

      <div v-else class="strategy-list">
        <StrategyCard
          v-for="strategy in strategyList"
          :key="strategy.id"
          :strategy="strategy"
          class="strategy-item"
        />
      </div>
    </div>

    <!-- 分页 -->
    <Pagination
      v-if="total > 0"
      :page-num="pageNum"
      :page-size="pageSize"
      :total="total"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage, ElSkeleton, ElEmpty, ElButton } from 'element-plus';
import StrategyCard from '@/components/strategy/StrategyCard.vue';
import Pagination from '@/components/common/Pagination.vue';
import { getFollowedStrategies } from '@/api/strategy';
import type { TravelStrategy } from '@/types/strategy';
import type { PageResult } from '@/types/common';

// 状态定义
const loading = ref(true);
const strategyList = ref<TravelStrategy[]>([]);
const pageNum = ref(1);
const pageSize = ref(15);
const total = ref(0);

/**
 * 加载关注的人的攻略列表
 */
const loadFollowedStrategies = async () => {
  loading.value = true;
  try {
    const res = await getFollowedStrategies({
      pageNum: pageNum.value,
      pageSize: pageSize.value
    });
    
    // 正确处理API响应格式
    let pageData;
    if (res && (res as any).data) {
      pageData = (res as any).data as PageResult<TravelStrategy>;
    } else {
      pageData = res as unknown as PageResult<TravelStrategy>;
    }
    
    strategyList.value = pageData.records || [];
    total.value = pageData.total || 0;
    
  } catch (error: any) {
    console.error('加载关注攻略失败:', error);
    ElMessage.error(error.message || '加载失败，请稍后重试');
    strategyList.value = [];
    total.value = 0;
  } finally {
    loading.value = false;
  }
};

/**
 * 每页条数改变事件
 */
const handleSizeChange = (size: number) => {
  pageSize.value = size;
  pageNum.value = 1;
  loadFollowedStrategies();
};

/**
 * 当前页码改变事件
 */
const handleCurrentChange = (num: number) => {
  pageNum.value = num;
  loadFollowedStrategies();
};

// 初始化加载
onMounted(() => {
  loadFollowedStrategies();
});
</script>

<style scoped lang="scss">
.followed-strategies-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  background-color: var(--background);
  min-height: calc(100vh - 140px);

  .page-header {
    h1 {
      font-size: 24px;
      font-weight: 700;
      color: var(--text);
      margin-bottom: 20px;
      padding-bottom: 10px;
      border-bottom: 1px solid var(--border);
    }
  }

  .strategies-section {
    min-height: 400px;

    .loading-container {
      padding: 40px 0;
      background-color: var(--card-background);
      border-radius: 8px;
      padding: 20px;
    }

    .empty-container {
      padding: 80px 0;
      background-color: var(--card-background);
      border-radius: 8px;
      margin-bottom: 20px;

      .empty-tip {
        margin-top: 8px;
        font-size: 14px;
        color: var(--text-light);
      }
    }

    .strategy-list {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
      gap: 24px;
      margin-bottom: 40px;

      .strategy-item {
        transition: transform 0.3s ease;

        &:hover {
          transform: translateY(-4px);
        }
      }
    }
  }
}

// 响应式样式
@media (max-width: 768px) {
  .followed-strategies-container {
    padding: 16px;

    .page-header {
      h1 {
        font-size: 24px;
      }
    }

    .strategy-list {
      grid-template-columns: 1fr !important;
      gap: 16px !important;
    }
  }
}
</style>