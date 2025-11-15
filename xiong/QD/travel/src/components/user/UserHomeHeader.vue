<template>
  <div class="user-home-header-container">
    <!-- 背景图 -->
    <div class="header-background">
      <img :src="userInfo.backgroundImage" alt="背景图" class="background-img" />
      <!-- 背景图上传按钮 -->
      <el-upload
        class="background-upload-btn"
        action="/xiong/user/home/background"
        :auto-upload="true"
        :before-upload="beforeUpload"
        :on-success="handleBackgroundUploadSuccess"
        :on-error="handleBackgroundUploadError"
        :headers="backgroundUploadHeaders"
        :show-file-list="false"
        v-if="isOwnPage"
      >
        <el-icon class="upload-icon">
          <Camera />
        </el-icon>
        <span class="upload-text">更换背景图</span>
      </el-upload>
    </div>

    <!-- 用户信息卡片 -->
    <div class="user-info-card">
      <!-- 头像和基本信息 -->
      <div class="user-main-info">
        <!-- 头像 -->
        <div class="user-avatar-container">
          <img :src="userInfo.avatar" alt="用户头像" class="user-avatar" />
          <!-- 头像上传按钮 -->
          <el-upload
            class="avatar-upload-btn"
            action="/xiong/user/updateInfo"
            :auto-upload="true"
            :before-upload="beforeAvatarUpload"
            :on-success="handleAvatarUploadSuccess"
            :on-error="handleAvatarUploadError"
            :headers="avatarUploadHeaders"
            :data="avatarUploadData"
            name="imageFile"
            :show-file-list="false"
            v-if="isOwnPage"
          >
            <el-icon class="upload-icon">
              <Camera />
            </el-icon>
          </el-upload>
        </div>

        <!-- 用户基本信息 -->
        <div class="user-base-info">
          <div class="user-name-container">
            <span class="user-name">{{ userInfo.username }}</span>
            <!-- 关注按钮（非自己主页显示） -->
            <el-button
              v-if="!isOwnPage"
              :type="getButtonType(userInfo.followStatus)"
              :icon="getButtonIcon(userInfo.followStatus)"
              @click="handleFollow"
              size="small"
            >
              {{ getButtonText(userInfo.followStatus) }}
            </el-button>
          </div>
          <p class="user-intro" v-if="userInfo.introduction">
            {{ userInfo.introduction }}
          </p>
          <p class="user-intro" v-else>
            该用户很懒，什么都没留下～
          </p>
        </div>
      </div>

      <!-- 统计数据 -->
      <div class="user-statistics">
        <!-- 修改：只有本人可以点击查看关注和粉丝列表 -->
        <div 
          class="stat-item" 
          :class="{ 'clickable': isOwnPage }"
          @click="handleFollowClick"
        >
          <span class="stat-value">{{ followCount }}</span>
          <span class="stat-label">关注</span>
        </div>
        <div 
          class="stat-item" 
          :class="{ 'clickable': isOwnPage }"
          @click="handleFanClick"
        >
          <span class="stat-value">{{ fanCount }}</span>
          <span class="stat-label">粉丝</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ totalLikeCount }}</span>
          <span class="stat-label">总获赞</span>
        </div>
      </div>
    </div>

    <!-- 内容分类Tab -->
    <div class="content-tab-container">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="作品" name="own"></el-tab-pane>
        <el-tab-pane label="点赞" name="liked"></el-tab-pane>
        <el-tab-pane label="收藏" name="collected"></el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed} from 'vue';
import { useRouter } from 'vue-router';
import { ElUpload, ElButton, ElTabs, ElTabPane, ElMessage } from 'element-plus';
import type { TabPaneName } from 'element-plus';
import { Camera, Plus, UserFilled } from '@element-plus/icons-vue';
import { useUserStore } from '@/store/modules/userStore';
import type { UserInfo, UserHomeVO } from '@/types/user';
import { followUser, cancelFollowUser } from '@/api/follow';
import { validateImageType, validateImageSize } from '@/utils/validator';
import { useAuth } from '@/composables/useAuth';

const router = useRouter();
const { isLogin } = useAuth();

// 定义Props
const props = defineProps({
  // 用户信息
  userInfo: {
    type: Object as () => UserHomeVO,
    required: true
  },
  // 是否为当前用户自己的主页
  isOwnPage: {
    type: Boolean,
    default: false
  }
});

// 定义事件
const emit = defineEmits(['tabChange', 'followChange']);

// 状态
const userStore = useUserStore();
const activeTab = ref<TabPaneName>('own');
const followCount = ref(props.userInfo.followCount);
const fanCount = ref(props.userInfo.fanCount);
const totalLikeCount = ref(props.userInfo.totalLikeCount);

// 上传配置
const avatarUploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}));

const backgroundUploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}));

// 头像上传的数据 - 确保包含所有必要字段
const avatarUploadData = computed(() => {
  const userId = props.userInfo.userId || userStore.userInfo?.id;
  if (!userId) {
    console.error('无法获取用户ID');
    return {};
  }

  return {
    id: userId.toString(),
    username: props.userInfo.username || userStore.userInfo?.username || '',
    introduction: props.userInfo.introduction || userStore.userInfo?.introduction || ''
  };
});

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

