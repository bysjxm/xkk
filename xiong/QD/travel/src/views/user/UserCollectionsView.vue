<template>
  <div class="user-collections-container">
    <h1 class="page-title">我的收藏</h1>
    <!-- 收藏列表 -->
    <div class="collections-list" v-if="collectionList.length > 0">
      <div class="collection-item" v-for="strategy in collectionList" :key="strategy.id">
        <div class="strategy-cover">
          <img :src="strategy.coverImage" alt="攻略封面" class="cover-img" @click="$router.push(`/strategy/detail/${strategy.id}`)" />
        </div>
        <div class="strategy-info">
          <h3 class="strategy-title" @click="$router.push(`/strategy/detail/${strategy.id}`)">
            {{ strategy.title }}
          </h3>
          <div class="strategy-meta">
            <!-- 修改：读取authorUsername字段，而非strategy.author -->
            <span class="meta-item author-item" @click="$router.push(`/user/home/${strategy.userId}`)">
              <el-icon class="meta-icon"><User /></el-icon>
              {{ strategy.authorUsername || '匿名用户' }}
            </span>
            <span class="meta-item">
              <el-icon class="meta-icon"><Calendar /></el-icon>
              {{ formatDateUtil(strategy.createTime) }}
            </span>
            <span class="meta-item">
              <el-icon class="meta-icon"><Pointer /></el-icon>
              {{ strategy.likeCount }} 点赞
            </span>
          </div>
          <div class="strategy-actions">
            <el-button type="text" @click="handleCancelCollect(strategy.id)">
              <el-icon class="action-icon"><StarFilled /></el-icon>
              取消收藏
            </el-button>
          </div>
        </div>
      </div>
    </div>
    <!-- 无数据提示 -->
    <div class="no-collections" v-else>
      <el-icon class="no-data-icon"><Star /></el-icon>
      <p class="no-data-text">你还没有收藏任何攻略，快去收藏喜欢的攻略吧～</p>
      <el-button type="primary" @click="$router.push('/strategy/list')" class="browse-btn">
        <el-icon><Search /></el-icon>
        浏览攻略
      </el-button>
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
import { useRouter } from 'vue-router';
import { ElButton, ElIcon, ElMessage } from 'element-plus';
import { Star, StarFilled, User, Calendar, Search,Pointer } from '@element-plus/icons-vue';
import Pagination from '@/components/common/Pagination.vue';
import { getUserCollectedStrategies, cancelCollectStrategy } from '@/api/collection';
import type { TravelStrategy } from '@/types/strategy';
import { formatDate as formatDateUtil } from '@/utils/format';
import { useAuth } from '@/composables/useAuth';

// 状态
const router = useRouter();
const { currentUser, requireAuth } = useAuth();
const collectionList = ref<TravelStrategy[]>([]);
const pageNum = ref(1);
const pageSize = ref(20);
const total = ref(0);

// 页面进入时校验登录
const init = () => {
  if (!requireAuth()) {
    return;
  }
  getMyCollections();
};

// 获取我的收藏列表
const getMyCollections = async () => {
  try {
    const res = await getUserCollectedStrategies({
      pageNum: pageNum.value,
      pageSize: pageSize.value
    });
    // 处理API响应数据
    const data = res.data || res;
    collectionList.value = data.records || [];
    total.value = data.total || 0;
  } catch (error) {
    ElMessage.error('我的收藏加载失败，请稍后再试');
    console.error(error);
  }
};

// 初始化加载
onMounted(() => {
  init();
});

// 取消收藏
const handleCancelCollect = async (strategyId: number) => {
  try {
    await cancelCollectStrategy(strategyId);
    ElMessage.success('取消收藏成功');
    // 刷新列表
    getMyCollections();
  } catch (error) {
    ElMessage.error('取消收藏失败，请稍后再试');
    console.error(error);
  }
};

// 分页事件
const handleSizeChange = (size: number) => {
  pageSize.value = size;
  pageNum.value = 1;
  getMyCollections();
};

const handleCurrentChange = (num: number) => {
  pageNum.value = num;
  getMyCollections();
};
</script>

<style scoped lang="scss">
.user-collections-container {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  background-color: var(--background);
  min-height: calc(100vh - 140px);

  .page-title {
    font-size: 24px;
    font-weight: 700;
    color: var(--text);
    margin-bottom: 20px;
    padding-bottom: 10px;
    border-bottom: 1px solid var(--border);
  }

  // 收藏列表样式
  .collections-list {
    background-color: var(--card-background);
    border-radius: 8px;
    box-shadow: var(--shadow-sm);
    border: 1px solid var(--border);
    overflow: hidden;
  }

  .collection-item {
    display: flex;
    padding: 20px;
    border-bottom: 1px solid var(--border);

    &:last-child {
      border-bottom: none;
    }

    .strategy-cover {
      width: 180px;
      height: 100px;
      border-radius: 8px;
      overflow: hidden;
      margin-right: 20px;
      flex-shrink: 0;

      .cover-img {
        width: 100%;
        height: 100%;
        object-fit: cover;
        cursor: pointer;
        transition: transform 0.3s ease;

        &:hover {
          transform: scale(1.05);
        }
      }
    }

    .strategy-info {
      flex: 1;
      display: flex;
      flex-direction: column;
      justify-content: space-between;

      .strategy-title {
        font-size: 16px;
        font-weight: 500;
        color: var(--text);
        margin-bottom: 12px;
        cursor: pointer;
        transition: color 0.3s ease;

        &:hover {
          color: var(--primary);
        }
      }

      .strategy-meta {
        display: flex;
        flex-wrap: wrap;
        gap: 16px;
        font-size: 12px;
        color: var(--text-light);
        margin-bottom: 12px;

        .meta-item {
          display: flex;
          align-items: center;
          gap: 4px;

          .meta-icon {
            font-size: 12px;
          }
        }

        .author-item {
          cursor: pointer;

          &:hover {
            color: var(--primary);
          }
        }
      }

      .strategy-actions {
        display: flex;
        justify-content: flex-end;

        .el-button {
          color: var(--error);

          &:hover {
            color: var(--error);
            opacity: 0.9;
            background-color: rgba(245, 108, 108, 0.1);
          }

          .action-icon {
            margin-right: 4px;
          }
        }
      }
    }
  }

  // 无数据提示样式
  .no-collections {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 400px;
    background-color: var(--card-background);
    border-radius: 8px;
    box-shadow: var(--shadow-sm);
    border: 1px solid var(--border);
    color: var(--text-light);

    .no-data-icon {
      font-size: 64px;
      margin-bottom: 16px;
    }

    .no-data-text {
      font-size: 16px;
      margin-bottom: 24px;
    }

    .browse-btn {
      padding: 8px 24px;
    }
  }
}

// 响应式样式
@media (max-width: 768px) {
  .collection-item {
    flex-direction: column;

    .strategy-cover {
      width: 100%;
      height: auto;
      margin-right: 0;
      margin-bottom: 16px;
    }

    .strategy-actions {
      justify-content: flex-start;
    }
  }
}
</style>