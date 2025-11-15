<template>
  <div class="strategy-list-container">
    <!-- 筛选栏 -->
    <StrategyFilter
      :initialParams="initialParams"
      @filterChange="handleFilterChange"
      @search="handleSearch"
      @sortChange="handleSortChange"
      ref="filterRef"
    />
    
    <!-- 攻略列表 -->
    <div class="strategy-card-list" v-if="strategyList.length > 0">
      <StrategyCard
        v-for="strategy in strategyList"
        :key="strategy.id"
        :strategy="strategy"
      />
    </div>
    
    <!-- 无数据提示 -->
    <div class="no-strategy" v-else>
      <el-icon class="no-strategy-icon"><Document /></el-icon>
      <p class="no-strategy-text">
        <span v-if="initialParams.sort === 'hotDesc'">暂无热榜数据</span>
        <span v-else>暂无符合条件的攻略，换个筛选条件试试吧～</span>
      </p>
    </div>
    
    <!-- 分页（热榜模式下隐藏） -->
    <Pagination
      v-if="total > 0 && initialParams.sort !== 'hotDesc'"
      :page-num="pageNum"
      :page-size="pageSize"
      :total="total"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElAlert } from 'element-plus';
import { Document } from '@element-plus/icons-vue';
import StrategyFilter from '@/components/strategy/StrategyFilter.vue';
import StrategyCard from '@/components/strategy/StrategyCard.vue';
import Pagination from '@/components/common/Pagination.vue';
import { getStrategyPage, getHotStrategies } from '@/api/strategy';
import type { StrategyPageQueryDTO, TravelStrategy } from '@/types/strategy';
import type { PageResult } from '@/types/common';

// 状态定义
const route = useRoute();
const router = useRouter();
const filterRef = ref<InstanceType<typeof StrategyFilter>>();
// 攻略列表
const strategyList = ref<TravelStrategy[]>([]);
// 分页参数
const pageNum = ref(1);
const pageSize = ref(15);
const total = ref(0);

/**
 * 初始筛选参数
 */
const initialParams = ref<StrategyPageQueryDTO>({
  categoryId: route.query.categoryId ? Number(route.query.categoryId) : 0,
  keyword: route.query.keyword ? String(route.query.keyword) : '',
  sort: route.query.sort ? (route.query.sort as any) : 'createTimeDesc',
  pageNum: 1,
  pageSize: 15
});

// 计算是否热榜模式
const isHotMode = computed(() => initialParams.value.sort === 'hotDesc');

/**
 * 获取攻略列表
 */
const getStrategyList = async () => {
  try {
    if (isHotMode.value) {
      // 热榜模式：直接调用 getHotStrategies 方法
      const res = await getHotStrategies(50);
      const resultData = res.data || res;
      strategyList.value = Array.isArray(resultData) ? resultData : [];
      total.value = strategyList.value.length;
    } else {
      // 普通模式：调用分页接口
      const params: StrategyPageQueryDTO = {
        categoryId: initialParams.value.categoryId,
        keyword: initialParams.value.keyword,
        sort: initialParams.value.sort,
        pageNum: pageNum.value,
        pageSize: pageSize.value
      };
      
      const res = await getStrategyPage(params);
      const resultData = res.data || res;
      const pageData = resultData as unknown as PageResult<TravelStrategy>;
      strategyList.value = pageData.records || [];
      total.value = pageData.total || 0;
    }
  } catch (error) {
    ElMessage.error('攻略列表加载失败，请稍后再试');
    console.error('攻略列表加载错误：', error);
  }
};

/**
 * 分类筛选改变事件
 */
const handleFilterChange = (params: { categoryId: number; pageNum: number }) => {
  initialParams.value.categoryId = params.categoryId;
  pageNum.value = params.pageNum;
  getStrategyList();
  // 更新路由query，保持筛选状态
  router.push({
    path: '/strategy/list',
    query: {
      ...route.query,
      categoryId: params.categoryId,
      pageNum: params.pageNum
    }
  });
};

/**
 * 关键词搜索事件
 */
const handleSearch = (params: { keyword: string; pageNum: number }) => {
  initialParams.value.keyword = params.keyword;
  pageNum.value = params.pageNum;
  getStrategyList();
  // 更新路由query
  router.push({
    path: '/strategy/list',
    query: {
      ...route.query,
      keyword: params.keyword,
      pageNum: params.pageNum
    }
  });
};

/**
 * 排序方式改变事件
 */
const handleSortChange = (params: { sort: string; pageNum: number }) => {
  initialParams.value.sort = params.sort as any;
  pageNum.value = params.pageNum;
  getStrategyList();
  // 更新路由query
  router.push({
    path: '/strategy/list',
    query: {
      ...route.query,
      sort: params.sort,
      pageNum: params.pageNum
    }
  });
};

/**
 * 分页大小改变事件
 */
const handleSizeChange = (size: number) => {
  pageSize.value = size;
  pageNum.value = 1;
  getStrategyList();
};

/**
 * 当前页码改变事件
 */
const handleCurrentChange = (num: number) => {
  pageNum.value = num;
  getStrategyList();
  // 更新路由query，保持分页状态
  router.push({
    path: '/strategy/list',
    query: {
      ...route.query,
      pageNum: num
    }
  });
};

// 初始化加载（页面挂载时执行）
onMounted(() => {
  getStrategyList();
});
</script>

<style scoped lang="scss">
.strategy-list-container {
  width: 100%;
  padding: 20px;
  background-color: var(--background);
  min-height: calc(100vh - 140px);
  
  // 攻略列表样式
  .strategy-card-list {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
    gap: 20px;
    margin-bottom: 20px;
  }
  
  // 无数据提示样式
  .no-strategy {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 300px;
    background-color: var(--card-background);
    border-radius: 8px;
    box-shadow: var(--shadow-sm);
    border: 1px solid var(--border);
    
    .no-strategy-icon {
      font-size: 64px;
      color: var(--text-light);
      margin-bottom: 16px;
    }
    
    .no-strategy-text {
      font-size: 16px;
      color: var(--text-light);
    }
  }
}

// 响应式样式
@media (max-width: 768px) {
  .strategy-card-list {
    grid-template-columns: 1fr !important;
  }
}
</style>