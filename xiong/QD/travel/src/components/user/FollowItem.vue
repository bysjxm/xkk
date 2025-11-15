<template>
  <div class="follow-item-container">
    <div class="user-info">
      <img :src="user.avatar" alt="用户头像" class="user-avatar" @click="$router.push(`/user/home/${user.userId}`)" />
      <div class="user-base-info">
        <span class="user-name" @click="$router.push(`/user/home/${user.userId}`)">{{ user.username }}</span>
        <span class="follow-time" v-if="user.followTime">{{ formatDate(user.followTime) }}</span>
      </div>
    </div>
    <div class="follow-action">
      <el-button
        :type="getButtonType(user.operateBtnStatus)"
        size="small"
        @click="handleOperate"
        :loading="operating"
      >
        {{
          user.operateBtnStatus === 'mutual'
            ? '互相关注'
            : user.operateBtnStatus === 'followed'
            ? '已关注'
            : '关注'
        }}
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElButton, ElMessage } from 'element-plus';
import type { UserRelationVO } from '@/types/user';
import { formatDate as formatDateUtil } from '@/utils/format';
import { followUser, cancelFollowUser } from '@/api/follow';

const router = useRouter();

// 定义Props
const props = defineProps({
  user: {
    type: Object as () => UserRelationVO,
    required: true
  }
});

// 定义事件
const emit = defineEmits(['operateSuccess']);

// 操作状态
const operating = ref(false);

// 格式化日期
const formatDate = (dateStr: string) => {
  return formatDateUtil(dateStr);
};

// 获取按钮类型
const getButtonType = (status: string) => {
  switch (status) {
    case 'mutual':
      return 'success'; // 互相关注使用成功色（绿色）
    case 'followed':
      return 'default'; // 已关注使用默认色
    default:
      return 'primary'; // 关注使用主色
  }
};

// 关注/取消关注操作
const handleOperate = async () => {
  // 互相关注状态时，点击相当于取消关注
  if (props.user.operateBtnStatus === 'mutual' || props.user.operateBtnStatus === 'followed') {
    // 取消关注
    await handleCancelFollow();
  } else {
    // 关注
    await handleFollow();
  }
};

// 关注操作
const handleFollow = async () => {
  operating.value = true;
  try {
    await followUser(props.user.userId);
    // 关注成功后，需要重新判断是否互相关注
    // 这里简单设置为已关注，实际应该由后端返回最新状态
    props.user.operateBtnStatus = 'followed';
    ElMessage.success('关注成功');
    // 通知父组件刷新列表
    emit('operateSuccess');
  } catch (error) {
    ElMessage.error('关注失败，请稍后再试');
    console.error(error);
  } finally {
    operating.value = false;
  }
};

// 取消关注操作
const handleCancelFollow = async () => {
  operating.value = true;
  try {
    await cancelFollowUser(props.user.userId);
    // 取消关注后，状态变为关注
    props.user.operateBtnStatus = 'follow';
    ElMessage.success('取消关注成功');
    // 通知父组件刷新列表
    emit('operateSuccess');
  } catch (error) {
    ElMessage.error('取消关注失败，请稍后再试');
    console.error(error);
  } finally {
    operating.value = false;
  }
};
</script>

<style scoped lang="scss">
.follow-item-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: var(--card-background);
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border);
  transition: all 0.3s ease;

  &:hover {
    box-shadow: var(--shadow-md);
    transform: translateY(-2px);
  }

  // 用户信息样式
  .user-info {
    display: flex;
    align-items: center;
    flex: 1;

    .user-avatar {
      width: 48px;
      height: 48px;
      border-radius: 50%;
      object-fit: cover;
      margin-right: 12px;
      cursor: pointer;
      transition: transform 0.3s ease;

      &:hover {
        transform: scale(1.05);
      }
    }

    .user-base-info {
      display: flex;
      flex-direction: column;

      .user-name {
        font-size: 16px;
        font-weight: 500;
        color: var(--text);
        cursor: pointer;
        margin-bottom: 4px;
        transition: color 0.3s ease;

        &:hover {
          color: var(--primary);
        }
      }

      .follow-time {
        font-size: 12px;
        color: var(--text-light);
      }
    }
  }

  // 操作按钮样式
  .follow-action {
    .el-button {
      min-width: 80px;
      transition: all 0.3s ease;
      
      // 互相关注按钮特殊样式
      &.el-button--success {
        background-color: var(--success);
        border-color: var(--success);
        
        &:hover {
          background-color: var(--success);
          opacity: 0.9;
        }
      }
    }
  }
}

// 响应式样式
@media (max-width: 768px) {
  .follow-item-container {
    padding: 12px;
    
    .user-info {
      .user-avatar {
        width: 40px;
        height: 40px;
        margin-right: 10px;
      }
      
      .user-base-info {
        .user-name {
          font-size: 14px;
        }
      }
    }
    
    .follow-action {
      .el-button {
        min-width: 70px;
        font-size: 12px;
        padding: 6px 12px;
      }
    }
  }
}
</style>