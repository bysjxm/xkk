<template>
  <div class="strategy-card" @click="handleCardClick">
    <!-- 封面图 -->
    <div class="card-cover">
      <img :src="strategy.coverImage" alt="攻略封面" class="cover-img" />
      <!-- 热门排名标签 -->
      <div v-if="strategy.hotRank && strategy.hotRank <= 50" class="hot-rank-tag" :class="getRankClass(strategy.hotRank)">
        <span class="rank-text">{{ getRankText(strategy.hotRank) }}</span>
      </div>
    </div>

    <!-- 卡片内容 -->
    <div class="card-content">
      <!-- 标题 -->
      <h3 class="card-title text-ellipsis-2">{{ strategy.title }}</h3>

      <!-- 摘要 -->
      <p class="card-summary text-ellipsis" v-if="strategy.summary">
        {{ strategy.summary }}
      </p>

      <!-- 底部信息 -->
      <div class="card-footer">
        <!-- 作者信息 -->
        <div class="author-info">
          <img :src="getAuthorAvatar" alt="作者头像" class="author-avatar" />
          <span class="author-name">{{ getAuthorName }}</span>
        </div>

        <!-- 互动数据 -->
        <div class="interactive-data">
          <span class="data-item">
            <el-icon class="data-icon"><View /></el-icon>
            {{ strategy.viewCount }}
          </span>
          <span class="data-item">
            <el-icon class="data-icon"><Star /></el-icon>
            {{ strategy.likeCount }}
          </span>
          <span class="data-item">
            <el-icon class="data-icon"><ChatDotRound /></el-icon>
            {{ strategy.commentCount }}
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { View, Star, ChatDotRound } from '@element-plus/icons-vue';
import { computed } from 'vue';
import type { TravelStrategy } from '@/types/strategy';

// 定义Props
const props = defineProps({
  strategy: {
    type: Object as () => TravelStrategy,
    required: true
  }
});

// 计算作者头像
const getAuthorAvatar = computed(() => {
  return props.strategy.author?.avatar || 
         (props.strategy as any).authorAvatar || 
         '/upload/avatar/user.png';
});

// 计算作者名称
const getAuthorName = computed(() => {
  return props.strategy.author?.username || 
         (props.strategy as any).authorUsername || 
         '匿名用户';
});

// 获取排名样式类
const getRankClass = (rank: number) => {
  if (rank === 1) return 'rank-first';
  if (rank === 2) return 'rank-second';
  if (rank === 3) return 'rank-third';
  return 'rank-other';
};

// 获取排名文本
const getRankText = (rank: number) => {
  if (rank === 1) return '🏆 热门第1名';
  if (rank === 2) return '🥈 热门第2名';
  if (rank === 3) return '🥉 热门第3名';
  return `🔥 热门第${rank}名`;
};

// 处理卡片点击
const handleCardClick = () => {
  // 添加点击反馈
  const card = event?.currentTarget as HTMLElement;
  if (card) {
    card.style.transform = 'scale(0.98)';
    setTimeout(() => {
      card.style.transform = '';
    }, 150);
  }
  
  // 跳转到详情页
  window.location.href = `/strategy/detail/${props.strategy.id}`;
};
</script>

<style scoped lang="scss">
@use '@/assets/styles/variables.scss' as *;

.strategy-card {
  width: 100%;
  background-color: var(--card-background);
  border-radius: var(--card-radius);
  box-shadow: var(--shadow-sm);
  overflow: hidden;
  transition: all var(--transition-normal);
  cursor: pointer;
  position: relative;

  &:hover {
    transform: translateY(-4px);
    box-shadow: var(--shadow-md);
  }

  // 封面图样式
  .card-cover {
    width: 100%;
    height: 180px;
    overflow: hidden;
    position: relative;

    .cover-img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      transition: transform $transition-normal;

      &:hover {
        transform: scale(1.05);
      }
    }

    // 热门排名标签
    .hot-rank-tag {
      position: absolute;
      top: 8px;
      left: 8px;
      padding: 4px 8px;
      border-radius: 4px;
      font-size: $font-size-xs;
      font-weight: $font-weight-bold;
      color: #fff;
      z-index: 2;
      box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);

      &.rank-first {
        background: linear-gradient(135deg, #ffd700, #ffa500);
        border: 1px solid #ffa500;
      }

      &.rank-second {
        background: linear-gradient(135deg, #c0c0c0, #a0a0a0);
        border: 1px solid #a0a0a0;
      }

      &.rank-third {
        background: linear-gradient(135deg, #cd7f32, #a56a2b);
        border: 1px solid #a56a2b;
      }

      &.rank-other {
        background: linear-gradient(135deg, #ff6b6b, #ff4757);
        border: 1px solid #ff4757;
      }

      .rank-text {
        font-size: 11px;
        white-space: nowrap;
      }
    }
  }

  // 卡片内容样式
  .card-content {
      padding: var(--spacing-md);

    .card-title {
      font-size: var(--font-size-md);
      font-weight: var(--font-weight-medium);
      color: var(--text);
      margin-bottom: var(--spacing-xs);
      line-height: 1.5;
    }

    .card-summary {
      font-size: var(--font-size-sm);
      color: var(--text-secondary);
      line-height: 1.5;
      margin-bottom: var(--spacing-sm);
    }

    // 底部信息样式
    .card-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-size: var(--font-size-xs);
      color: var(--text-light);

      .author-info {
        display: flex;
        align-items: center;

        .author-avatar {
          width: 24px;
          height: 24px;
          border-radius: 50%;
          object-fit: cover;
          margin-right: var(--spacing-xs);
        }

        .author-name {
          color: var(--text-secondary);
        }
      }

      .interactive-data {
        display: flex;
        gap: var(--spacing-md);

        .data-item {
          display: flex;
          align-items: center;
          gap: var(--spacing-xs);

          .data-icon {
            font-size: var(--font-size-xs);
          }
        }
      }
    }
  }
}

// 文本省略样式
.text-ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.text-ellipsis-2 {
  display: -webkit-box;
  line-clamp: 2; /* 新增标准属性 */
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>