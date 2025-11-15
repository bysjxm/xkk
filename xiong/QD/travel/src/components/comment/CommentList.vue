<template>
  <div class="comment-list-container">
    <!-- 评论输入框（仅登录用户显示） -->
    <div class="comment-input-container" v-if="currentUserId">
      <el-input
        v-model="commentContent"
        placeholder="请输入评论内容"
        type="textarea"
        :rows="3"
        @keyup.enter="handlePublishComment"
      />
      <div class="comment-btn-group">
        <el-button type="primary" @click="handlePublishComment">发表评论</el-button>
      </div>
    </div>

    <!-- 未登录提示 -->
    <div class="login-prompt" v-else>
      <el-alert
        title="请先登录后发表评论"
        type="info"
        :closable="false"
        show-icon
        class="login-alert"
      >
        <template #action>
          <el-button type="primary" size="small" @click="router.push('/login')">立即登录</el-button>
        </template>
      </el-alert>
    </div>

    <!-- 评论列表 -->
    <div class="comment-list" v-if="commentList.length > 0">
      <CommentItem
        v-for="comment in commentList"
        :key="comment.id"
        :comment="comment"
        :currentUserId="currentUserId"
        @deleteComment="handleDeleteComment"
        @publishReply="handlePublishReply"
      />
    </div>

    <!-- 无评论提示 -->
    <div class="no-comment" v-else>
      <el-icon class="no-comment-icon"><ChatDotRound /></el-icon>
      <p class="no-comment-text">暂无评论，快来抢沙发吧～</p>
    </div>

    <!-- 分页控件 -->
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
import { ElInput, ElButton, ElMessage, ElAlert } from 'element-plus';
import { ChatDotRound } from '@element-plus/icons-vue';
import CommentItem from './CommentItem.vue';
import Pagination from '@/components/common/Pagination.vue';
import type { CommentVO, CommentPageQueryDTO} from '@/types/comment';
import type { PageResult } from '@/types/common';
import { getStrategyComments, publishComment, deleteComment } from '@/api/comment';
import { useAuth } from '@/composables/useAuth';

// 定义Props
const props = defineProps({
  // 攻略ID
  strategyId: {
    type: Number,
    required: true
  }
});

// 定义事件
const emit = defineEmits(['commentCountChange']);

// 状态
const router = useRouter();
const { currentUser } = useAuth();
const currentUserId = ref(currentUser.value?.id || 0);
const commentContent = ref('');
const commentList = ref<CommentVO[]>([]);
const pageNum = ref(1);
const pageSize = ref(10);
const total = ref(0);
const loading = ref(false);

// 获取评论列表
const getCommentList = async () => {
  loading.value = true;
  try {
    const params: CommentPageQueryDTO = {
      strategyId: props.strategyId,
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      sort: 'createTimeDesc'
    };
    const res = await getStrategyComments(params);
    // 根据API响应结构调整
    const data = res.data || res;
    commentList.value = data.records || [];
    total.value = data.total || 0;
    // 通知父组件更新评论数
    emit('commentCountChange', total.value);
  } catch (error) {
    ElMessage.error('评论加载失败，请稍后再试');
    console.error(error);
  } finally {
    loading.value = false;
  }
};

// 初始化加载
onMounted(() => {
  getCommentList();
});

// 发表评论
const handlePublishComment = async () => {
  // 新增：未登录提示
  if (!currentUserId.value) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return;
  }

  if (!commentContent.value.trim()) {
    ElMessage.error('评论内容不能为空');
    return;
  }

  try {
    const commentData = {
      strategyId: props.strategyId,
      content: commentContent.value.trim(),
      parentId: 0
    };
    await publishComment(commentData);
    // 重置输入框并刷新列表
    commentContent.value = '';
    pageNum.value = 1; // 重置为第一页
    getCommentList();
    ElMessage.success('评论发表成功');
  } catch (error) {
    ElMessage.error('评论发表失败，请稍后再试');
    console.error(error);
  }
};

// 删除评论
const handleDeleteComment = async (commentId: number) => {
  try {
    await deleteComment(commentId);
    // 刷新列表
    getCommentList();
  } catch (error) {
    ElMessage.error('评论删除失败，请稍后再试');
    console.error(error);
  }
};

// 发布回复
const handlePublishReply = () => {
  // 刷新列表
  getCommentList();
};

// 每页条数改变
const handleSizeChange = (size: number) => {
  pageSize.value = size;
  pageNum.value = 1;
  getCommentList();
};

// 当前页码改变
const handleCurrentChange = (num: number) => {
  pageNum.value = num;
  getCommentList();
};
</script>

<style scoped lang="scss">
.comment-list-container {
  background-color: var(--card-background);
  border-radius: 8px;
  padding: 20px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border);

  // 登录提示样式
  .login-prompt {
    margin-bottom: 20px;

    .login-alert {
      border-radius: 8px;
      background-color: var(--background);
      border: 1px solid var(--border);
      
      :deep(.el-alert__title) {
        color: var(--text);
      }
    }
  }

  // 评论输入框样式
  .comment-input-container {
    margin-bottom: 20px;

    .el-input {
      margin-bottom: 8px;

      :deep(.el-textarea__inner) {
        background-color: var(--card-background);
        border-color: var(--border);
        color: var(--text);
        
        &::placeholder {
          color: var(--text-placeholder);
        }
      }
    }

    .comment-btn-group {
      margin-top: 10px;
      display: flex;
      justify-content: flex-end;
    }
  }

  // 评论列表样式
  .comment-list {
    margin-bottom: 20px;
  }

  // 无评论提示样式
  .no-comment {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 150px;
    color: var(--text-light);

    .no-comment-icon {
      font-size: 48px;
      margin-bottom: 16px;
    }

    .no-comment-text {
      font-size: 14px;
    }
  }
}
</style>