// 获取按钮图标
const getButtonIcon = (status: string) => {
  switch (status) {
    case 'mutual':
    case 'followed':
      return UserFilled;
    default:
      return Plus;
  }
};

// 获取按钮文本
const getButtonText = (status: string) => {
  switch (status) {
    case 'mutual':
      return '互相关注';
    case 'followed':
      return '已关注';
    default:
      return '关注';
  }
};

// 基础文件上传校验
const beforeUpload = (file: File) => {
  try {
    // 校验文件类型
    if (!validateImageType(file)) {
      ElMessage.error('不支持的文件类型，请上传JPG/PNG格式图片');
      return false;
    }
    // 校验文件大小
    if (!validateImageSize(file, 10)) {
      ElMessage.error('文件大小超过10MB，请压缩后上传');
      return false;
    }
    return true;
  } catch (error) {
    console.error('文件校验失败:', error);
    ElMessage.error('文件校验失败');
    return false;
  }
};

// 头像上传前的额外校验
const beforeAvatarUpload = (file: File) => {
  // 基础文件校验
  if (!beforeUpload(file)) {
    return false;
  }

  // 确保有必要的用户数据
  const userId = props.userInfo.userId || userStore.userInfo?.id;
  if (!userId) {
    ElMessage.error('无法获取用户信息，请重新登录');
    return false;
  }

  return true;
};

// 头像上传成功处理
const handleAvatarUploadSuccess = async (response: any) => {
  if (response.code === 200) {
    try {
      // 重新获取用户信息以确保数据同步
      await userStore.getCurrentUserInfo();
      
      // 更新本地显示
      if (userStore.userInfo) {
        props.userInfo.avatar = userStore.userInfo.avatar;
        props.userInfo.username = userStore.userInfo.username;
        props.userInfo.introduction = userStore.userInfo.introduction;
      }
      
      ElMessage.success('头像更新成功');
    } catch (error) {
      console.error('头像更新处理失败:', error);
      ElMessage.error('头像更新处理失败');
    }
  } else {
    ElMessage.error(response.msg || '头像更新失败');
  }
};

// 头像上传错误处理
const handleAvatarUploadError = (error: any) => {
  console.error('头像上传失败:', error);
  ElMessage.error('头像上传失败，请稍后重试');
};

// 背景图上传成功处理
const handleBackgroundUploadSuccess = async (response: any) => {
  if (response.code === 200) {
    try {
      if (response.data && response.data.backgroundImageUrl) {
        // 更新本地背景图显示
        props.userInfo.backgroundImage = response.data.backgroundImageUrl;
        
        // 更新用户Store中的背景图信息
        if (userStore.userInfo) {
          userStore.userInfo.backgroundImage = response.data.backgroundImageUrl;
        }
        
        ElMessage.success('背景图更新成功');
      } else {
        ElMessage.error('背景图更新响应数据格式错误');
      }
    } catch (error) {
      console.error('背景图更新处理失败:', error);
      ElMessage.error('背景图更新处理失败');
    }
  } else {
    ElMessage.error(response.msg || '背景图更新失败');
  }
};

// 背景图上传错误处理
const handleBackgroundUploadError = (error: any) => {
  console.error('背景图上传失败:', error);
  ElMessage.error('背景图上传失败，请稍后重试');
};

// 关注/取消关注
const handleFollow = async () => {
  // 新增：登录校验
  if (!isLogin.value) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return;
  }

  try {
    if (props.userInfo.followStatus === 'followed' || props.userInfo.followStatus === 'mutual') {
      // 取消关注
      const res = await cancelFollowUser(props.userInfo.userId);
      // 从响应数据中获取统计信息
      const responseData = res.data || res;
      props.userInfo.followStatus = 'follow';
      props.userInfo.isFollowed = false;
      followCount.value = responseData.followCount;
      fanCount.value = responseData.fanCount;
      ElMessage.success('取消关注成功');
    } else {
      // 关注
      const res = await followUser(props.userInfo.userId);
      // 从响应数据中获取统计信息
      const responseData = res.data || res;
      // 关注后需要检查是否互相关注
      props.userInfo.isFollowed = true;
      followCount.value = responseData.followCount;
      fanCount.value = responseData.fanCount;
      
      // 注意：这里不能直接设置为'mutual'，需要等待父组件重新获取数据来更新准确状态
      // 暂时设置为'followed'，父组件重新获取数据后会更新为准确状态
      props.userInfo.followStatus = 'followed';
      ElMessage.success('关注成功');
    }
    // 通知父组件更新关注状态，让父组件重新获取数据以更新准确的互相关注状态
    emit('followChange');
  } catch (error) {
    ElMessage.error('操作失败，请稍后再试');
    console.error(error);
  }
};

