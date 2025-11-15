<template>
  <div class="comment-item-container">
    <!-- 评论头部 -->
    <div class="comment-header">
      <img 
        :src="comment.user.avatar" 
        alt="用户头像" 
        class="user-avatar" 
        @click.stop="goUserHome(comment.user.id)"
      />
      <div class="comment-user-info">
        <span 
          class="user-name"
          @click.stop="goUserHome(comment.user.id)"
        >{{ comment.user.username }}</span>
        <span class="comment-time">{{ formatDate(comment.createTime) }}</span>
      </div>
      <div class="comment-actions" v-if="currentUserId === comment.user.id">
        <el-button type="text" size="small" @click="handleDelete">删除</el-button>
      </div>
    </div>

    <!-- 父评论引用（仅回复评论显示） -->
    <div class="parent-comment" v-if="comment.parentComment">
      <span 
        class="parent-user"
        @click.stop="goUserHome(comment.parentComment.user.id)"
      >{{ comment.parentComment.user.username }}：</span>
      <span class="parent-content">{{ comment.parentComment.content }}</span>
    </div>

    <!-- 评论内容 -->
    <div class="comment-content">
      {{ comment.content }}
    </div>

    <!-- 评论底部操作 -->
    <div class="comment-footer">
      <div class="comment-like" @click="handleLike">
        <el-icon :class="{ 'liked-icon': comment.isLiked }">
          <Pointer v-if="comment.isLiked" />
          <Pointer v-else />
        </el-icon>
        <span class="like-count">{{ comment.likeCount }}</span>
      </div>
      <div class="comment-reply" @click="handleReply">
        <el-icon><ChatDotRound /></el-icon>
        <span class="reply-text">回复</span>
      </div>
    </div>

    <!-- 回复输入框（点击回复显示） -->
    <div class="reply-input-container" v-if="showReplyInput">
      <el-input
        v-model="replyContent"
        placeholder="请输入回复内容"
        type="textarea"
        :rows="2"
        @keyup.enter="handleSubmitReply"
      />
      <div class="reply-btn-group">
        <el-button type="primary" size="small" @click="handleSubmitReply">发送</el-button>
        <el-button size="small" @click="handleCancelReply">取消</el-button>
      </div>
    </div>

    <!-- 嵌套回复列表 -->
    <div class="reply-list" v-if="comment.replies && comment.replies.length > 0">
      <CommentItem
        v-for="reply in comment.replies"
        :key="reply.id"
        :comment="reply"
        :currentUserId="currentUserId"
        @deleteComment="handleDeleteReply"
        @publishReply="handlePublishNestedReply"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElButton, ElInput, ElMessage } from 'element-plus';
import { ChatDotRound, Pointer } from '@element-plus/icons-vue';
import type { CommentVO } from '@/types/comment';
import { formatDate } from '@/utils/format'; // 导入工具函数
import { likeComment, cancelLikeComment, deleteComment, publishComment } from '@/api/comment';

// 定义Props
const props = defineProps({
  // 评论数据
  comment: {
    type: Object as () => CommentVO & { replies?: CommentVO[] },
    required: true
  },
  // 当前登录用户ID
  currentUserId: {
    type: Number,
    default: 0
  }
});

// 定义事件
const emit = defineEmits(['deleteComment', 'publishReply']);

// 状态
const router = useRouter();
const showReplyInput = ref(false);
const replyContent = ref('');

// 跳转到用户主页
const goUserHome = (userId: number) => {
  router.push(`/user/home/${userId}`);
};

// 点赞/取消点赞评论
const handleLike = async () => {
  // 新增：未登录提示
  if (!props.currentUserId) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return;
  }

  try {
    if (props.comment.isLiked) {
      // 取消点赞
      await cancelLikeComment(props.comment.id);
      props.comment.isLiked = false;
      props.comment.likeCount = Math.max(props.comment.likeCount - 1, 0);
    } else {
      // 点赞
      await likeComment(props.comment.id);
      props.comment.isLiked = true;
      props.comment.likeCount += 1;
    }
  } catch (error) {
    ElMessage.error('操作失败，请稍后再试');
    console.error(error);
  }
};

// 显示回复输入框
const handleReply = () => {
  // 新增：未登录提示
  if (!props.currentUserId) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return;
  }

  showReplyInput.value = true;
  // 自动聚焦
  setTimeout(() => {
    const input = document.querySelector('.reply-input-container textarea') as HTMLTextAreaElement;
    if (input) {
      input.focus();
    }
  }, 100);
};

