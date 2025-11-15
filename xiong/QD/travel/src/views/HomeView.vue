<template>
  <div class="home-container">
    <!-- 头部Banner -->
    <div class="home-banner">
      <el-carousel height="400px" indicator-position="outside" :interval="1500">
        <el-carousel-item v-for="(item, index) in bannerList" :key="index">
          <img :src="item.imageUrl" alt="Banner图" class="banner-img" />
        </el-carousel-item>
      </el-carousel>
    </div>
    <!-- 分类导航 -->
    <div class="category-nav">
      <h2 class="section-title">攻略分类</h2>
      <div class="category-list">
        <div
          class="category-item"
          v-for="category in categoryList"
          :key="(category as any).id"
          @click="$router.push(`/strategy/list?categoryId=${(category as any).id}`)"
        >
          <div class="category-icon">
            <el-icon class="icon"><Menu /></el-icon>
          </div>
          <span class="category-name">{{ (category as any).name }}</span>
        </div>
      </div>
    </div>
    <!-- 热门攻略 -->
    <div class="hot-strategy-section">
      <div class="section-header">
        <h2 class="section-title">热门攻略</h2>
        <el-button type="text" @click="$router.push('/strategy/list?sort=likeDesc')">更多</el-button>
      </div>
      <div class="hot-strategy-list">
        <StrategyCard
          v-for="strategy in hotStrategyList"
          :key="strategy.id"
          :strategy="strategy"
        />
      </div>
    </div>
    <!-- 最新攻略 -->
    <div class="latest-strategy-section">
      <div class="section-header">
        <h2 class="section-title">最新发布</h2>
        <el-button type="text" @click="$router.push('/strategy/list?sort=createTimeDesc')">更多</el-button>
      </div>
      <div class="latest-strategy-list">
        <StrategyCard
          v-for="strategy in latestStrategyList"
          :key="strategy.id"
          :strategy="strategy"
        />
      </div>
      <!-- 分页 -->
      <Pagination
        :page-num="pageNum"
        :page-size="pageSize"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElCarousel, ElCarouselItem, ElButton, ElMessage } from 'element-plus';
import { Menu } from '@element-plus/icons-vue';
import StrategyCard from '@/components/strategy/StrategyCard.vue';
import Pagination from '@/components/common/Pagination.vue';
import { useCategoryStore } from '@/store/modules/categoryStore';
import { useStrategyStore } from '@/store/modules/strategyStore';
import { getStrategyPage } from '@/api/strategy';
import type { StrategyPageQueryDTO, TravelStrategy} from '@/types/strategy';
import type { PageResult } from '@/types/common';
import type { Category } from '@/types/category';

// 状态定义
const categoryStore = useCategoryStore();
const strategyStore = useStrategyStore();
// Banner数据
const bannerList = ref([
  { imageUrl: '/upload/banner/banner1.jpg' },
  { imageUrl: '/upload/banner/banner2.jpg' },
  { imageUrl: '/upload/banner/banner3.jpg' },
  { imageUrl: '/upload/banner/banner4.jpg' },
  { imageUrl: '/upload/banner/banner5.jpg' },
  { imageUrl: '/upload/banner/banner6.jpg' }
]);
// 分类列表
const categoryList = ref<Category[]>([]);
// 热门攻略列表
const hotStrategyList = ref<TravelStrategy[]>([]);
// 最新攻略列表（核心修复区域）
const latestStrategyList = ref<TravelStrategy[]>([]);
// 分页参数
const pageNum = ref(1);
const pageSize = ref(15);
const total = ref(0);

/**
 * 获取分类列表
 */
const getCategoryList = async () => {
  try {
    const res = await categoryStore.getCategoryList();
    categoryList.value = res as unknown as Category[];
  } catch (error) {
    ElMessage.error('分类加载失败');
    console.error(error);
  }
};

/**
 * 获取热门攻略
 */
const getHotStrategies = async () => {
  try {
    const res = await strategyStore.getHotStrategies(10);
    hotStrategyList.value = res as unknown as TravelStrategy[];
  } catch (error) {
    ElMessage.error('热门攻略加载失败');
    console.error(error);
  }
};

/**
 * 获取最新攻略（修复响应数据解析逻辑）
 * 核心修复：后端返回Result格式（{code:200, msg:"", data: 分页数据}），需先提取res.data
 */