// 新增：处理关注列表点击
const handleFollowClick = () => {
  if (!props.isOwnPage) {
    ElMessage.warning('仅本人可查看');
    return;
  }
  router.push(`/user/follow?userId=${props.userInfo.userId}`);
};

// 新增：处理粉丝列表点击
const handleFanClick = () => {
  if (!props.isOwnPage) {
    ElMessage.warning('仅本人可查看');
    return;
  }
  router.push(`/user/fan?userId=${props.userInfo.userId}`);
};

// Tab切换
const handleTabChange = (tabName: TabPaneName) => {
  activeTab.value = tabName;
  emit('tabChange', tabName);
};
</script>

<style scoped lang="scss">
.user-home-header-container {
  width: 100%;
  background-color: var(--card-background);
  border-radius: 8px;
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  margin-bottom: 20px;
  border: 1px solid var(--border);

  // 背景图样式 - 增加高度
  .header-background {
    width: 100%;
    height: 300px;
    position: relative;
    overflow: hidden;

    .background-img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .background-upload-btn {
      position: absolute;
      bottom: 16px;
      right: 16px;
      background-color: rgba(0, 0, 0, 0.5);
      color: #fff;
      border-radius: 4px;
      padding: 8px 16px;
      cursor: pointer;
      transition: background-color 0.3s;
      z-index: 10;

      &:hover {
        background-color: rgba(0, 0, 0, 0.7);
      }

      .upload-icon {
        margin-right: 8px;
      }

      // 确保上传组件可见
      :deep(.el-upload) {
        display: block;
      }
    }
  }

  // 其余样式保持不变
  .user-info-card {
    padding: 0 20px;
    margin-top: -60px;
    position: relative;
    display: flex;
    justify-content: space-between;
    align-items: flex-end;
    flex-wrap: wrap;

    .user-main-info {
      display: flex;
      align-items: flex-end;
      flex: 1;
      min-width: 300px;

      .user-avatar-container {
        position: relative;
        margin-right: 20px;

        .user-avatar {
          width: 120px;
          height: 120px;
          border-radius: 50%;
          object-fit: cover;
          border: 4px solid var(--card-background);
          box-shadow: var(--shadow-sm);
        }

        .avatar-upload-btn {
          position: absolute;
          bottom: 5px;
          right: 5px;
          width: 32px;
          height: 32px;
          border-radius: 50%;
          background-color: var(--primary);
          color: #fff;
          display: flex;
          align-items: center;
          justify-content: center;
          cursor: pointer;
          border: 2px solid var(--card-background);
          z-index: 10;

          &:hover {
            background-color: #66b1ff;
          }

          // 确保上传组件可见
          :deep(.el-upload) {
            display: block;
          }
        }
      }

      .user-base-info {
        flex: 1;

        .user-name-container {
          display: flex;
          align-items: center;
          gap: 12px;
          margin-bottom: 8px;

          .user-name {
            font-size: 24px;
            font-weight: 600;
            color: var(--text);
          }
        }

        .user-intro {
          font-size: 14px;
          color: var(--text-secondary);
          line-height: 1.5;
          max-width: 400px;
        }
      }
    }

    .user-statistics {
      display: flex;
      gap: 40px;
      margin-right: 20px;

      .stat-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        transition: color 0.3s;
        min-width: 60px;

        // 新增：可点击样式
        &.clickable {
          cursor: pointer;

          &:hover {
            color: var(--primary);

            .stat-value {
              color: var(--primary);
            }
          }
        }

        .stat-value {
          font-size: 20px;
          font-weight: 600;
          color: var(--text);
          margin-bottom: 4px;
          transition: color 0.3s;
        }

        .stat-label {
          font-size: 14px;
          color: var(--text-secondary);
        }
      }
    }
  }

  .content-tab-container {
    width: 100%;
    border-top: 1px solid var(--border);
    margin-top: 20px;
    margin-left: 30px;

    .el-tabs {
      width: 100%;

      .el-tabs__nav {
        margin-left: 20px;
      }

      .el-tab-pane {
        padding: 16px 20px;
      }

      :deep(.el-tabs__item) {
        color: var(--text-secondary);
        
        &.is-active {
          color: var(--primary);
        }
        
        &:hover {
          color: var(--primary);
        }
      }

      :deep(.el-tabs__active-bar) {
        background-color: var(--primary);
      }

      :deep(.el-tabs__nav-wrap::after) {
        background-color: var(--border);
      }
    }
  }
}

// 响应式样式
@media (max-width: 768px) {
  .user-home-header-container {
    .header-background {
      height: 200px;
    }

    .user-info-card {
      flex-direction: column;
      align-items: center;
      text-align: center;
      margin-top: -40px;

      .user-main-info {
        flex-direction: column;
        align-items: center;
        margin-bottom: 20px;

        .user-avatar-container {
          margin-right: 0;
          margin-bottom: 16px;
        }

        .user-base-info {
          .user-name-container {
            justify-content: center;
          }
        }
      }

      .user-statistics {
        margin-right: 0;
        justify-content: center;
        width: 100%;
      }
    }
  }
}
</style>