// 取消回复
const handleCancelReply = () => {
  showReplyInput.value = false;
  replyContent.value = '';
};

// 提交回复
const handleSubmitReply = async () => {
  // 新增：未登录提示
  if (!props.currentUserId) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return;
  }

  if (!replyContent.value.trim()) {
    ElMessage.error('回复内容不能为空');
    return;
  }

  try {
    const replyData = {
      strategyId: props.comment.strategyId,
      content: replyContent.value.trim(),
      parentId: props.comment.id
    };
    const res = await publishComment(replyData);
    // 根据API响应结构获取commentId
    const commentId = res.data?.commentId || (res as any).commentId;
    
    // 通知父组件刷新评论列表
    emit('publishReply', commentId);
    // 重置状态
    showReplyInput.value = false;
    replyContent.value = '';
    ElMessage.success('回复成功');
  } catch (error) {
    ElMessage.error('回复失败，请稍后再试');
    console.error(error);
  }
};

// 删除评论
const handleDelete = async () => {
  try {
    await deleteComment(props.comment.id);
    emit('deleteComment', props.comment.id);
    ElMessage.success('删除成功');
  } catch (error) {
    ElMessage.error('删除失败，请稍后再试');
    console.error(error);
  }
};

// 删除嵌套回复（透传事件）
const handleDeleteReply = (replyId: number) => {
  emit('deleteComment', replyId);
};

// 发布嵌套回复（透传事件）
const handlePublishNestedReply = (replyId: number) => {
  emit('publishReply', replyId);
};
</script>

<style scoped lang="scss">
.comment-item-container {
  background-color: var(--card-background);
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border);

  // 评论头部样式
  .comment-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;

    .user-avatar {
      width: 36px;
      height: 36px;
      border-radius: 50%;
      object-fit: cover;
      margin-right: 12px;
      cursor: pointer;
      transition: transform 0.3s ease;

      &:hover {
        transform: scale(1.1);
      }
    }

    .comment-user-info {
      flex: 1;
      display: flex;
      flex-direction: column;

      .user-name {
        font-size: 14px;
        font-weight: 500;
        color: var(--text);
        margin-bottom: 4px;
        cursor: pointer;
        transition: color 0.3s ease;

        &:hover {
          color: var(--primary);
        }
      }

      .comment-time {
        font-size: 12px;
        color: var(--text-light);
      }
    }

    .comment-actions {
      .el-button {
        color: var(--error);

        &:hover {
          color: #f78989;
          background-color: rgba(245, 108, 108, 0.1);
        }
      }
    }
  }

  // 父评论引用样式
  .parent-comment {
    background-color: var(--background);
    border-radius: 4px;
    padding: 8px 12px;
    margin-bottom: 8px;
    font-size: 13px;

    .parent-user {
      color: var(--primary);
      font-weight: 500;
      margin-right: 4px;
      cursor: pointer;
      transition: color 0.3s ease;

      &:hover {
        color: #66b1ff;
        text-decoration: underline;
      }
    }

    .parent-content {
      color: var(--text-secondary);
    }
  }

  // 评论内容样式
  .comment-content {
    font-size: 14px;
    color: var(--text);
    line-height: 1.5;
    margin-bottom: 12px;
  }

  // 评论底部操作样式
  .comment-footer {
    display: flex;
    gap: 24px;
    font-size: 12px;
    color: var(--text-light);

    .comment-like,
    .comment-reply {
      display: flex;
      align-items: center;
      gap: 4px;
      cursor: pointer;
      transition: color 0.3s;

      &:hover {
        color: var(--primary);
      }
    }

    .liked-icon {
      color: var(--error);
    }
  }

  // 回复输入框样式
  .reply-input-container {
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px solid var(--border);

    .el-input {
      margin-bottom: 8px;

      :deep(.el-textarea__inner) {
        background-color: var(--card-background);
        border-color: var(--border);
        color: var(--text);
      }
    }

    .reply-btn-group {
      display: flex;
      justify-content: flex-end;
      gap: 8px;
    }
  }

  // 嵌套回复列表样式
  .reply-list {
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px solid var(--border);
    padding-left: 24px;
  }
}
</style>