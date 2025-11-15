<template>
  <div class="strategy-detail-container">
    <!-- 攻略头部信息 -->
    <div class="strategy-header">
      <h1 class="strategy-title">{{ strategyDetail?.strategy.title }}</h1>
      <div class="strategy-meta">
        <div class="author-info" @click="router.push(`/user/home/${strategyDetail?.author.id}`)">
          <img :src="strategyDetail?.author.avatar" alt="作者头像" class="author-avatar" />
          <div class="author-base-info">
            <span class="author-name">{{ strategyDetail?.author.username }}</span>
            <span class="publish-time">{{ formatDateFunc(strategyDetail?.strategy.createTime || '') }}</span>
          </div>
        </div>
        <div class="strategy-categories">
          <el-tag
            v-for="category in strategyDetail?.categories"
            :key="category.id"
            @click="router.push(`/strategy/list?categoryId=${category.id}`)"
          >
            {{ category.name }}
          </el-tag>
        </div>
      </div>
      <div class="strategy-info">
        <div class="info-item">
          <el-icon class="info-icon"><Location /></el-icon>
          <span class="info-label">目的地：</span>
          <span class="info-text">{{ strategyDetail?.strategy.destination || '未填写' }}</span>
        </div>
        <div class="info-item">
          <el-icon class="info-icon"><Calendar /></el-icon>
          <span class="info-label">旅行天数：</span>
          <span class="info-text">{{ strategyDetail?.strategy.travelDays || 0 }}天</span>
        </div>
        <div class="info-item">
          <el-icon class="info-icon"><Money /></el-icon>
          <span class="info-label">人均：</span>
          <span class="info-text">¥{{ strategyDetail?.strategy.budget || 0 }}/人</span>
        </div>
      </div>
    </div>

    <!-- 攻略内容 -->
    <div class="strategy-content">
      <!-- 封面图 -->
      <div class="cover-image-container">
        <img :src="strategyDetail?.strategy.coverImage" alt="攻略封面" class="cover-image" />
      </div>
      <!-- HTML内容 -->
      <div class="content-html" v-html="strategyDetail?.strategy.content"></div>
    </div>

    <!-- 互动工具栏 -->
    <div class="interaction-toolbar">
      <div class="tool-item" @click="handleLike">
        <el-icon :class="{ 'liked-icon': isLiked }">
          <Pointer v-if="isLiked" />
          <Pointer v-else />
        </el-icon>
        <span class="tool-text">{{ strategyDetail?.strategy.likeCount || 0 }}</span>
      </div>
      <div class="tool-item" @click="handleCollect">
        <el-icon :class="{ 'collected-icon': isCollected }">
          <Star v-if="isCollected" />
          <Star v-else />
        </el-icon>
        <span class="tool-text">{{ strategyDetail?.strategy.collectCount || 0 }}</span>
      </div>
      <div class="tool-item" @click="scrollToComment()">
        <el-icon><ChatDotRound /></el-icon>
        <span class="tool-text">{{ strategyDetail?.strategy.commentCount || 0 }}</span>
      </div>
    </div>

    <!-- 评论区 -->
    <div class="comment-section" id="commentSection">
      <h2 class="section-title">评论区</h2>
      <CommentList
        :strategyId="strategyId"
        @commentCountChange="handleCommentCountChange"
      />
    </div>

    <!-- 相关攻略推荐 -->
    <div class="related-strategy-section">
      <h2 class="section-title">相关推荐</h2>
      <div class="related-strategy-list">
        <StrategyCard
          v-for="strategy in relatedStrategyList"
          :key="strategy.id"
          :strategy="strategy"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElTag, ElMessage } from 'element-plus';
import { Location, Calendar, Money, Star, ChatDotRound, Pointer} from '@element-plus/icons-vue';
import StrategyCard from '@/components/strategy/StrategyCard.vue';
import CommentList from '@/components/comment/CommentList.vue';
import { getStrategyDetail, getHotStrategies } from '@/api/strategy';
import { likeStrategy, cancelLikeStrategy, checkLikeStatus } from '@/api/like';
import { collectStrategy, cancelCollectStrategy, checkCollectStatus } from '@/api/collection';
import type { StrategyDetail, TravelStrategy } from '@/types/strategy';
import { formatDate } from '@/utils/format';
import { useAuth } from '@/composables/useAuth';