const getLatestStrategies = async () => {
  try {
    const params: StrategyPageQueryDTO = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      sort: 'createTimeDesc' // 最新发布：按创建时间降序
    };
    // 调用攻略分页接口
    const res = await getStrategyPage(params);
    // 关键步骤：提取Result中的data（分页数据实际存在于res.data中）
    const resultData = res.data || res;
    // 转换为分页结果类型
    const pageData = resultData as unknown as PageResult<TravelStrategy>;
    // 赋值攻略列表（加空数组兜底，避免undefined导致渲染异常）
    latestStrategyList.value = pageData.records || [];
    // 赋值总条数（加0兜底）
    total.value = pageData.total || 0;
  } catch (error) {
    ElMessage.error('最新攻略加载失败');
    console.error('最新攻略加载错误：', error);
  }
};

/**
 * 分页大小改变事件
 */
const handleSizeChange = (size: number) => {
  pageSize.value = size;
  pageNum.value = 1; // 重置为第一页
  getLatestStrategies();
};

/**
 * 当前页码改变事件
 */
const handleCurrentChange = (num: number) => {
  pageNum.value = num;
  getLatestStrategies();
};

// 初始化加载（页面挂载时执行）
onMounted(() => {
  getCategoryList();
  getHotStrategies();
  getLatestStrategies();
});
</script>

<style scoped lang="scss">
.home-container {
  width: 100%;
  padding: 20px 0;
  background-color: var(--background);
  
  // Banner样式
  .home-banner {
    margin-bottom: 30px;
    .banner-img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    :deep(.el-carousel__indicators--outside) {
      .el-carousel__indicator {
        .el-carousel__button {
          background-color: var(--text-light);
          opacity: 0.6;
        }
        
        &.is-active .el-carousel__button {
          background-color: var(--primary);
          opacity: 1;
        }
      }
    }
  }
  
  // 分类导航样式
  .category-nav {
    background-color: var(--card-background);
    border-radius: 8px;
    padding: 20px;
    margin-bottom: 30px;
    box-shadow: var(--shadow-sm);
    border: 1px solid var(--border);

    .section-title {
      font-size: 18px;
      font-weight: 500;
      color: var(--text);
      margin-bottom: 20px;
    }
    
    .category-list {
      display: flex;
      flex-wrap: wrap;
      gap: 20px;
    }
    
    .category-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      width: 100px;
      padding: 16px;
      border-radius: 8px;
      background-color: var(--background);
      cursor: pointer;
      transition: all 0.3s ease;
      border: 1px solid var(--border);

      &:hover {
        background-color: var(--primary-light);
        color: var(--primary);
        transform: translateY(-5px);
        box-shadow: var(--shadow-md);
      }
      
      .category-icon {
        width: 40px;
        height: 40px;
        border-radius: 50%;
        background-color: var(--primary-light);
        display: flex;
        align-items: center;
        justify-content: center;
        margin-bottom: 8px;
        
        .icon {
          font-size: 20px;
          color: var(--primary);
        }
      }
      
      .category-name {
        font-size: 14px;
        color: var(--text);
      }
    }
  }
  
  // 热门攻略样式
  .hot-strategy-section {
    background-color: var(--card-background);
    border-radius: 8px;
    padding: 20px;
    margin-bottom: 30px;
    box-shadow: var(--shadow-sm);
    border: 1px solid var(--border);

    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      
      .section-title {
        font-size: 18px;
        font-weight: 500;
        color: var(--text);
      }
      
      .el-button {
        color: var(--primary);
        
        &:hover {
          color: #66b1ff;
        }
      }
    }
    
    .hot-strategy-list {
      display: flex;
      gap: 20px;
      overflow-x: auto;
      padding-bottom: 10px;
      
      .strategy-card {
        min-width: 300px;
        flex: 1;
      }
    }
  }
  
  // 最新攻略样式
  .latest-strategy-section {
    background-color: var(--card-background);
    border-radius: 8px;
    padding: 20px;
    box-shadow: var(--shadow-sm);
    border: 1px solid var(--border);

    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      
      .section-title {
        font-size: 18px;
        font-weight: 500;
        color: var(--text);
      }
      
      .el-button {
        color: var(--primary);
        
        &:hover {
          color: #66b1ff;
        }
      }
    }
    
    .latest-strategy-list {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
      gap: 20px;
      margin-bottom: 20px;
    }
  }
}

// 响应式样式
@media (max-width: 768px) {
  .home-banner {
    .el-carousel {
      height: 200px !important;
    }
  }
  
  .latest-strategy-list {
    grid-template-columns: 1fr !important;
  }
}
</style>