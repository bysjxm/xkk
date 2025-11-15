<template>
  <div class="user-strategies-container">
    <div class="page-header">
      <h1 class="page-title">我的攻略</h1>
      <el-button type="primary" @click="$router.push('/strategy/create')">
        <el-icon><Plus /></el-icon>
        发布攻略
      </el-button>
    </div>

    <!-- 攻略列表 -->
    <div class="strategies-list" v-if="strategyList.length > 0">
      <div class="strategy-item" v-for="strategy in strategyList" :key="strategy.id">
        <div class="strategy-cover">
          <img :src="strategy.coverImage" alt="攻略封面" class="cover-img" @click="$router.push(`/strategy/detail/${strategy.id}`)" />
        </div>
        <div class="strategy-info">
          <h3 class="strategy-title" @click="$router.push(`/strategy/detail/${strategy.id}`)">
            {{ strategy.title }}
          </h3>
          <div class="strategy-meta">
            <span class="meta-item">
              <el-icon class="meta-icon"><Calendar /></el-icon>
              {{ formatDateUtil(strategy.createTime) }}
            </span>
            <span class="meta-item">
              <el-icon class="meta-icon"><View /></el-icon>
              {{ strategy.viewCount }} 浏览
            </span>
            <span class="meta-item">
              <el-icon class="meta-icon"><Star /></el-icon>
              {{ strategy.likeCount }} 点赞
            </span>
            <span class="meta-item">
              <el-icon class="meta-icon"><Star /></el-icon>
              {{ strategy.collectCount }} 收藏
            </span>
            <span class="meta-item">
              <el-icon class="meta-icon"><ChatDotRound /></el-icon>
              {{ strategy.commentCount }} 评论
            </span>
          </div>
          <div class="strategy-actions">
            <el-button type="text" @click="$router.push(`/strategy/edit/${strategy.id}`)">
              <el-icon class="action-icon"><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="text" @click="handleDelete(strategy.id)">
              <el-icon class="action-icon"><Delete /></el-icon>
              删除
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 无数据提示 -->
    <div class="no-strategies" v-else>
      <el-icon class="no-data-icon"><Document /></el-icon>
      <p class="no-data-text">你还没有发布任何攻略，快去发布你的第一篇攻略吧～</p>
      <el-button type="primary" @click="$router.push('/strategy/create')" class="create-btn">
        <el-icon><Plus /></el-icon>
        发布攻略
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
import { ElButton, ElIcon, ElMessage, ElMessageBox } from 'element-plus';
import { Plus, Calendar, View, Star, ChatDotRound, Edit, Delete, Document } from '@element-plus/icons-vue';
import Pagination from '@/components/common/Pagination.vue';
import { getUserStrategies, deleteStrategy } from '@/api/strategy';
import type { TravelStrategy } from '@/types/strategy';
import { formatDate as formatDateUtil } from '@/utils/format';
import { useAuth } from '@/composables/useAuth';

// 状态
const router = useRouter();
const { currentUser, requireAuth } = useAuth();
const strategyList = ref<TravelStrategy[]>([]);
const pageNum = ref(1);
const pageSize = ref(20);
const total = ref(0);

// 页面进入时校验登录
const init = () => {
  if (!requireAuth()) {
    return;
  }
  getMyStrategies();
};

// 获取我的攻略列表
const getMyStrategies = async () => {
  try {
    const res = await getUserStrategies(currentUser.value?.id || 0, {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    });
    // 处理API响应数据
    const data = res.data || res;
    strategyList.value = data.records || [];
    total.value = data.total || 0;
  } catch (error) {
    ElMessage.error('我的攻略加载失败，请稍后再试');
    console.error(error);
  }
};

// 初始化加载
onMounted(() => {
  init();
});

// 删除攻略
const handleDelete = async (strategyId: number) => {
  try {
    await ElMessageBox.confirm('确认删除该攻略？删除后不可恢复', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    });
    await deleteStrategy(strategyId);
    ElMessage.success('攻略删除成功');
    // 刷新列表
    getMyStrategies();
  } catch (error) {
    if (error === 'cancel') return; // 取消删除不提示
    ElMessage.error('攻略删除失败，请稍后再试');
    console.error(error);
  }
};

// 分页事件
const handleSizeChange = (size: number) => {
  pageSize.value = size;
  pageNum.value = 1;
  getMyStrategies();
};

const handleCurrentChange = (num: number) => {
  pageNum.value = num;
  getMyStrategies();
};
</script>

<style scoped lang="scss">
.user-strategies-container {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  background-color: var(--background);
  min-height: calc(100vh - 140px);

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    .page-title {
      font-size: 24px;
      font-weight: 700;
      color: var(--text);
    }
  }

  // 攻略列表样式
  .strategies-list {
    background-color: var(--card-background);
    border-radius: 8px;
    box-shadow: var(--shadow-sm);
    border: 1px solid var(--border);
    overflow: hidden;
  }

  .strategy-item {
    display: flex;
    padding: 20px;
    border-bottom: 1px solid var(--border);

    &:last-child {
      border-bottom: none;
    }

    .strategy-cover {
      width: 200px;
      height: 120px;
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
        font-size: 18px;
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
      }

      .strategy-actions {
        display: flex;
        justify-content: flex-end;
        gap: 16px;

        .el-button {
          color: var(--text-secondary);

          &:hover {
            color: var(--primary);
          }

          .action-icon {
            margin-right: 4px;
          }
        }

        .el-button:nth-child(2) {
          color: var(--error);

          &:hover {
            color: var(--error);
            opacity: 0.9;
          }
        }
      }
    }
  }

  // 无数据提示样式
  .no-strategies {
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

    .create-btn {
      padding: 8px 24px;
    }
  }
}

// 响应式样式
@media (max-width: 768px) {
  .strategy-item {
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