// 状态
const route = useRoute();
const router = useRouter();
const { isLogin } = useAuth();
const strategyId = ref(Number(route.params.id));
const strategyDetail = ref<StrategyDetail | null>(null);
const relatedStrategyList = ref<TravelStrategy[]>([]);
const isLiked = ref(false);
const isCollected = ref(false);

// 格式化日期
const formatDateFunc = (dateStr: string) => {
  return formatDate(dateStr);
};

// 获取攻略详情
const getStrategyDetailData = async () => {
  try {
    const res = await getStrategyDetail(strategyId.value);
    strategyDetail.value = res as unknown as StrategyDetail;
    // 检查点赞/收藏状态（仅登录用户）
    if (isLogin.value) {
      checkLikeStatusData();
      checkCollectStatusData();
    }
  } catch (error) {
    ElMessage.error('攻略详情加载失败，请稍后再试');
    console.error(error);
  }
};

// 获取相关攻略（热门攻略，排除当前攻略）
const getRelatedStrategies = async () => {
  try {
    const res = await getHotStrategies(6);
    // 排除当前攻略
    relatedStrategyList.value = (res as unknown as TravelStrategy[]).filter(strategy => strategy.id !== strategyId.value);
  } catch (error) {
    ElMessage.error('相关攻略加载失败');
    console.error(error);
  }
};

// 检查点赞状态
const checkLikeStatusData = async () => {
  try {
    const res = await checkLikeStatus(strategyId.value);
    isLiked.value = (res as any).isLiked;
  } catch (error) {
    console.error('点赞状态查询失败：', error);
  }
};

// 检查收藏状态
const checkCollectStatusData = async () => {
  try {
    const res = await checkCollectStatus(strategyId.value);
    isCollected.value = (res as any).isCollected;
  } catch (error) {
    console.error('收藏状态查询失败：', error);
  }
};

// 点赞/取消点赞
const handleLike = async () => {
  if (!isLogin.value) {
    ElMessage.warning('请先登录');
    router.push(`/login?redirect=/strategy/detail/${strategyId.value}`);
    return;
  }

  try {
    if (isLiked.value) {
      // 取消点赞
      await cancelLikeStrategy(strategyId.value);
      isLiked.value = false;
      if (strategyDetail.value) {
        strategyDetail.value.strategy.likeCount = Math.max(strategyDetail.value.strategy.likeCount - 1, 0);
      }
    } else {
      // 点赞
      await likeStrategy(strategyId.value);
      isLiked.value = true;
      if (strategyDetail.value) {
        strategyDetail.value.strategy.likeCount += 1;
      }
    }
  } catch (error) {
    ElMessage.error('操作失败，请稍后再试');
    console.error(error);
  }
};

// 收藏/取消收藏
const handleCollect = async () => {
  if (!isLogin.value) {
    ElMessage.warning('请先登录');
    router.push(`/login?redirect=/strategy/detail/${strategyId.value}`);
    return;
  }

  try {
    if (isCollected.value) {
      // 取消收藏
      await cancelCollectStrategy(strategyId.value);
      isCollected.value = false;
      if (strategyDetail.value) {
        strategyDetail.value.strategy.collectCount = Math.max(strategyDetail.value.strategy.collectCount - 1, 0);
      }
    } else {
      // 收藏
      await collectStrategy(strategyId.value);
      isCollected.value = true;
      if (strategyDetail.value) {
        strategyDetail.value.strategy.collectCount += 1;
      }
    }
  } catch (error) {
    ElMessage.error('操作失败，请稍后再试');
    console.error(error);
  }
};

// 滚动到评论区
const scrollToComment = () => {
  const commentSection = document.getElementById('commentSection');
  if (commentSection) {
    commentSection.scrollIntoView({ behavior: 'smooth' });
  }
};

// 评论数更新
const handleCommentCountChange = (count: number) => {
  if (strategyDetail.value) {
    strategyDetail.value.strategy.commentCount = count;
  }
};

// 初始化加载
onMounted(() => {
  getStrategyDetailData();
  getRelatedStrategies();
});
</script>

<style scoped lang="scss">
.strategy-detail-container {
  width: 100%;
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
  background-color: var(--card-background);
  border-radius: 8px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border);
  margin-bottom: 20px;

  // 攻略头部样式
  .strategy-header {
    margin-bottom: 30px;

    .strategy-title {
      font-size: 24px;
      font-weight: 700;
      color: var(--text);
      margin-bottom: 20px;
      line-height: 1.5;
    }

    .strategy-meta {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      flex-wrap: wrap;
      gap: 16px;

      .author-info {
        display: flex;
        align-items: center;
        cursor: pointer;

        .author-avatar {
          width: 40px;
          height: 40px;
          border-radius: 50%;
          object-fit: cover;
          margin-right: 12px;
        }

        .author-base-info {
          display: flex;
          flex-direction: column;

          .author-name {
            font-size: 16px;
            font-weight: 500;
            color: var(--text);
            margin-bottom: 4px;
          }

          .publish-time {
            font-size: 12px;
            color: var(--text-light);
          }
        }
      }

      .strategy-categories {
        display: flex;
        gap: 8px;

        .el-tag {
          cursor: pointer;
          background-color: var(--primary-light);
          border-color: var(--primary);
          color: var(--primary);

          &:hover {
            background-color: var(--primary);
            color: #fff;
          }
        }
      }
    }

    .strategy-info {
      display: flex;
      gap: 24px;
      color: var(--text-secondary);
      font-size: 14px;

      .info-item {
        display: flex;
        align-items: center;
        gap: 8px;

        .info-icon {
          font-size: 16px;
          color: var(--primary);
        }
      }
    }
  }

  // 攻略内容样式
  .strategy-content {
    margin-bottom: 30px;

    .cover-image-container {
      width: 100%;
      margin-bottom: 20px;
      border-radius: 8px;
      overflow: hidden;

      .cover-image {
        width: 100%;
        height: auto;
      }
    }

    .content-html {
      font-size: 16px;
      color: var(--text);
      line-height: 2;

      img {
        max-width: 100%;
        height: auto;
        border-radius: 8px;
        margin: 16px 0;
      }

      p {
        margin-bottom: 16px;
      }

      h2, h3, h4 {
        margin: 24px 0 16px;
        color: var(--text);
      }

      ul, ol {
        margin: 0 0 16px 24px;
      }

      blockquote {
        border-left: 4px solid var(--primary);
        padding: 8px 16px;
        background-color: var(--background);
        margin: 16px 0;
        border-radius: 4px;
      }
    }
  }

  // 互动工具栏样式
  .interaction-toolbar {
    display: flex;
    gap: 32px;
    justify-content: center;
    padding: 16px;
    border-top: 1px solid var(--border);
    border-bottom: 1px solid var(--border);
    margin-bottom: 30px;

    .tool-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      color: var(--text-secondary);
      transition: color 0.3s;

      &:hover {
        color: var(--primary);
      }

      .liked-icon {
        color: var(--error);
      }

      .collected-icon {
        color: #fffb00;
      }

      .tool-text {
        font-size: 14px;
      }
    }
  }

  // 评论区样式
  .comment-section {
    margin-bottom: 30px;

    .section-title {
      font-size: 18px;
      font-weight: 500;
      color: var(--text);
      margin-bottom: 20px;
    }
  }

  // 相关攻略样式
  .related-strategy-section {
    margin-bottom: 20px;

    .section-title {
      font-size: 18px;
      font-weight: 500;
      color: var(--text);
      margin-bottom: 20px;
    }

    .related-strategy-list {
      display: flex;
      gap: 20px;
      overflow-x: auto;
      padding-bottom: 10px;

      .strategy-card {
        min-width: 280px;
        flex: 1;
      }
    }
  }
}

// 响应式样式
@media (max-width: 768px) {
  .strategy-header {
    .strategy-meta {
      flex-direction: column;
      align-items: flex-start;
    }

    .strategy-info {
      flex-wrap: wrap;
    }
  }

  .content-html {
    font-size: 14px !important;
  }
}
</style>